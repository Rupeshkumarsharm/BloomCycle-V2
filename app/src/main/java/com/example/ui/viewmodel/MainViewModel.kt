package com.example.ui.viewmodel

import android.content.Context
import android.net.Uri
import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppPreferences
import com.example.data.BloomDatabase
import com.example.data.BloomRepository
import com.example.data.ImportMode
import com.example.data.PastCycleRange
import com.example.data.PreferencesStore
import com.example.data.excel.ExcelXlsxEngine
import com.example.data.excel.ParsedWorkbookPreview
import com.example.domain.analytics.CycleAnalyticsEngine
import com.example.domain.model.ActivityLevel
import com.example.domain.model.AnalyticsSnapshot
import com.example.domain.model.AnalyticsWindow
import com.example.domain.model.CustomOption
import com.example.domain.model.CustomOptionType
import com.example.domain.model.DailyEntry
import com.example.domain.model.FlowLevel
import com.example.domain.model.MoodSwingLevel
import com.example.domain.model.CyclePrediction
import com.example.domain.model.UserProfile
import com.example.notifications.BloomReminderScheduler
import com.example.util.CycleDate
import com.example.util.PinSecurity
import com.example.util.ProfileAvatarStorage
import java.security.MessageDigest
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.ceil
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

interface SecurityClock {
  fun currentTimeMillis(): Long
  fun elapsedRealtimeMillis(): Long
}

object SystemSecurityClock : SecurityClock {
  override fun currentTimeMillis(): Long = System.currentTimeMillis()
  override fun elapsedRealtimeMillis(): Long = SystemClock.elapsedRealtime()
}

object PinThrottlePolicy {
  const val MAX_FREE_ATTEMPTS = 3
  const val MAX_LOCKOUT_MS = 900_000L // 15-minute ceiling; never causes permanent lockout

  fun lockoutDurationForAttempts(failedAttempts: Int): Long = when {
    failedAttempts <= MAX_FREE_ATTEMPTS -> 0L
    failedAttempts == 4 -> 15_000L
    failedAttempts == 5 -> 30_000L
    failedAttempts == 6 -> 60_000L
    failedAttempts == 7 -> 300_000L
    else -> MAX_LOCKOUT_MS
  }

  fun formatCooldown(remainingMs: Long): String {
    val totalSeconds = ceil(remainingMs.coerceAtLeast(0L) / 1000.0).toInt().coerceAtLeast(1)
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    return if (mins > 0 && secs > 0) "${mins}m ${secs}s"
    else if (mins > 0) "${mins}m"
    else "${secs}s"
  }
}

private sealed interface PendingSafAction {
  data class Export(val appContext: Context, val uri: Uri) : PendingSafAction
  data class ImportPreview(val appContext: Context, val uri: Uri) : PendingSafAction
}

internal data class PinRecoveryGrant(
  val token: String,
  val issuedAtElapsedMs: Long,
  val expiresAtElapsedMs: Long,
  val consumed: Boolean = false
) {
  fun isActiveAt(nowElapsedMs: Long): Boolean = !consumed && nowElapsedMs <= expiresAtElapsedMs
}

data class BloomUiState(
  val isLoaded: Boolean = false,
  val onboardingCompleted: Boolean = false,
  val profile: UserProfile? = null,
  val preferences: AppPreferences = AppPreferences(),
  val isPinLocked: Boolean = false,
  val pinError: String? = null,
  val pinRecoveryError: String? = null,
  val pinRecoveryGrantToken: String? = null,
  val pinLockoutRemainingSeconds: Int = 0,
  val isVerifyingPin: Boolean = false,
  val hasPendingBackupActionAfterUnlock: Boolean = false,
  val entries: List<DailyEntry> = emptyList(),
  val entriesByDate: Map<CycleDate, DailyEntry> = emptyMap(),
  val customOptions: List<CustomOption> = emptyList(),
  val currentDate: CycleDate = CycleDate.today(),
  val selectedDate: CycleDate = CycleDate.today(),
  val analyticsWindow: AnalyticsWindow = AnalyticsWindow.ALL,
  val analytics: AnalyticsSnapshot = AnalyticsSnapshot.Empty,
  val saveStatusMessage: String? = null,
  val pendingImportPreview: ParsedWorkbookPreview? = null,
  val backupMessage: String? = null,
  val backupError: String? = null
)

class MainViewModel(
  private val repository: BloomRepository,
  private val clock: SecurityClock = SystemSecurityClock,
  private val currentDateProvider: () -> CycleDate = { CycleDate.today() },
  private val analyticsDispatcher: CoroutineDispatcher = Dispatchers.Default,
  private val analyticsCalculator: (
    profile: UserProfile?,
    entries: List<DailyEntry>,
    showFertileWindow: Boolean,
    today: CycleDate,
    window: AnalyticsWindow
  ) -> AnalyticsSnapshot = CycleAnalyticsEngine::buildAnalyticsSnapshot,
  private val reminderSyncHandler: (AppPreferences, CyclePrediction?) -> Unit = { _, _ -> },
  private val clearLocalSideEffectsHandler: () -> Unit = {}
) : ViewModel() {

  companion object {
    const val PIN_RECOVERY_GRANT_TTL_MS = 120_000L // 2-minute monotonic in-memory authorization window
  }

  internal val dateRefreshInvocations = AtomicInteger(0)

  private val authMutex = Mutex()
  private val currentDateFlow = MutableStateFlow(currentDateProvider())
  private val selectedDateFlow = MutableStateFlow(currentDateFlow.value)
  private val analyticsWindowFlow = MutableStateFlow(AnalyticsWindow.ALL)
  private val pinUnlockedThisSession = MutableStateFlow(false)
  private val pinErrorFlow = MutableStateFlow<String?>(null)
  private val pinRecoveryErrorFlow = MutableStateFlow<String?>(null)
  private val pinRecoveryGrantTokenFlow = MutableStateFlow<String?>(null)
  private val pinLockoutSecondsFlow = MutableStateFlow(0)
  private val isVerifyingPinFlow = MutableStateFlow(false)
  private val hasPendingSafFlow = MutableStateFlow(false)
  private val saveStatusFlow = MutableStateFlow<String?>(null)
  private val pendingImportFlow = MutableStateFlow<ParsedWorkbookPreview?>(null)
  private val backupMessageFlow = MutableStateFlow<String?>(null)
  private val backupErrorFlow = MutableStateFlow<String?>(null)

  private var saveStatusJob: Job? = null
  private var lockoutTickerJob: Job? = null

  private var sessionLockoutUntilElapsedMs: Long = 0L
  private var hydratedPersistedLockout: Boolean = false

  private val recoveryGeneration = AtomicLong(0L)

  @Volatile
  private var pendingRecoveryGeneration: Long = -1L

  @Volatile
  private var deviceAuthPromptInFlight: Boolean = false

  @Volatile
  private var activeRecoveryGrant: PinRecoveryGrant? = null

  @Volatile
  private var safPickerAwaitingResult: Boolean = false

  @Volatile
  private var pendingSafAction: PendingSafAction? = null

  private val dailyEntrySaveMutex = Mutex()

  private data class IndexedEntries(
    val entries: List<DailyEntry>,
    val byDate: Map<CycleDate, DailyEntry>
  )

  private data class AnalyticsProfileKey(
    val dob: CycleDate?,
    val defaultCycleLength: Int
  )

  private data class AnalyticsEntryKey(
    val date: CycleDate,
    val isPeriod: Boolean,
    val spotting: Boolean,
    val isPeriodStartOverride: Boolean,
    val isPeriodEndOverride: Boolean,
    val crampScore: Int,
    val moods: List<String>,
    val moodSwingLevel: MoodSwingLevel,
    val symptoms: List<String>,
    val sleepDurationHours: Float?,
    val energyLevel: Int?,
    val stressLevel: Int?,
    val activityLevel: ActivityLevel,
    val exerciseMinutes: Int?
  )

  private data class AnalyticsInputsKey(
    val profileKey: AnalyticsProfileKey?,
    val entryKeys: List<AnalyticsEntryKey>,
    val showFertileWindow: Boolean,
    val today: CycleDate,
    val window: AnalyticsWindow
  )

  private data class AnalyticsRequest(
    val key: AnalyticsInputsKey,
    val profile: UserProfile?,
    val entries: List<DailyEntry>
  )

  private data class CoreDataBundle(
    val profile: UserProfile?,
    val indexedEntries: IndexedEntries,
    val customOptions: List<CustomOption>,
    val preferences: AppPreferences,
    val currentDate: CycleDate,
    val analyticsWindow: AnalyticsWindow,
    val analytics: AnalyticsSnapshot
  )

  private data class SecurityUiOverlay(
    val unlocked: Boolean,
    val pinError: String?,
    val pinRecoveryError: String?,
    val pinRecoveryGrantToken: String?,
    val lockoutRemainingSeconds: Int,
    val isVerifyingPin: Boolean,
    val hasPendingSafAction: Boolean
  )

  private fun DailyEntry.toAnalyticsKey(): AnalyticsEntryKey = AnalyticsEntryKey(
    date = date,
    isPeriod = isPeriod,
    spotting = spotting,
    isPeriodStartOverride = isPeriodStartOverride,
    isPeriodEndOverride = isPeriodEndOverride,
    crampScore = crampScore,
    moods = moods,
    moodSwingLevel = moodSwingLevel,
    symptoms = symptoms,
    sleepDurationHours = sleepDurationHours,
    energyLevel = energyLevel,
    stressLevel = stressLevel,
    activityLevel = activityLevel,
    exerciseMinutes = exerciseMinutes
  )

  private val indexedEntriesFlow: Flow<IndexedEntries> = repository.entriesFlow
    .distinctUntilChanged()
    .map { entries ->
      IndexedEntries(
        entries = entries,
        byDate = entries.associateBy { it.date }
      )
    }
    .flowOn(analyticsDispatcher)

  private val analyticsSnapshotFlow: Flow<AnalyticsSnapshot> = combine(
    repository.profileFlow,
    repository.entriesFlow,
    repository.preferencesFlow.map { it.showFertileWindow }.distinctUntilChanged(),
    currentDateFlow,
    analyticsWindowFlow
  ) { profile, entries, showFertileWindow, today, window ->
    val key = AnalyticsInputsKey(
      profileKey = profile?.let { AnalyticsProfileKey(it.dob, it.defaultCycleLength) },
      entryKeys = entries.map { it.toAnalyticsKey() },
      showFertileWindow = showFertileWindow,
      today = today,
      window = window
    )
    AnalyticsRequest(key = key, profile = profile, entries = entries)
  }
    .distinctUntilChanged { old, new -> old.key == new.key }
    .conflate()
    .map { req ->
      analyticsCalculator(
        req.profile,
        req.entries,
        req.key.showFertileWindow,
        req.key.today,
        req.key.window
      )
    }
    .flowOn(analyticsDispatcher)

  private val coreBundleFlow = combine(
    repository.profileFlow,
    indexedEntriesFlow,
    repository.customOptionsFlow,
    repository.preferencesFlow,
    currentDateFlow,
    analyticsWindowFlow,
    analyticsSnapshotFlow
  ) { values ->
    @Suppress("UNCHECKED_CAST")
    CoreDataBundle(
      profile = values[0] as UserProfile?,
      indexedEntries = values[1] as IndexedEntries,
      customOptions = values[2] as List<CustomOption>,
      preferences = values[3] as AppPreferences,
      currentDate = values[4] as CycleDate,
      analyticsWindow = values[5] as AnalyticsWindow,
      analytics = values[6] as AnalyticsSnapshot
    )
  }

  private val recoveryOverlayFlow = combine(
    pinRecoveryErrorFlow,
    pinRecoveryGrantTokenFlow
  ) { recoveryError, grantToken ->
    recoveryError to grantToken
  }

  private val securityOverlayFlow = combine(
    pinUnlockedThisSession,
    pinErrorFlow,
    recoveryOverlayFlow,
    pinLockoutSecondsFlow,
    isVerifyingPinFlow,
    hasPendingSafFlow
  ) { values ->
    @Suppress("UNCHECKED_CAST")
    val recovery = values[2] as Pair<String?, String?>
    SecurityUiOverlay(
      unlocked = values[0] as Boolean,
      pinError = values[1] as String?,
      pinRecoveryError = recovery.first,
      pinRecoveryGrantToken = recovery.second,
      lockoutRemainingSeconds = values[3] as Int,
      isVerifyingPin = values[4] as Boolean,
      hasPendingSafAction = values[5] as Boolean
    )
  }

  val uiState: StateFlow<BloomUiState> = combine(
    coreBundleFlow,
    selectedDateFlow,
    securityOverlayFlow,
    saveStatusFlow,
    pendingImportFlow,
    backupMessageFlow,
    backupErrorFlow
  ) { values ->
    val bundle = values[0] as CoreDataBundle
    val selectedDate = values[1] as CycleDate
    val security = values[2] as SecurityUiOverlay
    val saveStatus = values[3] as String?
    val pendingImport = values[4] as ParsedWorkbookPreview?
    val backupMsg = values[5] as String?
    val backupErr = values[6] as String?

    val locked = bundle.preferences.pinEnabled && !security.unlocked
    BloomUiState(
      isLoaded = true,
      onboardingCompleted = bundle.preferences.onboardingCompleted,
      profile = bundle.profile,
      preferences = bundle.preferences,
      isPinLocked = locked,
      pinError = security.pinError,
      pinRecoveryError = if (locked) security.pinRecoveryError else null,
      pinRecoveryGrantToken = if (locked) security.pinRecoveryGrantToken else null,
      pinLockoutRemainingSeconds = security.lockoutRemainingSeconds,
      isVerifyingPin = security.isVerifyingPin,
      hasPendingBackupActionAfterUnlock = locked && security.hasPendingSafAction,
      entries = bundle.indexedEntries.entries,
      entriesByDate = bundle.indexedEntries.byDate,
      customOptions = bundle.customOptions,
      currentDate = bundle.currentDate,
      selectedDate = selectedDate,
      analyticsWindow = bundle.analyticsWindow,
      analytics = bundle.analytics,
      saveStatusMessage = saveStatus,
      pendingImportPreview = pendingImport,
      backupMessage = backupMsg,
      backupError = backupErr
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = BloomUiState(
      currentDate = currentDateFlow.value,
      selectedDate = selectedDateFlow.value
    )
  )

  init {
    viewModelScope.launch {
      authMutex.withLock {
        val prefs = repository.preferencesFlow.first()
        if (prefs.pinEnabled) {
          val remainingMs = computeRemainingLockoutMsLocked(prefs)
          if (remainingMs > 0L) {
            startLockoutTickerLocked(remainingMs)
            pinErrorFlow.value =
              "Too many incorrect attempts. Try again in ${PinThrottlePolicy.formatCooldown(remainingMs)}."
          }
        }
      }
    }
  }

  private fun computeRemainingLockoutMsLocked(prefs: AppPreferences): Long {
    val nowElapsed = clock.elapsedRealtimeMillis()
    if (sessionLockoutUntilElapsedMs > 0L) {
      val monoRemaining = sessionLockoutUntilElapsedMs - nowElapsed
      return if (monoRemaining > 0L) {
        monoRemaining.coerceAtMost(PinThrottlePolicy.MAX_LOCKOUT_MS)
      } else {
        sessionLockoutUntilElapsedMs = 0L
        0L
      }
    }

    if (!hydratedPersistedLockout) {
      hydratedPersistedLockout = true
      if (prefs.pinLockoutDurationMs > 0L && prefs.pinLockoutUntilEpochMs > 0L) {
        val cappedDuration = prefs.pinLockoutDurationMs.coerceIn(0L, PinThrottlePolicy.MAX_LOCKOUT_MS)
        val nowEpoch = clock.currentTimeMillis()
        val remaining = when {
          // Wall clock moved backward past lockout start -> enforce capped cooldown without permanent lockout
          nowEpoch < prefs.pinLockoutSetEpochMs -> cappedDuration
          nowEpoch >= prefs.pinLockoutUntilEpochMs -> 0L
          else -> (prefs.pinLockoutUntilEpochMs - nowEpoch).coerceIn(0L, cappedDuration)
        }
        if (remaining > 0L) {
          sessionLockoutUntilElapsedMs = nowElapsed + remaining
          return remaining
        }
      }
    }
    return 0L
  }

  private fun startLockoutTickerLocked(initialRemainingMs: Long) {
    lockoutTickerJob?.cancel()
    val deadlineElapsed = clock.elapsedRealtimeMillis() + initialRemainingMs.coerceAtLeast(0L)
    sessionLockoutUntilElapsedMs = deadlineElapsed
    pinLockoutSecondsFlow.value = ceil(initialRemainingMs / 1000.0).toInt().coerceAtLeast(1)

    lockoutTickerJob = viewModelScope.launch {
      while (true) {
        val remaining = deadlineElapsed - clock.elapsedRealtimeMillis()
        if (remaining <= 0L) {
          pinLockoutSecondsFlow.value = 0
          pinErrorFlow.value = null
          break
        }
        pinLockoutSecondsFlow.value = ceil(remaining / 1000.0).toInt().coerceAtLeast(1)
        pinErrorFlow.value =
          "Too many incorrect attempts. Try again in ${PinThrottlePolicy.formatCooldown(remaining)}."
        delay(500L)
      }
    }
  }

  fun unlockWithPin(pinAttempt: String) {
    viewModelScope.launch {
      var actionToRunAfterUnlock: PendingSafAction? = null
      authMutex.withLock {
        val prefs = repository.preferencesFlow.first()
        if (!prefs.pinEnabled) {
          pinUnlockedThisSession.value = true
          pinErrorFlow.value = null
          pinLockoutSecondsFlow.value = 0
          actionToRunAfterUnlock = popPendingSafAction()
          return@withLock
        }

        val activeRemainingMs = computeRemainingLockoutMsLocked(prefs)
        if (activeRemainingMs > 0L) {
          startLockoutTickerLocked(activeRemainingMs)
          pinErrorFlow.value =
            "Too many incorrect attempts. Try again in ${PinThrottlePolicy.formatCooldown(activeRemainingMs)}."
          return@withLock
        }

        isVerifyingPinFlow.value = true
        try {
          val outcome = withContext(Dispatchers.Default) {
            PinSecurity.verifyPinDetailed(
              pin = pinAttempt,
              encodedHash = prefs.pinHash,
              legacySalt = prefs.pinSalt
            )
          }

          when (outcome) {
            is PinSecurity.VerificationOutcome.Valid -> {
              if (outcome.needsMigrationToV2) {
                val upgradedHash = withContext(Dispatchers.Default) {
                  PinSecurity.hashPin(pinAttempt)
                }
                repository.upgradeLegacyPinHashAndClearFailures(upgradedHash)
              } else if (prefs.pinFailedAttempts > 0 || prefs.pinLockoutDurationMs > 0L || prefs.pinLockoutUntilEpochMs > 0L) {
                repository.clearPinFailureState()
              }

              lockoutTickerJob?.cancel()
              sessionLockoutUntilElapsedMs = 0L
              hydratedPersistedLockout = true
              pinLockoutSecondsFlow.value = 0
              pinErrorFlow.value = null
              revokeRecoveryGrantImmediate()
              pinRecoveryErrorFlow.value = null
              pinUnlockedThisSession.value = true
              actionToRunAfterUnlock = popPendingSafAction()
            }

            PinSecurity.VerificationOutcome.Invalid,
            PinSecurity.VerificationOutcome.Malformed -> {
              val nextAttempts = prefs.pinFailedAttempts + 1
              val durationMs = PinThrottlePolicy.lockoutDurationForAttempts(nextAttempts)
              val nowEpoch = clock.currentTimeMillis()
              val untilEpoch = if (durationMs > 0L) nowEpoch + durationMs else 0L
              val setEpoch = if (durationMs > 0L) nowEpoch else 0L

              repository.recordFailedPinAttempt(
                failedAttempts = nextAttempts,
                lockoutUntilEpochMs = untilEpoch,
                lockoutSetEpochMs = setEpoch,
                lockoutDurationMs = durationMs
              )
              hydratedPersistedLockout = true

              if (durationMs > 0L) {
                startLockoutTickerLocked(durationMs)
                pinErrorFlow.value =
                  "Too many incorrect attempts. Try again in ${PinThrottlePolicy.formatCooldown(durationMs)}."
              } else {
                val remainingBeforeCooldown = PinThrottlePolicy.MAX_FREE_ATTEMPTS - nextAttempts
                pinErrorFlow.value = if (remainingBeforeCooldown == 1) {
                  "Incorrect PIN. 1 attempt remaining before cooldown."
                } else {
                  "Incorrect PIN. Please try again."
                }
              }
            }
          }
        } finally {
          isVerifyingPinFlow.value = false
        }
      }

      when (val deferred = actionToRunAfterUnlock) {
        is PendingSafAction.Export -> executeExportInternal(deferred.appContext, deferred.uri)
        is PendingSafAction.ImportPreview -> executeImportPreviewInternal(deferred.appContext, deferred.uri)
        null -> Unit
      }
    }
  }

  private fun popPendingSafAction(): PendingSafAction? {
    val action = pendingSafAction
    pendingSafAction = null
    hasPendingSafFlow.value = false
    return action
  }

  fun onLaunchingSafPicker() {
    safPickerAwaitingResult = true
  }

  fun onSafPickerCancelled() {
    safPickerAwaitingResult = false
    popPendingSafAction()
  }

  private fun revokeRecoveryGrantImmediate() {
    recoveryGeneration.incrementAndGet()
    pendingRecoveryGeneration = -1L
    deviceAuthPromptInFlight = false
    activeRecoveryGrant = null
    pinRecoveryGrantTokenFlow.value = null
  }

  /**
   * Marks that an Android system biometric/device-credential prompt is being launched.
   * Must be called immediately before invoking BiometricPrompt or KeyguardManager's
   * confirm-device-credential activity so expected ON_STOP lifecycle transitions do not
   * discard the pending authentication result.
   */
  fun onLaunchingDeviceAuthRecovery() {
    val gen = recoveryGeneration.incrementAndGet()
    pendingRecoveryGeneration = gen
    deviceAuthPromptInFlight = true
    activeRecoveryGrant = null
    pinRecoveryGrantTokenFlow.value = null
    pinRecoveryErrorFlow.value = null
  }

  /**
   * Authorizes a short-lived, one-time, in-memory PIN recovery grant strictly upon
   * a successful Android system biometric or device-credential authentication callback.
   */
  fun onDeviceAuthRecoverySucceeded() {
    if (!deviceAuthPromptInFlight) return
    val expectedGeneration = pendingRecoveryGeneration
    deviceAuthPromptInFlight = false
    pendingRecoveryGeneration = -1L

    viewModelScope.launch {
      authMutex.withLock {
        if (recoveryGeneration.get() != expectedGeneration) return@withLock
        val prefs = repository.preferencesFlow.first()
        if (!prefs.pinEnabled || pinUnlockedThisSession.value) {
          activeRecoveryGrant = null
          pinRecoveryGrantTokenFlow.value = null
          return@withLock
        }
        val nowElapsed = clock.elapsedRealtimeMillis()
        val grant = PinRecoveryGrant(
          token = PinSecurity.generateSalt(),
          issuedAtElapsedMs = nowElapsed,
          expiresAtElapsedMs = nowElapsed + PIN_RECOVERY_GRANT_TTL_MS,
          consumed = false
        )
        activeRecoveryGrant = grant
        pinRecoveryGrantTokenFlow.value = grant.token
        pinRecoveryErrorFlow.value = null
      }
    }
  }

  /**
   * Handles system authentication errors/failures without incrementing BloomCycle's
   * incorrect-PIN counter or altering PIN lockout state.
   */
  fun onDeviceAuthRecoveryFailed(message: String) {
    revokeRecoveryGrantImmediate()
    pinRecoveryErrorFlow.value = message
  }

  /**
   * Handles user cancellation of system authentication cleanly without error noise
   * and without incrementing BloomCycle's incorrect-PIN counter.
   */
  fun onDeviceAuthRecoveryCancelled() {
    revokeRecoveryGrantImmediate()
    pinRecoveryErrorFlow.value = null
  }

  /**
   * Invalidates the in-memory recovery grant when the user cancels new PIN setup.
   */
  fun cancelPinRecovery() {
    revokeRecoveryGrantImmediate()
    pinRecoveryErrorFlow.value = null
  }

  /**
   * Dedicated PIN recovery reset path. Requires a valid, unconsumed, unexpired in-memory
   * recovery grant issued by Android system authentication. Updates ONLY PIN-related
   * preferences (fresh PBKDF2-HMAC-SHA256 hash + cleared lockout state), preserves all Room
   * records and other settings, unlocks the session, and consumes the grant atomically.
   */
  fun completePinRecovery(newPin: String, grantToken: String) {
    viewModelScope.launch {
      authMutex.withLock {
        val grant = activeRecoveryGrant
        if (grant == null || grant.consumed) {
          pinRecoveryGrantTokenFlow.value = null
          pinRecoveryErrorFlow.value = "Device verification is required before resetting your PIN."
          return@withLock
        }

        val tokenMatches = grantToken.isNotEmpty() && MessageDigest.isEqual(
          grant.token.toByteArray(Charsets.UTF_8),
          grantToken.toByteArray(Charsets.UTF_8)
        )
        if (!tokenMatches) {
          return@withLock
        }

        val nowElapsed = clock.elapsedRealtimeMillis()
        if (!grant.isActiveAt(nowElapsed)) {
          revokeRecoveryGrantImmediate()
          pinRecoveryErrorFlow.value = "Device verification expired. Please verify again to reset your PIN."
          return@withLock
        }

        if (!PinSecurity.isValidPinFormat(newPin)) {
          pinRecoveryErrorFlow.value = "Please enter a valid 4-digit PIN."
          return@withLock
        }

        val prefs = repository.preferencesFlow.first()
        if (!prefs.pinEnabled) {
          revokeRecoveryGrantImmediate()
          return@withLock
        }

        // Consume the one-time grant before writing so it can never be reused.
        activeRecoveryGrant = grant.copy(consumed = true)
        revokeRecoveryGrantImmediate()

        repository.resetPinAfterRecovery(newPin)

        lockoutTickerJob?.cancel()
        sessionLockoutUntilElapsedMs = 0L
        hydratedPersistedLockout = true
        pinLockoutSecondsFlow.value = 0
        pinErrorFlow.value = null
        pinRecoveryErrorFlow.value = null
        popPendingSafAction()
        pinUnlockedThisSession.value = true
        showSavedStatus("PIN reset locally")
      }
    }
  }

  fun lockAppNow(fromLifecycleStop: Boolean = false) {
    pinUnlockedThisSession.value = false
    pendingImportFlow.value = null
    saveStatusFlow.value = null
    if (!fromLifecycleStop || !safPickerAwaitingResult) {
      safPickerAwaitingResult = false
      popPendingSafAction()
    }
    // Preserve in-flight device-credential prompt across expected ON_STOP lifecycle transitions,
    // but always invalidate any already-issued recovery grant on genuine app backgrounding or lock.
    if (!fromLifecycleStop || !deviceAuthPromptInFlight) {
      revokeRecoveryGrantImmediate()
    }
    if (pinLockoutSecondsFlow.value <= 0) {
      pinErrorFlow.value = null
    }
  }

  fun clearPinError() {
    pinRecoveryErrorFlow.value = null
    if (pinLockoutSecondsFlow.value <= 0) {
      pinErrorFlow.value = null
    }
  }

  private suspend fun isAuthenticatedSession(): Boolean {
    val prefs = repository.preferencesFlow.first()
    return !prefs.pinEnabled || pinUnlockedThisSession.value
  }

  private suspend fun canPerformImportRestore(): Boolean {
    val prefs = repository.preferencesFlow.first()
    if (!prefs.onboardingCompleted && !prefs.pinEnabled) return true
    return !prefs.pinEnabled || pinUnlockedThisSession.value
  }

  fun completeOnboarding(
    profile: UserProfile,
    pastCycles: List<PastCycleRange>,
    optionalPin: String?
  ) {
    viewModelScope.launch {
      authMutex.withLock {
        val currentPrefs = repository.preferencesFlow.first()
        if (currentPrefs.onboardingCompleted && currentPrefs.pinEnabled && !pinUnlockedThisSession.value) {
          return@withLock
        }
        repository.completeOnboarding(profile, pastCycles, optionalPin)
        if (!optionalPin.isNullOrBlank()) {
          pinUnlockedThisSession.value = true
          sessionLockoutUntilElapsedMs = 0L
          hydratedPersistedLockout = true
          pinLockoutSecondsFlow.value = 0
          pinErrorFlow.value = null
        }
      }
    }
  }

  fun refreshCurrentDate(): Boolean {
    dateRefreshInvocations.incrementAndGet()
    val actualToday = currentDateProvider()
    val previousToday = currentDateFlow.value
    if (actualToday != previousToday) {
      currentDateFlow.value = actualToday
      if (selectedDateFlow.value == previousToday) {
        selectedDateFlow.value = actualToday
      }
      return true
    }
    return false
  }

  fun selectDate(date: CycleDate) {
    selectedDateFlow.value = date
  }

  fun setAnalyticsWindow(window: AnalyticsWindow) {
    analyticsWindowFlow.value = window
  }

  fun saveDailyEntry(entry: DailyEntry) {
    viewModelScope.launch {
      dailyEntrySaveMutex.withLock {
        if (!isAuthenticatedSession()) return@withLock
        repository.saveDailyEntry(entry)
        syncRemindersWithLatestData()
        showSavedStatus("Saved locally")
      }
    }
  }

  fun quickTogglePeriodToday() {
    viewModelScope.launch {
      if (!isAuthenticatedSession()) return@launch
      refreshCurrentDate()
      val today = currentDateFlow.value
      val currentEntries = repository.entriesFlow.first()
      val existing = currentEntries.firstOrNull { it.date == today } ?: DailyEntry(date = today)
      val nextIsPeriod = !existing.isPeriod
      val updated = existing.copy(
        isPeriod = nextIsPeriod,
        flowLevel = if (nextIsPeriod && existing.flowLevel == FlowLevel.NONE) {
          FlowLevel.MEDIUM
        } else if (!nextIsPeriod) {
          FlowLevel.NONE
        } else existing.flowLevel
      )
      repository.saveDailyEntry(updated)
      syncRemindersWithLatestData()
      showSavedStatus("Saved locally")
    }
  }

  fun addCustomOption(type: CustomOptionType, label: String) {
    viewModelScope.launch {
      if (!isAuthenticatedSession()) return@launch
      repository.addCustomOption(type, label)
    }
  }

  fun deleteCustomOption(id: Long) {
    viewModelScope.launch {
      if (!isAuthenticatedSession()) return@launch
      repository.deleteCustomOption(id)
    }
  }

  fun updateProfile(profile: UserProfile) {
    viewModelScope.launch {
      if (!isAuthenticatedSession()) return@launch
      repository.saveProfile(profile)
      syncRemindersWithLatestData()
      showSavedStatus("Profile updated locally")
    }
  }

  fun setShowFertileWindow(show: Boolean) {
    viewModelScope.launch {
      if (!isAuthenticatedSession()) return@launch
      repository.setShowFertileWindow(show)
      syncRemindersWithLatestData()
    }
  }

  fun setDarkThemePreference(mode: String) {
    viewModelScope.launch {
      if (!isAuthenticatedSession()) return@launch
      repository.setDarkThemePreference(mode)
    }
  }

  fun setHideSensitiveInfo(hide: Boolean) {
    viewModelScope.launch {
      if (!isAuthenticatedSession()) return@launch
      repository.setHideSensitiveInfo(hide)
      syncRemindersWithLatestData()
    }
  }

  fun setLanguageLabel(language: String) {
    viewModelScope.launch {
      if (!isAuthenticatedSession()) return@launch
      repository.setLanguageLabel(language)
    }
  }

  fun setUnitSystem(unitSystem: String) {
    viewModelScope.launch {
      if (!isAuthenticatedSession()) return@launch
      repository.setUnitSystem(unitSystem)
    }
  }

  fun updateExtendedProfile(
    heightCm: Int? = null,
    clearHeight: Boolean = false,
    weightKg: Int? = null,
    clearWeight: Boolean = false,
    bodyFatEstimate: String? = null,
    bloodGroup: String? = null,
    lifestyle: String? = null,
    healthGoal: String? = null
  ) {
    viewModelScope.launch {
      if (!isAuthenticatedSession()) return@launch
      repository.updateExtendedProfile(
        heightCm = heightCm,
        clearHeight = clearHeight,
        weightKg = weightKg,
        clearWeight = clearWeight,
        bodyFatEstimate = bodyFatEstimate,
        bloodGroup = bloodGroup,
        lifestyle = lifestyle,
        healthGoal = healthGoal
      )
      showSavedStatus("Profile updated locally")
    }
  }

  fun savePickedProfileAvatar(context: Context, uri: Uri) {
    val appContext = context.applicationContext
    viewModelScope.launch {
      if (!isAuthenticatedSession()) return@launch
      val saved = withContext(Dispatchers.IO) {
        ProfileAvatarStorage.savePickedAvatar(appContext, uri)
      }
      if (saved != null) {
        repository.setProfileAvatar(saved.localFilePath, saved.persistedUriString)
        showSavedStatus("Profile photo updated")
      } else {
        showSavedStatus("Unable to read selected photo")
      }
    }
  }

  fun clearProfileAvatar(context: Context) {
    val appContext = context.applicationContext
    viewModelScope.launch {
      if (!isAuthenticatedSession()) return@launch
      withContext(Dispatchers.IO) {
        ProfileAvatarStorage.clearSavedAvatar(appContext)
      }
      repository.setProfileAvatar("", "")
      showSavedStatus("Profile photo reset")
    }
  }

  fun updateReminderPreferences(transform: (AppPreferences) -> AppPreferences) {
    viewModelScope.launch {
      if (!isAuthenticatedSession()) return@launch
      repository.updateReminderPreferences(transform)
      syncRemindersWithLatestData()
    }
  }

  fun syncRemindersNow() {
    viewModelScope.launch {
      syncRemindersWithLatestData()
    }
  }

  private suspend fun syncRemindersWithLatestData() {
    val prefs = repository.preferencesFlow.first()
    if (!prefs.masterNotificationsEnabled) {
      reminderSyncHandler(prefs, null)
      return
    }
    val profile = repository.profileFlow.first()
    val entries = repository.entriesFlow.first()
    val snapshot = withContext(analyticsDispatcher) {
      analyticsCalculator(
        profile,
        entries,
        prefs.showFertileWindow,
        currentDateFlow.value,
        AnalyticsWindow.ALL
      )
    }
    reminderSyncHandler(prefs, snapshot.prediction)
  }

  fun setPin(pin: String) {
    viewModelScope.launch {
      authMutex.withLock {
        val prefs = repository.preferencesFlow.first()
        if (prefs.pinEnabled && !pinUnlockedThisSession.value) return@withLock
        if (!PinSecurity.isValidPinFormat(pin)) return@withLock
        repository.setPin(pin)
        sessionLockoutUntilElapsedMs = 0L
        hydratedPersistedLockout = true
        lockoutTickerJob?.cancel()
        pinLockoutSecondsFlow.value = 0
        pinErrorFlow.value = null
        pinUnlockedThisSession.value = true
        showSavedStatus("Local PIN lock enabled")
      }
    }
  }

  fun disablePin() {
    viewModelScope.launch {
      authMutex.withLock {
        val prefs = repository.preferencesFlow.first()
        if (prefs.pinEnabled && !pinUnlockedThisSession.value) return@withLock
        repository.disablePin()
        sessionLockoutUntilElapsedMs = 0L
        hydratedPersistedLockout = true
        lockoutTickerJob?.cancel()
        pinLockoutSecondsFlow.value = 0
        pinErrorFlow.value = null
        pinUnlockedThisSession.value = true
        showSavedStatus("PIN lock disabled")
      }
    }
  }

  fun exportToExcelUri(context: Context, uri: Uri) {
    val cameFromSafPicker = safPickerAwaitingResult
    safPickerAwaitingResult = false
    val appContext = context.applicationContext

    viewModelScope.launch {
      if (!isAuthenticatedSession()) {
        if (cameFromSafPicker) {
          pendingSafAction = PendingSafAction.Export(appContext, uri)
          hasPendingSafFlow.value = true
        } else {
          backupErrorFlow.value = "Unlock with your PIN before exporting backups."
        }
        return@launch
      }
      executeExportInternal(appContext, uri)
    }
  }

  private suspend fun executeExportInternal(context: Context, uri: Uri) {
    if (!isAuthenticatedSession()) return
    backupErrorFlow.value = null
    backupMessageFlow.value = null

    val prefs = repository.preferencesFlow.first()
    val profile = repository.profileFlow.first()
    val entries = repository.entriesFlow.first()
    refreshCurrentDate()
    val snapshot = withContext(analyticsDispatcher) {
      analyticsCalculator(
        profile,
        entries,
        prefs.showFertileWindow,
        currentDateFlow.value,
        analyticsWindowFlow.value
      )
    }

    val result = withContext(Dispatchers.IO) {
      runCatching {
        context.contentResolver.openOutputStream(uri)?.use { out ->
          ExcelXlsxEngine.exportWorkbook(out, profile, entries, snapshot)
        } ?: error("Unable to open destination file for writing.")
      }
    }
    result.fold(
      onSuccess = {
        backupMessageFlow.value = "Exported ${entries.size} daily log(s) to Excel (.xlsx)."
      },
      onFailure = { err ->
        backupErrorFlow.value = "Export failed: ${err.message ?: "Unknown error"}"
      }
    )
  }

  fun previewExcelImportUri(context: Context, uri: Uri) {
    val cameFromSafPicker = safPickerAwaitingResult
    safPickerAwaitingResult = false
    val appContext = context.applicationContext

    viewModelScope.launch {
      if (!canPerformImportRestore()) {
        if (cameFromSafPicker) {
          pendingSafAction = PendingSafAction.ImportPreview(appContext, uri)
          hasPendingSafFlow.value = true
        } else {
          backupErrorFlow.value = "Unlock with your PIN before importing backups."
        }
        return@launch
      }
      executeImportPreviewInternal(appContext, uri)
    }
  }

  private suspend fun executeImportPreviewInternal(context: Context, uri: Uri) {
    if (!canPerformImportRestore()) return
    backupErrorFlow.value = null
    backupMessageFlow.value = null
    val result = withContext(Dispatchers.IO) {
      runCatching {
        context.contentResolver.openInputStream(uri)?.use { input ->
          ExcelXlsxEngine.parseWorkbook(input)
        } ?: error("Unable to read selected file.")
      }
    }
    result.fold(
      onSuccess = { preview ->
        if (preview.entries.isEmpty() && preview.profile == null) {
          backupErrorFlow.value = "No valid BloomCycle entries were found in that workbook."
        } else {
          pendingImportFlow.value = preview
        }
      },
      onFailure = { err ->
        backupErrorFlow.value = "Import failed: ${err.message ?: "Unsupported workbook format"}"
      }
    )
  }

  fun dismissImportPreview() {
    pendingImportFlow.value = null
  }

  fun confirmImport(mode: ImportMode) {
    val preview = pendingImportFlow.value ?: return
    viewModelScope.launch {
      if (!canPerformImportRestore()) {
        pendingImportFlow.value = null
        backupErrorFlow.value = "Unlock with your PIN before restoring data."
        return@launch
      }
      repository.applyWorkbookImport(preview, mode)
      syncRemindersWithLatestData()
      pendingImportFlow.value = null
      backupMessageFlow.value = "Restored ${preview.entries.size} day(s) from Excel (${mode.name.lowercase()})."
    }
  }

  fun clearBackupBanners() {
    backupMessageFlow.value = null
    backupErrorFlow.value = null
  }

  fun clearAllLocalData() {
    viewModelScope.launch {
      authMutex.withLock {
        val prefs = repository.preferencesFlow.first()
        if (prefs.pinEnabled && !pinUnlockedThisSession.value) return@withLock
        repository.clearAllLocalData()
        clearLocalSideEffectsHandler()
        popPendingSafAction()
        safPickerAwaitingResult = false
        revokeRecoveryGrantImmediate()
        pinRecoveryErrorFlow.value = null
        pendingImportFlow.value = null
        sessionLockoutUntilElapsedMs = 0L
        hydratedPersistedLockout = false
        lockoutTickerJob?.cancel()
        pinLockoutSecondsFlow.value = 0
        pinErrorFlow.value = null
        pinUnlockedThisSession.value = false
        val today = currentDateProvider()
        currentDateFlow.value = today
        selectedDateFlow.value = today
      }
    }
  }

  private fun showSavedStatus(message: String) {
    saveStatusJob?.cancel()
    saveStatusFlow.value = message
    saveStatusJob = viewModelScope.launch {
      delay(2200)
      saveStatusFlow.value = null
    }
  }
}

class MainViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
  @Suppress("UNCHECKED_CAST")
  override fun <T : ViewModel> create(modelClass: Class<T>): T {
    val db = BloomDatabase.getInstance(context)
    val prefs = PreferencesStore(context.applicationContext)
    val repo = BloomRepository(
      profileDao = db.userProfileDao(),
      entryDao = db.dailyEntryDao(),
      cycleDao = db.cycleDao(),
      customOptionDao = db.customOptionDao(),
      preferencesStore = prefs,
      database = db
    )
    val appCtx = context.applicationContext
    return MainViewModel(
      repository = repo,
      reminderSyncHandler = { currentPrefs, prediction ->
        BloomReminderScheduler.syncSchedules(appCtx, currentPrefs, prediction)
      },
      clearLocalSideEffectsHandler = {
        BloomReminderScheduler.cancelAll(appCtx)
        ProfileAvatarStorage.clearSavedAvatar(appCtx)
      }
    ) as T
  }
}
