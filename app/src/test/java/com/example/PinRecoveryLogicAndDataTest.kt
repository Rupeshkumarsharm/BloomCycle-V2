package com.example

import android.app.KeyguardManager
import android.content.Context
import android.os.Looper
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.BloomDatabase
import com.example.data.BloomRepository
import com.example.data.PreferencesStore
import com.example.domain.model.CustomOptionType
import com.example.domain.model.DailyEntry
import com.example.domain.model.FlowLevel
import com.example.domain.model.RelationshipStatus
import com.example.domain.model.UserProfile
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.SecurityClock
import com.example.util.CycleDate
import com.example.util.DeviceAuthCapabilities
import com.example.util.DeviceAuthPlan
import com.example.util.DeviceAuthPolicy
import com.example.util.DeviceAuthRecoveryHelper
import com.example.util.DeviceAuthUnavailableReason
import com.example.util.PinSecurity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PinRecoveryLogicAndDataTest {

  private lateinit var context: Context
  private lateinit var db: BloomDatabase
  private lateinit var prefsStore: PreferencesStore
  private lateinit var repo: BloomRepository

  private class FakeSecurityClock(
    var epochMs: Long = 1_760_000_000_000L,
    var elapsedMs: Long = 100_000L
  ) : SecurityClock {
    override fun currentTimeMillis(): Long = epochMs
    override fun elapsedRealtimeMillis(): Long = elapsedMs
  }

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    db = Room.inMemoryDatabaseBuilder(context, BloomDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    prefsStore = PreferencesStore(context)
    repo = BloomRepository(
      profileDao = db.userProfileDao(),
      entryDao = db.dailyEntryDao(),
      cycleDao = db.cycleDao(),
      customOptionDao = db.customOptionDao(),
      preferencesStore = prefsStore,
      database = db
    )
  }

  @After
  fun tearDown() {
    shadowOf(Looper.getMainLooper()).idle()
    runBlocking { prefsStore.clearAllPreferences() }
    db.close()
  }

  private suspend fun seedRichUserDataAndPin(pin: String = "1234") {
    val profile = UserProfile(
      id = "u-recovery-1",
      name = "Elena",
      dob = CycleDate(1995, 4, 22),
      relationshipStatus = RelationshipStatus.CUSTOM,
      customRelationshipLabel = "Engaged",
      defaultCycleLength = 29,
      createdAtMillis = 1_700_000_000_000L
    )
    repo.saveProfile(profile)

    val entries = listOf(
      DailyEntry(
        date = CycleDate(2026, 8, 1),
        isPeriod = true,
        flowLevel = FlowLevel.MEDIUM,
        isPeriodStartOverride = true,
        crampScore = 3,
        moods = listOf("Calm", "Focused"),
        symptoms = listOf("Fatigue"),
        sleepDurationHours = 7.5f,
        notes = "Cycle 1 day 1"
      ),
      DailyEntry(
        date = CycleDate(2026, 8, 2),
        isPeriod = true,
        flowLevel = FlowLevel.HEAVY,
        crampScore = 4,
        symptoms = listOf("Bloating", "Headache"),
        notes = "Cycle 1 day 2"
      ),
      DailyEntry(
        date = CycleDate(2026, 8, 30),
        isPeriod = true,
        flowLevel = FlowLevel.MEDIUM,
        isPeriodStartOverride = true,
        crampScore = 2,
        moods = listOf("Steady"),
        sleepDurationHours = 8.0f,
        notes = "Cycle 2 day 1"
      ),
      DailyEntry(
        date = CycleDate(2026, 9, 12),
        isPeriod = false,
        spotting = true,
        crampScore = 1,
        notes = "Mid-cycle note preserved"
      )
    )
    entries.forEach { repo.saveDailyEntry(it) }

    repo.addCustomOption(CustomOptionType.MOOD, "Grounded")
    repo.addCustomOption(CustomOptionType.SYMPTOM, "Backache")
    repo.addCustomOption(CustomOptionType.TAG, "Travel")

    prefsStore.setShowFertileWindow(false)
    prefsStore.setDarkThemePreference("DARK")
    prefsStore.setOnboardingCompletedWithOptionalPin(pin)
  }

  @Test
  fun `successful system auth permits PIN recovery, preserves all Room and non-PIN data, and rejects old PIN`() = runBlocking {
    seedRichUserDataAndPin(pin = "1234")

    val origProfile = db.userProfileDao().getProfileOnce()
    val origEntries = db.dailyEntryDao().getAllEntriesOnce()
    val origCycles = db.cycleDao().observeAllCycles().first()
    val origOptions = db.customOptionDao().getAllOptionsOnce()
    val origPrefs = prefsStore.preferencesFlow.first()

    assertNotNull(origProfile)
    assertEquals(4, origEntries.size)
    assertTrue("Expected derived cycle history before recovery", origCycles.isNotEmpty())
    assertEquals(3, origOptions.size)
    assertTrue(origPrefs.pinEnabled)
    assertTrue(origPrefs.onboardingCompleted)
    assertFalse(origPrefs.showFertileWindow)
    assertEquals("DARK", origPrefs.darkThemePreference)

    val clock = FakeSecurityClock()
    val vm = MainViewModel(repo, clock)
    val collector = CoroutineScope(Dispatchers.Unconfined).launch { vm.uiState.collect {} }
    try {
      pumpMainAndWait { vm.uiState.value.isLoaded && vm.uiState.value.isPinLocked }

      // Launch system auth + simulate expected Android ON_STOP during system credential activity
      vm.onLaunchingDeviceAuthRecovery()
      vm.lockAppNow(fromLifecycleStop = true)
      vm.onDeviceAuthRecoverySucceeded()
      pumpMainAndWait { vm.uiState.value.pinRecoveryGrantToken != null }

      val grantToken = checkNotNull(vm.uiState.value.pinRecoveryGrantToken)
      vm.completePinRecovery(newPin = "8492", grantToken = grantToken)
      pumpMainAndWait { !vm.uiState.value.isPinLocked && vm.uiState.value.pinRecoveryGrantToken == null }

      val postPrefs = prefsStore.preferencesFlow.first()
      // Only PIN-related preferences changed
      assertTrue("PIN must remain enabled after recovery", postPrefs.pinEnabled)
      assertTrue("Onboarding must remain completed after recovery", postPrefs.onboardingCompleted)
      assertEquals(origPrefs.showFertileWindow, postPrefs.showFertileWindow)
      assertEquals(origPrefs.darkThemePreference, postPrefs.darkThemePreference)
      assertEquals("", postPrefs.pinSalt)
      assertNotEquals("New PIN must use a freshly salted hash", origPrefs.pinHash, postPrefs.pinHash)
      assertTrue(postPrefs.pinHash.startsWith("v2\$pbkdf2-hmac-sha256\$"))
      assertEquals(0, postPrefs.pinFailedAttempts)
      assertEquals(0L, postPrefs.pinLockoutUntilEpochMs)
      assertEquals(0L, postPrefs.pinLockoutDurationMs)

      // New PIN verifies; old PIN no longer verifies
      assertTrue(PinSecurity.verifyPin("8492", postPrefs.pinHash))
      assertFalse(PinSecurity.verifyPin("1234", postPrefs.pinHash))

      // Every Room record remains byte-for-byte / logically identical
      assertEquals(origProfile, db.userProfileDao().getProfileOnce())
      assertEquals(origEntries, db.dailyEntryDao().getAllEntriesOnce())
      assertEquals(origCycles, db.cycleDao().observeAllCycles().first())
      assertEquals(origOptions, db.customOptionDao().getAllOptionsOnce())

      // Re-lock and confirm user can unlock with new PIN while old PIN fails
      vm.lockAppNow(fromLifecycleStop = false)
      pumpMainAndWait { vm.uiState.value.isPinLocked }

      vm.unlockWithPin("1234")
      pumpMainAndWait { prefsStore.preferencesFlow.first().pinFailedAttempts == 1 }
      assertTrue(vm.uiState.value.isPinLocked)

      vm.unlockWithPin("8492")
      pumpMainAndWait { !vm.uiState.value.isPinLocked }
      assertEquals("Elena", vm.uiState.value.profile?.name)
      assertEquals(4, vm.uiState.value.entries.size)
    } finally {
      collector.cancel()
    }
  }

  @Test
  fun `failed, cancelled, and unavailable device auth do not authorize recovery, do not increment PIN failures, and preserve all data`() = runBlocking {
    seedRichUserDataAndPin(pin = "2468")
    val origProfile = db.userProfileDao().getProfileOnce()
    val origEntries = db.dailyEntryDao().getAllEntriesOnce()
    val origCycles = db.cycleDao().observeAllCycles().first()
    val origOptions = db.customOptionDao().getAllOptionsOnce()
    val origPrefs = prefsStore.preferencesFlow.first()

    val clock = FakeSecurityClock()
    val vm = MainViewModel(repo, clock)
    val collector = CoroutineScope(Dispatchers.Unconfined).launch { vm.uiState.collect {} }
    try {
      pumpMainAndWait { vm.uiState.value.isLoaded && vm.uiState.value.isPinLocked }

      // 1. Out-of-band onDeviceAuthRecoverySucceeded without launching prompt must NOT authorize
      vm.onDeviceAuthRecoverySucceeded()
      settleCoroutinesAndLooper()
      assertNull(vm.uiState.value.pinRecoveryGrantToken)

      // 2. Failed device auth must NOT authorize recovery and must NOT increment PIN failures
      vm.onLaunchingDeviceAuthRecovery()
      vm.onDeviceAuthRecoveryFailed("Device authentication is currently unavailable.")
      settleCoroutinesAndLooper()
      assertNull(vm.uiState.value.pinRecoveryGrantToken)
      assertTrue(vm.uiState.value.isPinLocked)
      assertEquals("Device authentication is currently unavailable.", vm.uiState.value.pinRecoveryError)
      assertEquals(0, prefsStore.preferencesFlow.first().pinFailedAttempts)

      // 3. Cancelled device auth must NOT authorize recovery and must NOT increment PIN failures
      vm.onLaunchingDeviceAuthRecovery()
      vm.onDeviceAuthRecoveryCancelled()
      settleCoroutinesAndLooper()
      assertNull(vm.uiState.value.pinRecoveryGrantToken)
      assertTrue(vm.uiState.value.isPinLocked)
      assertNull(vm.uiState.value.pinRecoveryError)
      assertEquals(0, prefsStore.preferencesFlow.first().pinFailedAttempts)

      // 4. Attempting completePinRecovery with forged token must fail
      vm.completePinRecovery(newPin = "9999", grantToken = "forged-token")
      settleCoroutinesAndLooper()
      assertTrue(vm.uiState.value.isPinLocked)

      // 5. All Room records and DataStore preferences remain completely unchanged
      assertEquals(origProfile, db.userProfileDao().getProfileOnce())
      assertEquals(origEntries, db.dailyEntryDao().getAllEntriesOnce())
      assertEquals(origCycles, db.cycleDao().observeAllCycles().first())
      assertEquals(origOptions, db.customOptionDao().getAllOptionsOnce())
      assertEquals(origPrefs, prefsStore.preferencesFlow.first())
    } finally {
      collector.cancel()
    }
  }

  @Test
  fun `recovery grant is one-time, cannot be reused, expires on monotonic TTL, and invalidates on cancel or backgrounding`() = runBlocking {
    seedRichUserDataAndPin(pin = "1111")
    val origHash = prefsStore.preferencesFlow.first().pinHash

    val clock = FakeSecurityClock(elapsedMs = 50_000L)
    val vm = MainViewModel(repo, clock)
    val collector = CoroutineScope(Dispatchers.Unconfined).launch { vm.uiState.collect {} }
    try {
      pumpMainAndWait { vm.uiState.value.isLoaded && vm.uiState.value.isPinLocked }

      // A. Expired grant cannot reset PIN
      vm.onLaunchingDeviceAuthRecovery()
      vm.onDeviceAuthRecoverySucceeded()
      pumpMainAndWait { vm.uiState.value.pinRecoveryGrantToken != null }
      val expiredToken = checkNotNull(vm.uiState.value.pinRecoveryGrantToken)

      clock.elapsedMs += MainViewModel.PIN_RECOVERY_GRANT_TTL_MS + 1_000L
      vm.completePinRecovery(newPin = "2222", grantToken = expiredToken)
      settleCoroutinesAndLooper()
      assertTrue(vm.uiState.value.isPinLocked)
      assertEquals(origHash, prefsStore.preferencesFlow.first().pinHash)
      assertNull(vm.uiState.value.pinRecoveryGrantToken)

      // B. Cancelled recovery invalidates grant
      vm.onLaunchingDeviceAuthRecovery()
      vm.onDeviceAuthRecoverySucceeded()
      pumpMainAndWait { vm.uiState.value.pinRecoveryGrantToken != null }
      val cancelledToken = checkNotNull(vm.uiState.value.pinRecoveryGrantToken)

      vm.cancelPinRecovery()
      settleCoroutinesAndLooper()
      assertNull(vm.uiState.value.pinRecoveryGrantToken)
      vm.completePinRecovery(newPin = "3333", grantToken = cancelledToken)
      settleCoroutinesAndLooper()
      assertTrue(vm.uiState.value.isPinLocked)
      assertEquals(origHash, prefsStore.preferencesFlow.first().pinHash)

      // C. Genuine backgrounding (ON_STOP) AFTER grant issuance invalidates grant
      vm.onLaunchingDeviceAuthRecovery()
      vm.onDeviceAuthRecoverySucceeded()
      pumpMainAndWait { vm.uiState.value.pinRecoveryGrantToken != null }
      val backgroundedToken = checkNotNull(vm.uiState.value.pinRecoveryGrantToken)

      vm.lockAppNow(fromLifecycleStop = true)
      settleCoroutinesAndLooper()
      assertNull(vm.uiState.value.pinRecoveryGrantToken)
      vm.completePinRecovery(newPin = "4444", grantToken = backgroundedToken)
      settleCoroutinesAndLooper()
      assertTrue(vm.uiState.value.isPinLocked)
      assertEquals(origHash, prefsStore.preferencesFlow.first().pinHash)

      // D. Normal setPin() remains strictly blocked while locked even when recovery grant is active
      vm.onLaunchingDeviceAuthRecovery()
      vm.onDeviceAuthRecoverySucceeded()
      pumpMainAndWait { vm.uiState.value.pinRecoveryGrantToken != null }
      val validToken = checkNotNull(vm.uiState.value.pinRecoveryGrantToken)

      vm.setPin("5555")
      settleCoroutinesAndLooper()
      assertTrue("Normal setPin() must stay blocked while locked", vm.uiState.value.isPinLocked)
      assertEquals(origHash, prefsStore.preferencesFlow.first().pinHash)

      // E. One-time grant succeeds once and CANNOT be reused
      vm.completePinRecovery(newPin = "6666", grantToken = validToken)
      pumpMainAndWait { !vm.uiState.value.isPinLocked }
      val newHash = prefsStore.preferencesFlow.first().pinHash
      assertTrue(PinSecurity.verifyPin("6666", newHash))

      vm.lockAppNow(fromLifecycleStop = false)
      pumpMainAndWait { vm.uiState.value.isPinLocked }
      vm.completePinRecovery(newPin = "7777", grantToken = validToken)
      settleCoroutinesAndLooper()
      assertTrue("Reused grant token must NOT unlock or overwrite PIN", vm.uiState.value.isPinLocked)
      assertEquals(newHash, prefsStore.preferencesFlow.first().pinHash)
    } finally {
      collector.cancel()
    }
  }

  @Test
  fun `recovery succeeds during active PIN lockout and clears lockout state`() = runBlocking {
    seedRichUserDataAndPin(pin = "1357")
    val clock = FakeSecurityClock(epochMs = 1_760_000_000_000L, elapsedMs = 20_000L)
    val vm = MainViewModel(repo, clock)
    val collector = CoroutineScope(Dispatchers.Unconfined).launch { vm.uiState.collect {} }
    try {
      pumpMainAndWait { vm.uiState.value.isLoaded && vm.uiState.value.isPinLocked }

      // Trigger 15-second lockout with 4 incorrect PIN attempts
      for (attempt in 1..4) {
        vm.unlockWithPin("000$attempt")
        pumpMainAndWait { prefsStore.preferencesFlow.first().pinFailedAttempts == attempt }
      }
      assertTrue(prefsStore.preferencesFlow.first().pinLockoutDurationMs >= 15_000L)
      pumpMainAndWait { vm.uiState.value.pinLockoutRemainingSeconds > 0 }
      assertTrue(vm.uiState.value.pinLockoutRemainingSeconds > 0)

      // Perform offline device-auth recovery while lockout is still active
      vm.onLaunchingDeviceAuthRecovery()
      vm.onDeviceAuthRecoverySucceeded()
      pumpMainAndWait { vm.uiState.value.pinRecoveryGrantToken != null }

      val token = checkNotNull(vm.uiState.value.pinRecoveryGrantToken)
      vm.completePinRecovery(newPin = "9753", grantToken = token)
      pumpMainAndWait { !vm.uiState.value.isPinLocked }

      // Lockout state is completely cleared in both DataStore and UI state
      val clearedPrefs = prefsStore.preferencesFlow.first()
      assertEquals(0, clearedPrefs.pinFailedAttempts)
      assertEquals(0L, clearedPrefs.pinLockoutDurationMs)
      assertEquals(0L, clearedPrefs.pinLockoutUntilEpochMs)
      assertEquals(0L, clearedPrefs.pinLockoutSetEpochMs)
      assertEquals(0, vm.uiState.value.pinLockoutRemainingSeconds)
      assertNull(vm.uiState.value.pinError)
      assertTrue(PinSecurity.verifyPin("9753", clearedPrefs.pinHash))

      // Re-locking allows immediate unlock with new PIN without waiting out old cooldown
      vm.lockAppNow(fromLifecycleStop = false)
      pumpMainAndWait { vm.uiState.value.isPinLocked }
      vm.unlockWithPin("9753")
      pumpMainAndWait { !vm.uiState.value.isPinLocked }
    } finally {
      collector.cancel()
    }
  }

  @Test
  fun `device auth policy selects compatible authenticators across API 24, 27, 28, 29, 30, and 36`() {
    // API 30 & 36: Strong biometrics + device credential
    for (api in listOf(30, 36)) {
      val plan = DeviceAuthPolicy.resolvePlan(
        sdkInt = api,
        capabilities = DeviceAuthCapabilities(
          isDeviceSecure = true,
          canAuthStrongBiometric = BiometricManager.BIOMETRIC_SUCCESS,
          canAuthWeakBiometric = BiometricManager.BIOMETRIC_SUCCESS,
          canAuthStrongOrDeviceCredential = BiometricManager.BIOMETRIC_SUCCESS,
          canAuthWeakOrDeviceCredential = BiometricManager.BIOMETRIC_SUCCESS,
          canAuthDeviceCredentialOnly = BiometricManager.BIOMETRIC_SUCCESS
        )
      )
      assertEquals(
        DeviceAuthPlan.UseBiometricPrompt(
          allowedAuthenticators = BIOMETRIC_STRONG or DEVICE_CREDENTIAL,
          supportsBiometric = true,
          supportsDeviceCredential = true
        ),
        plan
      )

      // Weak-only biometrics (e.g. Class 2 face unlock) + screen lock -> BIOMETRIC_WEAK | DEVICE_CREDENTIAL
      val weakOnlyPlan = DeviceAuthPolicy.resolvePlan(
        sdkInt = api,
        capabilities = DeviceAuthCapabilities(
          isDeviceSecure = true,
          canAuthStrongBiometric = BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED,
          canAuthWeakBiometric = BiometricManager.BIOMETRIC_SUCCESS,
          canAuthStrongOrDeviceCredential = BiometricManager.BIOMETRIC_SUCCESS,
          canAuthWeakOrDeviceCredential = BiometricManager.BIOMETRIC_SUCCESS,
          canAuthDeviceCredentialOnly = BiometricManager.BIOMETRIC_SUCCESS
        )
      )
      assertEquals(
        DeviceAuthPlan.UseBiometricPrompt(
          allowedAuthenticators = BIOMETRIC_WEAK or DEVICE_CREDENTIAL,
          supportsBiometric = true,
          supportsDeviceCredential = true
        ),
        weakOnlyPlan
      )

      // No biometric hardware / no enrolled biometrics, secure screen lock present -> DEVICE_CREDENTIAL
      val credentialOnlyPlan = DeviceAuthPolicy.resolvePlan(
        sdkInt = api,
        capabilities = DeviceAuthCapabilities(
          isDeviceSecure = true,
          canAuthStrongBiometric = BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE,
          canAuthWeakBiometric = BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE,
          canAuthStrongOrDeviceCredential = BiometricManager.BIOMETRIC_SUCCESS,
          canAuthWeakOrDeviceCredential = BiometricManager.BIOMETRIC_SUCCESS,
          canAuthDeviceCredentialOnly = BiometricManager.BIOMETRIC_SUCCESS
        )
      )
      assertEquals(
        DeviceAuthPlan.UseBiometricPrompt(
          allowedAuthenticators = DEVICE_CREDENTIAL,
          supportsBiometric = false,
          supportsDeviceCredential = true
        ),
        credentialOnlyPlan
      )

      // No secure screen lock -> Unavailable
      val unsecuredPlan = DeviceAuthPolicy.resolvePlan(
        sdkInt = api,
        capabilities = DeviceAuthCapabilities(isDeviceSecure = false)
      )
      assertEquals(
        DeviceAuthPlan.Unavailable(DeviceAuthUnavailableReason.NO_SECURE_SCREEN_LOCK),
        unsecuredPlan
      )
    }

    // API 24, 27, 28, 29: NEVER uses BIOMETRIC_STRONG | DEVICE_CREDENTIAL or standalone DEVICE_CREDENTIAL
    for (api in listOf(24, 27, 28, 29)) {
      val enrolledBiometricPlan = DeviceAuthPolicy.resolvePlan(
        sdkInt = api,
        capabilities = DeviceAuthCapabilities(
          isDeviceSecure = true,
          canAuthStrongBiometric = BiometricManager.BIOMETRIC_SUCCESS,
          canAuthWeakBiometric = BiometricManager.BIOMETRIC_SUCCESS,
          canAuthStrongOrDeviceCredential = BiometricManager.BIOMETRIC_ERROR_UNSUPPORTED,
          canAuthWeakOrDeviceCredential = BiometricManager.BIOMETRIC_SUCCESS,
          canAuthDeviceCredentialOnly = BiometricManager.BIOMETRIC_ERROR_UNSUPPORTED
        )
      )
      assertEquals(
        DeviceAuthPlan.UseBiometricPrompt(
          allowedAuthenticators = BIOMETRIC_WEAK or DEVICE_CREDENTIAL,
          supportsBiometric = true,
          supportsDeviceCredential = true
        ),
        enrolledBiometricPlan
      )
      val promptPlan = enrolledBiometricPlan as DeviceAuthPlan.UseBiometricPrompt
      assertNotEquals(
        "API $api must NEVER pass BIOMETRIC_STRONG | DEVICE_CREDENTIAL",
        BIOMETRIC_STRONG or DEVICE_CREDENTIAL,
        promptPlan.allowedAuthenticators
      )
      assertNotEquals(
        "API $api must NEVER pass standalone DEVICE_CREDENTIAL to BiometricPrompt",
        DEVICE_CREDENTIAL,
        promptPlan.allowedAuthenticators
      )

      // No biometric hardware or no enrolled biometrics on API 24-29 with secure screen lock -> Keyguard Intent
      val noHardwarePlan = DeviceAuthPolicy.resolvePlan(
        sdkInt = api,
        capabilities = DeviceAuthCapabilities(
          isDeviceSecure = true,
          canAuthStrongBiometric = BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE,
          canAuthWeakBiometric = BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE,
          canAuthWeakOrDeviceCredential = BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE
        )
      )
      assertEquals(DeviceAuthPlan.UseConfirmDeviceCredentialIntent, noHardwarePlan)

      val noEnrolledPlan = DeviceAuthPolicy.resolvePlan(
        sdkInt = api,
        capabilities = DeviceAuthCapabilities(
          isDeviceSecure = true,
          canAuthStrongBiometric = BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED,
          canAuthWeakBiometric = BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED,
          canAuthWeakOrDeviceCredential = BiometricManager.BIOMETRIC_SUCCESS
        )
      )
      assertEquals(DeviceAuthPlan.UseConfirmDeviceCredentialIntent, noEnrolledPlan)

      // No secure screen lock -> Unavailable
      val unsecuredPlan = DeviceAuthPolicy.resolvePlan(
        sdkInt = api,
        capabilities = DeviceAuthCapabilities(isDeviceSecure = false)
      )
      assertEquals(
        DeviceAuthPlan.Unavailable(DeviceAuthUnavailableReason.NO_SECURE_SCREEN_LOCK),
        unsecuredPlan
      )
    }

    // Verify Robolectric KeyguardManager integration reports Unavailable when device is unsecured
    val km = context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
    shadowOf(km).setIsDeviceSecure(false)
    assertEquals(
      DeviceAuthPlan.Unavailable(DeviceAuthUnavailableReason.NO_SECURE_SCREEN_LOCK),
      DeviceAuthRecoveryHelper.inspectAvailability(context)
    )
    assertNull(DeviceAuthRecoveryHelper.createConfirmDeviceCredentialIntent(context))
  }

  private suspend fun settleCoroutinesAndLooper() {
    repeat(6) {
      shadowOf(Looper.getMainLooper()).idle()
      kotlinx.coroutines.delay(35L)
      shadowOf(Looper.getMainLooper()).idle()
    }
  }

  private suspend fun pumpMainAndWait(
    timeoutMs: Long = 8_000L,
    predicate: suspend () -> Boolean
  ) {
    val start = System.currentTimeMillis()
    while (System.currentTimeMillis() - start < timeoutMs) {
      shadowOf(Looper.getMainLooper()).idle()
      if (predicate()) return
      kotlinx.coroutines.delay(25L)
    }
    shadowOf(Looper.getMainLooper()).idle()
    assertTrue("Timed out waiting for async condition after ${timeoutMs}ms", predicate())
  }
}
