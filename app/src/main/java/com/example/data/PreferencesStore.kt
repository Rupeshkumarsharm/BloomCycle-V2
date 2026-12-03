package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.util.PinSecurity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.dataStore by preferencesDataStore(name = "bloomcycle_prefs")

data class AppPreferences(
  val onboardingCompleted: Boolean = false,
  val showFertileWindow: Boolean = true,
  val pinEnabled: Boolean = false,
  val pinHash: String = "",
  val pinSalt: String = "",
  val pinFailedAttempts: Int = 0,
  val pinLockoutUntilEpochMs: Long = 0L,
  val pinLockoutSetEpochMs: Long = 0L,
  val pinLockoutDurationMs: Long = 0L,
  val darkThemePreference: String = "SYSTEM", // SYSTEM, LIGHT, DARK
  // Privacy & App Preferences (Screen 14)
  val hideSensitiveInfo: Boolean = false,
  val languageLabel: String = "English",
  val unitSystem: String = "Metric", // Metric or Imperial
  // Extended Local Profile Metadata (Screen 15 — zero Room schema changes)
  val heightCm: Int? = null,
  val weightKg: Int? = null,
  val bodyFatEstimate: String = "",
  val bloodGroup: String = "",
  val lifestyle: String = "",
  val healthGoal: String = "Stay Regular & Healthy",
  val profileAvatarPath: String = "",
  val profileAvatarUri: String = "",
  // Local Reminders & Notification Settings (Screen 16)
  val masterNotificationsEnabled: Boolean = false,
  val periodReminderEnabled: Boolean = true,
  val periodReminderTiming: String = "2 days before",
  val ovulationReminderEnabled: Boolean = true,
  val ovulationReminderTiming: String = "On the day",
  val fertileWindowReminderEnabled: Boolean = false,
  val fertileWindowReminderTiming: String = "1 day before",
  val cycleEndReminderEnabled: Boolean = false,
  val cycleEndReminderTiming: String = "On the day",
  val dailyLogReminderEnabled: Boolean = true,
  val dailyLogReminderTime: String = "8:00 PM",
  val medicationReminderEnabled: Boolean = false,
  val medicationReminderNote: String = "",
  val medicationReminderTime: String = "9:00 AM",
  val hydrationReminderEnabled: Boolean = false,
  val hydrationReminderInterval: String = "Every 3 hours",
  val selfCareReminderEnabled: Boolean = false,
  val selfCareReminderFrequency: String = "Daily",
  val notificationSound: String = "BloomCycle Chime",
  val notificationVibration: Boolean = true,
  val showNotificationsOnLockScreen: Boolean = true,
  val hideSensitiveNotificationContent: Boolean = false
)

class PreferencesStore(private val context: Context) {
  private object Keys {
    val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    val SHOW_FERTILE_WINDOW = booleanPreferencesKey("show_fertile_window")
    val PIN_ENABLED = booleanPreferencesKey("pin_enabled")
    val PIN_HASH = stringPreferencesKey("pin_hash")
    val PIN_SALT = stringPreferencesKey("pin_salt")
    val PIN_FAILED_ATTEMPTS = intPreferencesKey("pin_failed_attempts")
    val PIN_LOCKOUT_UNTIL_EPOCH_MS = longPreferencesKey("pin_lockout_until_epoch_ms")
    val PIN_LOCKOUT_SET_EPOCH_MS = longPreferencesKey("pin_lockout_set_epoch_ms")
    val PIN_LOCKOUT_DURATION_MS = longPreferencesKey("pin_lockout_duration_ms")
    val DARK_THEME_PREF = stringPreferencesKey("dark_theme_pref")

    val HIDE_SENSITIVE_INFO = booleanPreferencesKey("hide_sensitive_info")
    val LANGUAGE_LABEL = stringPreferencesKey("language_label")
    val UNIT_SYSTEM = stringPreferencesKey("unit_system")

    val HEIGHT_CM = intPreferencesKey("profile_height_cm")
    val WEIGHT_KG = intPreferencesKey("profile_weight_kg")
    val BODY_FAT_ESTIMATE = stringPreferencesKey("profile_body_fat_estimate")
    val BLOOD_GROUP = stringPreferencesKey("profile_blood_group")
    val LIFESTYLE = stringPreferencesKey("profile_lifestyle")
    val HEALTH_GOAL = stringPreferencesKey("profile_health_goal")
    val PROFILE_AVATAR_PATH = stringPreferencesKey("profile_avatar_path")
    val PROFILE_AVATAR_URI = stringPreferencesKey("profile_avatar_uri")

    val MASTER_NOTIFICATIONS_ENABLED = booleanPreferencesKey("rem_master_enabled")
    val PERIOD_REMINDER_ENABLED = booleanPreferencesKey("rem_period_enabled")
    val PERIOD_REMINDER_TIMING = stringPreferencesKey("rem_period_timing")
    val OVULATION_REMINDER_ENABLED = booleanPreferencesKey("rem_ovulation_enabled")
    val OVULATION_REMINDER_TIMING = stringPreferencesKey("rem_ovulation_timing")
    val FERTILE_WINDOW_REMINDER_ENABLED = booleanPreferencesKey("rem_fertile_enabled")
    val FERTILE_WINDOW_REMINDER_TIMING = stringPreferencesKey("rem_fertile_timing")
    val CYCLE_END_REMINDER_ENABLED = booleanPreferencesKey("rem_cycle_end_enabled")
    val CYCLE_END_REMINDER_TIMING = stringPreferencesKey("rem_cycle_end_timing")
    val DAILY_LOG_REMINDER_ENABLED = booleanPreferencesKey("rem_daily_log_enabled")
    val DAILY_LOG_REMINDER_TIME = stringPreferencesKey("rem_daily_log_time")
    val MEDICATION_REMINDER_ENABLED = booleanPreferencesKey("rem_medication_enabled")
    val MEDICATION_REMINDER_NOTE = stringPreferencesKey("rem_medication_note")
    val MEDICATION_REMINDER_TIME = stringPreferencesKey("rem_medication_time")
    val HYDRATION_REMINDER_ENABLED = booleanPreferencesKey("rem_hydration_enabled")
    val HYDRATION_REMINDER_INTERVAL = stringPreferencesKey("rem_hydration_interval")
    val SELF_CARE_REMINDER_ENABLED = booleanPreferencesKey("rem_self_care_enabled")
    val SELF_CARE_REMINDER_FREQUENCY = stringPreferencesKey("rem_self_care_frequency")
    val NOTIFICATION_SOUND = stringPreferencesKey("rem_notification_sound")
    val NOTIFICATION_VIBRATION = booleanPreferencesKey("rem_notification_vibration")
    val SHOW_ON_LOCK_SCREEN = booleanPreferencesKey("rem_show_on_lock_screen")
    val HIDE_SENSITIVE_NOTIFICATION_CONTENT = booleanPreferencesKey("rem_hide_sensitive_content")
  }

  val preferencesFlow: Flow<AppPreferences> = context.dataStore.data.map { prefs ->
    AppPreferences(
      onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
      showFertileWindow = prefs[Keys.SHOW_FERTILE_WINDOW] ?: true,
      pinEnabled = prefs[Keys.PIN_ENABLED] ?: false,
      pinHash = prefs[Keys.PIN_HASH] ?: "",
      pinSalt = prefs[Keys.PIN_SALT] ?: "",
      pinFailedAttempts = (prefs[Keys.PIN_FAILED_ATTEMPTS] ?: 0).coerceAtLeast(0),
      pinLockoutUntilEpochMs = (prefs[Keys.PIN_LOCKOUT_UNTIL_EPOCH_MS] ?: 0L).coerceAtLeast(0L),
      pinLockoutSetEpochMs = (prefs[Keys.PIN_LOCKOUT_SET_EPOCH_MS] ?: 0L).coerceAtLeast(0L),
      pinLockoutDurationMs = (prefs[Keys.PIN_LOCKOUT_DURATION_MS] ?: 0L).coerceAtLeast(0L),
      darkThemePreference = prefs[Keys.DARK_THEME_PREF] ?: "SYSTEM",
      hideSensitiveInfo = prefs[Keys.HIDE_SENSITIVE_INFO] ?: false,
      languageLabel = prefs[Keys.LANGUAGE_LABEL] ?: "English",
      unitSystem = prefs[Keys.UNIT_SYSTEM] ?: "Metric",
      heightCm = prefs[Keys.HEIGHT_CM]?.takeIf { it in 80..250 },
      weightKg = prefs[Keys.WEIGHT_KG]?.takeIf { it in 25..250 },
      bodyFatEstimate = prefs[Keys.BODY_FAT_ESTIMATE] ?: "",
      bloodGroup = prefs[Keys.BLOOD_GROUP] ?: "",
      lifestyle = prefs[Keys.LIFESTYLE] ?: "",
      healthGoal = prefs[Keys.HEALTH_GOAL] ?: "Stay Regular & Healthy",
      profileAvatarPath = prefs[Keys.PROFILE_AVATAR_PATH] ?: "",
      profileAvatarUri = prefs[Keys.PROFILE_AVATAR_URI] ?: "",
      masterNotificationsEnabled = prefs[Keys.MASTER_NOTIFICATIONS_ENABLED] ?: false,
      periodReminderEnabled = prefs[Keys.PERIOD_REMINDER_ENABLED] ?: true,
      periodReminderTiming = prefs[Keys.PERIOD_REMINDER_TIMING] ?: "2 days before",
      ovulationReminderEnabled = prefs[Keys.OVULATION_REMINDER_ENABLED] ?: true,
      ovulationReminderTiming = prefs[Keys.OVULATION_REMINDER_TIMING] ?: "On the day",
      fertileWindowReminderEnabled = prefs[Keys.FERTILE_WINDOW_REMINDER_ENABLED] ?: false,
      fertileWindowReminderTiming = prefs[Keys.FERTILE_WINDOW_REMINDER_TIMING] ?: "1 day before",
      cycleEndReminderEnabled = prefs[Keys.CYCLE_END_REMINDER_ENABLED] ?: false,
      cycleEndReminderTiming = prefs[Keys.CYCLE_END_REMINDER_TIMING] ?: "On the day",
      dailyLogReminderEnabled = prefs[Keys.DAILY_LOG_REMINDER_ENABLED] ?: true,
      dailyLogReminderTime = prefs[Keys.DAILY_LOG_REMINDER_TIME] ?: "8:00 PM",
      medicationReminderEnabled = prefs[Keys.MEDICATION_REMINDER_ENABLED] ?: false,
      medicationReminderNote = prefs[Keys.MEDICATION_REMINDER_NOTE] ?: "",
      medicationReminderTime = prefs[Keys.MEDICATION_REMINDER_TIME] ?: "9:00 AM",
      hydrationReminderEnabled = prefs[Keys.HYDRATION_REMINDER_ENABLED] ?: false,
      hydrationReminderInterval = prefs[Keys.HYDRATION_REMINDER_INTERVAL] ?: "Every 3 hours",
      selfCareReminderEnabled = prefs[Keys.SELF_CARE_REMINDER_ENABLED] ?: false,
      selfCareReminderFrequency = prefs[Keys.SELF_CARE_REMINDER_FREQUENCY] ?: "Daily",
      notificationSound = prefs[Keys.NOTIFICATION_SOUND] ?: "BloomCycle Chime",
      notificationVibration = prefs[Keys.NOTIFICATION_VIBRATION] ?: true,
      showNotificationsOnLockScreen = prefs[Keys.SHOW_ON_LOCK_SCREEN] ?: true,
      hideSensitiveNotificationContent = prefs[Keys.HIDE_SENSITIVE_NOTIFICATION_CONTENT] ?: false
    )
  }

  suspend fun setOnboardingCompleted(completed: Boolean) {
    context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
  }

  suspend fun setOnboardingCompletedWithOptionalPin(optionalPin: String?) {
    val encodedHash = if (!optionalPin.isNullOrBlank()) {
      withContext(Dispatchers.Default) { PinSecurity.hashPin(optionalPin) }
    } else null

    context.dataStore.edit { prefs ->
      if (encodedHash != null) {
        prefs[Keys.PIN_ENABLED] = true
        prefs[Keys.PIN_SALT] = ""
        prefs[Keys.PIN_HASH] = encodedHash
        prefs[Keys.PIN_FAILED_ATTEMPTS] = 0
        prefs[Keys.PIN_LOCKOUT_UNTIL_EPOCH_MS] = 0L
        prefs[Keys.PIN_LOCKOUT_SET_EPOCH_MS] = 0L
        prefs[Keys.PIN_LOCKOUT_DURATION_MS] = 0L
      }
      prefs[Keys.ONBOARDING_COMPLETED] = true
    }
  }

  suspend fun setShowFertileWindow(show: Boolean) {
    context.dataStore.edit { it[Keys.SHOW_FERTILE_WINDOW] = show }
  }

  suspend fun setDarkThemePreference(mode: String) {
    context.dataStore.edit { it[Keys.DARK_THEME_PREF] = mode }
  }

  suspend fun setHideSensitiveInfo(hide: Boolean) {
    context.dataStore.edit { it[Keys.HIDE_SENSITIVE_INFO] = hide }
  }

  suspend fun setLanguageLabel(language: String) {
    context.dataStore.edit { it[Keys.LANGUAGE_LABEL] = language }
  }

  suspend fun setUnitSystem(unitSystem: String) {
    context.dataStore.edit { it[Keys.UNIT_SYSTEM] = unitSystem }
  }

  suspend fun updateExtendedProfile(
    heightCm: Int? = null,
    clearHeight: Boolean = false,
    weightKg: Int? = null,
    clearWeight: Boolean = false,
    bodyFatEstimate: String? = null,
    bloodGroup: String? = null,
    lifestyle: String? = null,
    healthGoal: String? = null
  ) {
    context.dataStore.edit { prefs ->
      if (clearHeight) prefs.remove(Keys.HEIGHT_CM) else if (heightCm != null) prefs[Keys.HEIGHT_CM] = heightCm
      if (clearWeight) prefs.remove(Keys.WEIGHT_KG) else if (weightKg != null) prefs[Keys.WEIGHT_KG] = weightKg
      if (bodyFatEstimate != null) prefs[Keys.BODY_FAT_ESTIMATE] = bodyFatEstimate.trim()
      if (bloodGroup != null) prefs[Keys.BLOOD_GROUP] = bloodGroup.trim()
      if (lifestyle != null) prefs[Keys.LIFESTYLE] = lifestyle.trim()
      if (healthGoal != null) prefs[Keys.HEALTH_GOAL] = healthGoal.trim()
    }
  }

  suspend fun setProfileAvatar(localPath: String, persistedUri: String) {
    context.dataStore.edit { prefs ->
      prefs[Keys.PROFILE_AVATAR_PATH] = localPath
      prefs[Keys.PROFILE_AVATAR_URI] = persistedUri
    }
  }

  suspend fun updateReminderPreferences(transform: (AppPreferences) -> AppPreferences) {
    context.dataStore.edit { prefs ->
      val current = AppPreferences(
        masterNotificationsEnabled = prefs[Keys.MASTER_NOTIFICATIONS_ENABLED] ?: false,
        periodReminderEnabled = prefs[Keys.PERIOD_REMINDER_ENABLED] ?: true,
        periodReminderTiming = prefs[Keys.PERIOD_REMINDER_TIMING] ?: "2 days before",
        ovulationReminderEnabled = prefs[Keys.OVULATION_REMINDER_ENABLED] ?: true,
        ovulationReminderTiming = prefs[Keys.OVULATION_REMINDER_TIMING] ?: "On the day",
        fertileWindowReminderEnabled = prefs[Keys.FERTILE_WINDOW_REMINDER_ENABLED] ?: false,
        fertileWindowReminderTiming = prefs[Keys.FERTILE_WINDOW_REMINDER_TIMING] ?: "1 day before",
        cycleEndReminderEnabled = prefs[Keys.CYCLE_END_REMINDER_ENABLED] ?: false,
        cycleEndReminderTiming = prefs[Keys.CYCLE_END_REMINDER_TIMING] ?: "On the day",
        dailyLogReminderEnabled = prefs[Keys.DAILY_LOG_REMINDER_ENABLED] ?: true,
        dailyLogReminderTime = prefs[Keys.DAILY_LOG_REMINDER_TIME] ?: "8:00 PM",
        medicationReminderEnabled = prefs[Keys.MEDICATION_REMINDER_ENABLED] ?: false,
        medicationReminderNote = prefs[Keys.MEDICATION_REMINDER_NOTE] ?: "",
        medicationReminderTime = prefs[Keys.MEDICATION_REMINDER_TIME] ?: "9:00 AM",
        hydrationReminderEnabled = prefs[Keys.HYDRATION_REMINDER_ENABLED] ?: false,
        hydrationReminderInterval = prefs[Keys.HYDRATION_REMINDER_INTERVAL] ?: "Every 3 hours",
        selfCareReminderEnabled = prefs[Keys.SELF_CARE_REMINDER_ENABLED] ?: false,
        selfCareReminderFrequency = prefs[Keys.SELF_CARE_REMINDER_FREQUENCY] ?: "Daily",
        notificationSound = prefs[Keys.NOTIFICATION_SOUND] ?: "BloomCycle Chime",
        notificationVibration = prefs[Keys.NOTIFICATION_VIBRATION] ?: true,
        showNotificationsOnLockScreen = prefs[Keys.SHOW_ON_LOCK_SCREEN] ?: true,
        hideSensitiveNotificationContent = prefs[Keys.HIDE_SENSITIVE_NOTIFICATION_CONTENT] ?: false
      )
      val updated = transform(current)
      prefs[Keys.MASTER_NOTIFICATIONS_ENABLED] = updated.masterNotificationsEnabled
      prefs[Keys.PERIOD_REMINDER_ENABLED] = updated.periodReminderEnabled
      prefs[Keys.PERIOD_REMINDER_TIMING] = updated.periodReminderTiming
      prefs[Keys.OVULATION_REMINDER_ENABLED] = updated.ovulationReminderEnabled
      prefs[Keys.OVULATION_REMINDER_TIMING] = updated.ovulationReminderTiming
      prefs[Keys.FERTILE_WINDOW_REMINDER_ENABLED] = updated.fertileWindowReminderEnabled
      prefs[Keys.FERTILE_WINDOW_REMINDER_TIMING] = updated.fertileWindowReminderTiming
      prefs[Keys.CYCLE_END_REMINDER_ENABLED] = updated.cycleEndReminderEnabled
      prefs[Keys.CYCLE_END_REMINDER_TIMING] = updated.cycleEndReminderTiming
      prefs[Keys.DAILY_LOG_REMINDER_ENABLED] = updated.dailyLogReminderEnabled
      prefs[Keys.DAILY_LOG_REMINDER_TIME] = updated.dailyLogReminderTime
      prefs[Keys.MEDICATION_REMINDER_ENABLED] = updated.medicationReminderEnabled
      prefs[Keys.MEDICATION_REMINDER_NOTE] = updated.medicationReminderNote
      prefs[Keys.MEDICATION_REMINDER_TIME] = updated.medicationReminderTime
      prefs[Keys.HYDRATION_REMINDER_ENABLED] = updated.hydrationReminderEnabled
      prefs[Keys.HYDRATION_REMINDER_INTERVAL] = updated.hydrationReminderInterval
      prefs[Keys.SELF_CARE_REMINDER_ENABLED] = updated.selfCareReminderEnabled
      prefs[Keys.SELF_CARE_REMINDER_FREQUENCY] = updated.selfCareReminderFrequency
      prefs[Keys.NOTIFICATION_SOUND] = updated.notificationSound
      prefs[Keys.NOTIFICATION_VIBRATION] = updated.notificationVibration
      prefs[Keys.SHOW_ON_LOCK_SCREEN] = updated.showNotificationsOnLockScreen
      prefs[Keys.HIDE_SENSITIVE_NOTIFICATION_CONTENT] = updated.hideSensitiveNotificationContent
    }
  }

  suspend fun setPin(pin: String) {
    val encodedHash = withContext(Dispatchers.Default) { PinSecurity.hashPin(pin) }
    context.dataStore.edit { prefs ->
      prefs[Keys.PIN_ENABLED] = true
      prefs[Keys.PIN_SALT] = ""
      prefs[Keys.PIN_HASH] = encodedHash
      prefs[Keys.PIN_FAILED_ATTEMPTS] = 0
      prefs[Keys.PIN_LOCKOUT_UNTIL_EPOCH_MS] = 0L
      prefs[Keys.PIN_LOCKOUT_SET_EPOCH_MS] = 0L
      prefs[Keys.PIN_LOCKOUT_DURATION_MS] = 0L
    }
  }

  /**
   * Dedicated offline recovery PIN reset. Modifies ONLY PIN-related DataStore keys,
   * preserving onboarding state, user settings, and all Room database records intact.
   */
  suspend fun resetPinAfterRecovery(newPin: String) {
    require(PinSecurity.isValidPinFormat(newPin)) { "Invalid 4-digit PIN format." }
    val encodedHash = withContext(Dispatchers.Default) { PinSecurity.hashPin(newPin) }
    context.dataStore.edit { prefs ->
      prefs[Keys.PIN_ENABLED] = true
      prefs[Keys.PIN_SALT] = ""
      prefs[Keys.PIN_HASH] = encodedHash
      prefs[Keys.PIN_FAILED_ATTEMPTS] = 0
      prefs[Keys.PIN_LOCKOUT_UNTIL_EPOCH_MS] = 0L
      prefs[Keys.PIN_LOCKOUT_SET_EPOCH_MS] = 0L
      prefs[Keys.PIN_LOCKOUT_DURATION_MS] = 0L
    }
  }

  suspend fun upgradeLegacyPinHashAndClearFailures(newV2Hash: String) {
    context.dataStore.edit { prefs ->
      if (prefs[Keys.PIN_ENABLED] == true) {
        prefs[Keys.PIN_HASH] = newV2Hash
        prefs[Keys.PIN_SALT] = ""
      }
      prefs[Keys.PIN_FAILED_ATTEMPTS] = 0
      prefs[Keys.PIN_LOCKOUT_UNTIL_EPOCH_MS] = 0L
      prefs[Keys.PIN_LOCKOUT_SET_EPOCH_MS] = 0L
      prefs[Keys.PIN_LOCKOUT_DURATION_MS] = 0L
    }
  }

  suspend fun recordFailedPinAttempt(
    failedAttempts: Int,
    lockoutUntilEpochMs: Long,
    lockoutSetEpochMs: Long,
    lockoutDurationMs: Long
  ) {
    context.dataStore.edit { prefs ->
      prefs[Keys.PIN_FAILED_ATTEMPTS] = failedAttempts.coerceAtLeast(0)
      prefs[Keys.PIN_LOCKOUT_UNTIL_EPOCH_MS] = lockoutUntilEpochMs.coerceAtLeast(0L)
      prefs[Keys.PIN_LOCKOUT_SET_EPOCH_MS] = lockoutSetEpochMs.coerceAtLeast(0L)
      prefs[Keys.PIN_LOCKOUT_DURATION_MS] = lockoutDurationMs.coerceAtLeast(0L)
    }
  }

  suspend fun clearPinFailureState() {
    context.dataStore.edit { prefs ->
      prefs[Keys.PIN_FAILED_ATTEMPTS] = 0
      prefs[Keys.PIN_LOCKOUT_UNTIL_EPOCH_MS] = 0L
      prefs[Keys.PIN_LOCKOUT_SET_EPOCH_MS] = 0L
      prefs[Keys.PIN_LOCKOUT_DURATION_MS] = 0L
    }
  }

  suspend fun disablePin() {
    context.dataStore.edit { prefs ->
      prefs[Keys.PIN_ENABLED] = false
      prefs[Keys.PIN_SALT] = ""
      prefs[Keys.PIN_HASH] = ""
      prefs[Keys.PIN_FAILED_ATTEMPTS] = 0
      prefs[Keys.PIN_LOCKOUT_UNTIL_EPOCH_MS] = 0L
      prefs[Keys.PIN_LOCKOUT_SET_EPOCH_MS] = 0L
      prefs[Keys.PIN_LOCKOUT_DURATION_MS] = 0L
    }
  }

  suspend fun clearAllPreferences() {
    context.dataStore.edit { it.clear() }
  }

  internal suspend fun storeRawPinStateForTest(
    enabled: Boolean,
    hash: String,
    salt: String = "",
    onboardingCompleted: Boolean = true
  ) {
    context.dataStore.edit { prefs ->
      prefs[Keys.ONBOARDING_COMPLETED] = onboardingCompleted
      prefs[Keys.PIN_ENABLED] = enabled
      prefs[Keys.PIN_HASH] = hash
      prefs[Keys.PIN_SALT] = salt
      prefs[Keys.PIN_FAILED_ATTEMPTS] = 0
      prefs[Keys.PIN_LOCKOUT_UNTIL_EPOCH_MS] = 0L
      prefs[Keys.PIN_LOCKOUT_SET_EPOCH_MS] = 0L
      prefs[Keys.PIN_LOCKOUT_DURATION_MS] = 0L
    }
  }
}
