package com.example

import android.app.AlarmManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppPreferences
import com.example.domain.model.CyclePhase
import com.example.domain.model.CyclePrediction
import com.example.notifications.BloomReminderRescheduleReceiver
import com.example.notifications.BloomReminderScheduler
import com.example.notifications.BloomReminderType
import com.example.notifications.ReminderTriggerCalculator
import com.example.ui.components.DiscreetCopy
import com.example.ui.viewmodel.BloomUiState
import com.example.util.CycleDate
import com.example.util.ProfileAvatarStorage
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class RemindersAndPrivacyFeatureTest {

  private lateinit var context: Context

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    BloomReminderScheduler.cancelAll(context)
    ProfileAvatarStorage.clearSavedAvatar(context)
  }

  private fun samplePrediction(): CyclePrediction = CyclePrediction(
    nextPeriodStart = CycleDate(2026, 11, 6),
    nextPeriodWindowStart = CycleDate(2026, 11, 5),
    nextPeriodWindowEnd = CycleDate(2026, 11, 7),
    estimatedPeriodEnd = CycleDate(2026, 11, 10),
    estimatedOvulationDay = CycleDate(2026, 10, 23),
    fertileWindowStart = CycleDate(2026, 10, 18),
    fertileWindowEnd = CycleDate(2026, 10, 24),
    confidenceNote = "High confidence (based on 5 cycles)",
    daysUntilNextPeriod = 22,
    estimatedCycleLength = 28
  )

  @Test
  fun `reminder trigger calculator computes accurate future trigger times and respects timezone`() {
    val utc = TimeZone.getTimeZone("UTC")
    val ist = TimeZone.getTimeZone("Asia/Kolkata")
    val nowCal = Calendar.getInstance(utc).apply {
      clear()
      set(2026, Calendar.OCTOBER, 15, 10, 0, 0)
    }
    val nowMs = nowCal.timeInMillis
    val pred = samplePrediction()

    val prefs = AppPreferences(
      masterNotificationsEnabled = true,
      periodReminderEnabled = true,
      periodReminderTiming = "2 days before",
      ovulationReminderEnabled = true,
      ovulationReminderTiming = "On the day",
      fertileWindowReminderEnabled = true,
      fertileWindowReminderTiming = "1 day before",
      cycleEndReminderEnabled = true,
      cycleEndReminderTiming = "On the day",
      dailyLogReminderEnabled = true,
      dailyLogReminderTime = "8:00 PM",
      medicationReminderEnabled = true,
      medicationReminderTime = "9:00 AM",
      hydrationReminderEnabled = true,
      hydrationReminderInterval = "Every 2 hours",
      selfCareReminderEnabled = true,
      selfCareReminderFrequency = "Weekly"
    )

    // Period: Nov 6 minus 2 days = Nov 4 at 09:00
    val periodTriggerUtc = ReminderTriggerCalculator.computeNextTriggerMillis(
      BloomReminderType.PERIOD, prefs, pred, nowMs, utc
    )
    assertNotNull(periodTriggerUtc)
    val periodCal = Calendar.getInstance(utc).apply { timeInMillis = periodTriggerUtc!! }
    assertEquals(2026, periodCal.get(Calendar.YEAR))
    assertEquals(Calendar.NOVEMBER, periodCal.get(Calendar.MONTH))
    assertEquals(4, periodCal.get(Calendar.DAY_OF_MONTH))
    assertEquals(9, periodCal.get(Calendar.HOUR_OF_DAY))

    // Timezone shift moves epoch trigger accordingly (IST is UTC+5:30, so 09:00 IST is 5.5h earlier)
    val periodTriggerIst = ReminderTriggerCalculator.computeNextTriggerMillis(
      BloomReminderType.PERIOD, prefs, pred, nowMs, ist
    )
    assertNotNull(periodTriggerIst)
    assertEquals(5 * 3_600_000L + 30 * 60_000L, periodTriggerUtc!! - periodTriggerIst!!)

    // Daily log 8:00 PM same day (since now is 10:00 AM UTC)
    val dailyTrigger = ReminderTriggerCalculator.computeNextTriggerMillis(
      BloomReminderType.DAILY_LOG, prefs, pred, nowMs, utc
    )
    assertNotNull(dailyTrigger)
    val dailyCal = Calendar.getInstance(utc).apply { timeInMillis = dailyTrigger!! }
    assertEquals(15, dailyCal.get(Calendar.DAY_OF_MONTH))
    assertEquals(20, dailyCal.get(Calendar.HOUR_OF_DAY))

    // Medication 9:00 AM already passed at 10:00 AM -> schedules next day
    val medTrigger = ReminderTriggerCalculator.computeNextTriggerMillis(
      BloomReminderType.MEDICATION, prefs, pred, nowMs, utc
    )
    assertNotNull(medTrigger)
    val medCal = Calendar.getInstance(utc).apply { timeInMillis = medTrigger!! }
    assertEquals(16, medCal.get(Calendar.DAY_OF_MONTH))
    assertEquals(9, medCal.get(Calendar.HOUR_OF_DAY))

    // Hydration every 2 hours
    val hydrationTrigger = ReminderTriggerCalculator.computeNextTriggerMillis(
      BloomReminderType.HYDRATION, prefs, pred, nowMs, utc
    )
    assertEquals(nowMs + 2 * 3_600_000L, hydrationTrigger)

    // Master switch OFF disables every reminder type
    val offPrefs = prefs.copy(masterNotificationsEnabled = false)
    BloomReminderType.entries.forEach { type ->
      assertNull(
        "Type $type must return null when master switch is off",
        ReminderTriggerCalculator.computeNextTriggerMillis(type, offPrefs, pred, nowMs, utc)
      )
    }
  }

  @Test
  fun `scheduler creates notification channels schedules real alarms and cancels all when master switch turns off`() {
    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val shadowAlarmManager = Shadows.shadowOf(alarmManager)

    BloomReminderScheduler.ensureChannels(context)
    val channelIds = notificationManager.notificationChannels.map { it.id }.toSet()
    assertTrue("Cycle reminder channel must exist", BloomReminderScheduler.CHANNEL_CYCLE in channelIds)
    assertTrue("Wellness reminder channel must exist", BloomReminderScheduler.CHANNEL_WELLNESS in channelIds)

    val nowMs = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
      clear()
      set(2026, Calendar.OCTOBER, 15, 10, 0, 0)
    }.timeInMillis

    val enabledPrefs = AppPreferences(
      masterNotificationsEnabled = true,
      periodReminderEnabled = true,
      ovulationReminderEnabled = true,
      fertileWindowReminderEnabled = true,
      cycleEndReminderEnabled = true,
      dailyLogReminderEnabled = true,
      medicationReminderEnabled = true,
      hydrationReminderEnabled = true,
      selfCareReminderEnabled = true
    )

    val scheduled = BloomReminderScheduler.syncSchedules(
      context = context,
      prefs = enabledPrefs,
      prediction = samplePrediction(),
      nowEpochMs = nowMs,
      timeZone = TimeZone.getTimeZone("UTC")
    )
    assertEquals(8, scheduled.size)
    assertEquals(8, shadowAlarmManager.scheduledAlarms.size)

    // Turning Master Notifications OFF immediately cancels every scheduled alarm
    val afterDisable = BloomReminderScheduler.syncSchedules(
      context = context,
      prefs = enabledPrefs.copy(masterNotificationsEnabled = false),
      prediction = samplePrediction(),
      nowEpochMs = nowMs,
      timeZone = TimeZone.getTimeZone("UTC")
    )
    assertTrue(afterDisable.isEmpty())
    assertTrue("All alarms must be cancelled when master switch turns off", shadowAlarmManager.scheduledAlarms.isEmpty())
  }

  @Test
  fun `reschedule receiver accepts boot timezone and date actions and ignores unknown actions`() {
    val receiver = BloomReminderRescheduleReceiver()
    // Unknown action is ignored safely
    receiver.onReceive(context, Intent("com.example.UNEXPECTED_ACTION"))

    // Valid system actions do not throw
    receiver.onReceive(context, Intent(Intent.ACTION_BOOT_COMPLETED))
    receiver.onReceive(context, Intent(Intent.ACTION_TIMEZONE_CHANGED))
    receiver.onReceive(context, Intent(Intent.ACTION_DATE_CHANGED))
  }

  @Test
  fun `hide sensitive information is distinct from FLAG_SECURE and redacts visible and notification copy`() {
    val normalState = BloomUiState(
      isLoaded = true,
      onboardingCompleted = true,
      preferences = AppPreferences(hideSensitiveInfo = false)
    )
    val discreetState = normalState.copy(
      preferences = AppPreferences(hideSensitiveInfo = true)
    )

    // FLAG_SECURE remains active on authenticated screens regardless of hideSensitiveInfo setting
    assertTrue(ScreenSecurityPolicy.isSensitiveScreen(normalState, onboardingStep = 0))
    assertTrue(ScreenSecurityPolicy.isSensitiveScreen(discreetState, onboardingStep = 0))

    // In-app copy redaction toggles cleanly with hideSensitiveInfo
    assertEquals("Menstrual phase", DiscreetCopy.phaseLabel(CyclePhase.MENSTRUAL, hideSensitive = false))
    assertFalse(
      DiscreetCopy.phaseLabel(CyclePhase.MENSTRUAL, hideSensitive = true).contains("Menstrual", ignoreCase = true)
    )
    assertFalse(
      DiscreetCopy.fertileTerm(hideSensitive = true).contains("Fertile", ignoreCase = true)
    )

    // Notification copy redacts sensitive menstrual terms when either hideSensitiveInfo or hideSensitiveNotificationContent is true
    val detailedCopy = ReminderTriggerCalculator.buildNotificationCopy(
      BloomReminderType.PERIOD,
      AppPreferences(hideSensitiveInfo = false, hideSensitiveNotificationContent = false)
    )
    assertTrue(detailedCopy.title.contains("Period", ignoreCase = true))

    val privateCopy = ReminderTriggerCalculator.buildNotificationCopy(
      BloomReminderType.PERIOD,
      AppPreferences(hideSensitiveInfo = false, hideSensitiveNotificationContent = true)
    )
    assertFalse(privateCopy.title.contains("Period", ignoreCase = true))
    assertFalse(privateCopy.body.contains("period", ignoreCase = true))
  }

  @Test
  fun `profile avatar storage persists picked image locally reloads across restarts and handles missing URI gracefully`() {
    val sourceFile = File(context.cacheDir, "sample_picked_avatar.jpg")
    val bmp = Bitmap.createBitmap(120, 120, Bitmap.Config.ARGB_8888)
    bmp.eraseColor(android.graphics.Color.rgb(214, 90, 127))
    FileOutputStream(sourceFile).use { out ->
      bmp.compress(Bitmap.CompressFormat.JPEG, 92, out)
    }
    bmp.recycle()

    val saved = ProfileAvatarStorage.savePickedAvatar(context, Uri.fromFile(sourceFile))
    assertNotNull("Saving picked avatar must succeed", saved)
    assertTrue("Private local copy must exist", File(saved!!.localFilePath).exists())

    // Simulate original picked URI disappearing after restart — local copy must still load!
    assertTrue(sourceFile.delete())
    val reloaded = ProfileAvatarStorage.loadAvatarBitmap(
      context = context,
      localPath = saved.localFilePath,
      persistedUri = saved.persistedUriString
    )
    assertNotNull("Avatar must reload reliably from private local copy after restart", reloaded)
    assertTrue(reloaded!!.width > 0 && reloaded.height > 0)
    reloaded.recycle()

    // Clear removes private file and missing URI returns null gracefully without crashing
    ProfileAvatarStorage.clearSavedAvatar(context)
    assertFalse(ProfileAvatarStorage.avatarFile(context).exists())
    val fallbackResult = ProfileAvatarStorage.loadAvatarBitmap(
      context = context,
      localPath = saved.localFilePath,
      persistedUri = "content://com.example.missing/nonexistent/42"
    )
    assertNull("Missing/unavailable avatar must return null for graceful fallback", fallbackResult)
  }
}
