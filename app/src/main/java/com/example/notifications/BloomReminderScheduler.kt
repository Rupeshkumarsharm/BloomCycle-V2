package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.AlarmManagerCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AppPreferences
import com.example.domain.model.CyclePrediction
import com.example.util.CycleDate
import java.util.Calendar
import java.util.TimeZone

enum class BloomReminderType(
  val requestCode: Int,
  val notificationId: Int,
  val channelId: String
) {
  PERIOD(4001, 5001, BloomReminderScheduler.CHANNEL_CYCLE),
  OVULATION(4002, 5002, BloomReminderScheduler.CHANNEL_CYCLE),
  FERTILE_WINDOW(4003, 5003, BloomReminderScheduler.CHANNEL_CYCLE),
  CYCLE_END(4004, 5004, BloomReminderScheduler.CHANNEL_CYCLE),
  DAILY_LOG(4005, 5005, BloomReminderScheduler.CHANNEL_WELLNESS),
  MEDICATION(4006, 5006, BloomReminderScheduler.CHANNEL_WELLNESS),
  HYDRATION(4007, 5007, BloomReminderScheduler.CHANNEL_WELLNESS),
  SELF_CARE(4008, 5008, BloomReminderScheduler.CHANNEL_WELLNESS);

  companion object {
    fun fromNameOrNull(name: String?): BloomReminderType? =
      entries.firstOrNull { it.name == name }
  }
}

data class ReminderNotificationCopy(
  val title: String,
  val body: String
)

/**
 * Pure deterministic trigger-time & discreet copy calculator for all 8 BloomCycle reminders.
 * Handles timezone offsets, date rollovers, and user timing selections cleanly on API 24+.
 */
object ReminderTriggerCalculator {

  fun isEnabled(type: BloomReminderType, prefs: AppPreferences): Boolean {
    if (!prefs.masterNotificationsEnabled) return false
    return when (type) {
      BloomReminderType.PERIOD -> prefs.periodReminderEnabled
      BloomReminderType.OVULATION -> prefs.ovulationReminderEnabled
      BloomReminderType.FERTILE_WINDOW -> prefs.fertileWindowReminderEnabled
      BloomReminderType.CYCLE_END -> prefs.cycleEndReminderEnabled
      BloomReminderType.DAILY_LOG -> prefs.dailyLogReminderEnabled
      BloomReminderType.MEDICATION -> prefs.medicationReminderEnabled
      BloomReminderType.HYDRATION -> prefs.hydrationReminderEnabled
      BloomReminderType.SELF_CARE -> prefs.selfCareReminderEnabled
    }
  }

  fun computeNextTriggerMillis(
    type: BloomReminderType,
    prefs: AppPreferences,
    prediction: CyclePrediction?,
    nowEpochMs: Long = System.currentTimeMillis(),
    timeZone: TimeZone = TimeZone.getDefault()
  ): Long? {
    if (!isEnabled(type, prefs)) return null

    return when (type) {
      BloomReminderType.PERIOD -> {
        val nextStart = prediction?.nextPeriodStart ?: return null
        val leadDays = parseLeadDays(prefs.periodReminderTiming, defaultDays = 2)
        val targetDate = nextStart.minusDays(leadDays)
        nextFutureDateAtTime(targetDate, hour24 = 9, minute = 0, nowEpochMs = nowEpochMs, timeZone = timeZone)
      }

      BloomReminderType.OVULATION -> {
        val ovuDay = prediction?.estimatedOvulationDay ?: return null
        val leadDays = parseLeadDays(prefs.ovulationReminderTiming, defaultDays = 0)
        val targetDate = ovuDay.minusDays(leadDays)
        nextFutureDateAtTime(targetDate, hour24 = 9, minute = 0, nowEpochMs = nowEpochMs, timeZone = timeZone)
      }

      BloomReminderType.FERTILE_WINDOW -> {
        val fertileStart = prediction?.fertileWindowStart ?: return null
        val leadDays = parseLeadDays(prefs.fertileWindowReminderTiming, defaultDays = 1)
        val targetDate = fertileStart.minusDays(leadDays)
        nextFutureDateAtTime(targetDate, hour24 = 9, minute = 0, nowEpochMs = nowEpochMs, timeZone = timeZone)
      }

      BloomReminderType.CYCLE_END -> {
        val endDate = prediction?.estimatedPeriodEnd ?: return null
        val leadDays = parseLeadDays(prefs.cycleEndReminderTiming, defaultDays = 0)
        val targetDate = endDate.minusDays(leadDays)
        nextFutureDateAtTime(targetDate, hour24 = 18, minute = 0, nowEpochMs = nowEpochMs, timeZone = timeZone)
      }

      BloomReminderType.DAILY_LOG -> {
        val (hour, minute) = parseTimeOfDay(prefs.dailyLogReminderTime, defaultHour = 20, defaultMinute = 0)
        nextDailyTime(hour, minute, nowEpochMs, timeZone)
      }

      BloomReminderType.MEDICATION -> {
        val (hour, minute) = parseTimeOfDay(prefs.medicationReminderTime, defaultHour = 9, defaultMinute = 0)
        nextDailyTime(hour, minute, nowEpochMs, timeZone)
      }

      BloomReminderType.HYDRATION -> {
        val hours = parseIntervalHours(prefs.hydrationReminderInterval, defaultHours = 3)
        nowEpochMs + hours * 3_600_000L
      }

      BloomReminderType.SELF_CARE -> {
        val dayStep = when {
          prefs.selfCareReminderFrequency.contains("Weekly", ignoreCase = true) -> 7
          prefs.selfCareReminderFrequency.contains("2 days", ignoreCase = true) -> 2
          else -> 1
        }
        val cal = Calendar.getInstance(timeZone).apply {
          timeInMillis = nowEpochMs
          set(Calendar.HOUR_OF_DAY, 19)
          set(Calendar.MINUTE, 0)
          set(Calendar.SECOND, 0)
          set(Calendar.MILLISECOND, 0)
          if (timeInMillis <= nowEpochMs + 10_000L) {
            add(Calendar.DAY_OF_YEAR, dayStep)
          }
        }
        cal.timeInMillis
      }
    }
  }

  fun buildNotificationCopy(
    type: BloomReminderType,
    prefs: AppPreferences
  ): ReminderNotificationCopy {
    val discreet = prefs.hideSensitiveInfo || prefs.hideSensitiveNotificationContent
    if (discreet) {
      return when (type) {
        BloomReminderType.HYDRATION -> ReminderNotificationCopy(
          title = "BloomCycle Wellness",
          body = "Time for a quick hydration break."
        )
        BloomReminderType.SELF_CARE -> ReminderNotificationCopy(
          title = "BloomCycle Wellness",
          body = "Take a calm moment for yourself today."
        )
        else -> ReminderNotificationCopy(
          title = "BloomCycle Check-In",
          body = "Open BloomCycle to view your private reminder."
        )
      }
    }

    return when (type) {
      BloomReminderType.PERIOD -> ReminderNotificationCopy(
        title = "Upcoming Period Reminder",
        body = "Your estimated period window is approaching (${prefs.periodReminderTiming.lowercase()})."
      )
      BloomReminderType.OVULATION -> ReminderNotificationCopy(
        title = "Ovulation Estimate",
        body = "Estimated ovulation day is coming up based on your local cycle history."
      )
      BloomReminderType.FERTILE_WINDOW -> ReminderNotificationCopy(
        title = "Fertile Window Estimate",
        body = "Your estimated fertile window is beginning soon."
      )
      BloomReminderType.CYCLE_END -> ReminderNotificationCopy(
        title = "Cycle Summary Check-In",
        body = "Review your current period log and add any closing notes."
      )
      BloomReminderType.DAILY_LOG -> ReminderNotificationCopy(
        title = "Daily Wellness Check-In",
        body = "Take 30 seconds to log your mood, symptoms, and sleep locally."
      )
      BloomReminderType.MEDICATION -> {
        val label = prefs.medicationReminderNote.trim().ifEmpty { "your scheduled medication" }
        ReminderNotificationCopy(
          title = "Medication Reminder",
          body = "Time for $label."
        )
      }
      BloomReminderType.HYDRATION -> ReminderNotificationCopy(
        title = "Hydration Reminder",
        body = "Sip a glass of water to stay energized throughout your cycle."
      )
      BloomReminderType.SELF_CARE -> ReminderNotificationCopy(
        title = "Self-Care Reminder",
        body = "Pause for gentle stretching, rest, or mindful breathing today."
      )
    }
  }

  internal fun parseLeadDays(timing: String, defaultDays: Int): Int {
    val clean = timing.trim().lowercase()
    if (clean.contains("on the day") || clean.startsWith("0")) return 0
    val digits = Regex("(\\d+)").find(clean)?.groupValues?.getOrNull(1)?.toIntOrNull()
    return (digits ?: defaultDays).coerceIn(0, 14)
  }

  internal fun parseIntervalHours(label: String, defaultHours: Int): Int {
    val digits = Regex("(\\d+)").find(label)?.groupValues?.getOrNull(1)?.toIntOrNull()
    return (digits ?: defaultHours).coerceIn(1, 12)
  }

  internal fun parseTimeOfDay(label: String, defaultHour: Int, defaultMinute: Int): Pair<Int, Int> {
    val match = Regex("(\\d{1,2}):(\\d{2})\\s*(AM|PM)?", RegexOption.IGNORE_CASE).find(label.trim())
      ?: return defaultHour to defaultMinute
    var hour = match.groupValues[1].toIntOrNull() ?: return defaultHour to defaultMinute
    val minute = (match.groupValues[2].toIntOrNull() ?: 0).coerceIn(0, 59)
    val amPm = match.groupValues.getOrNull(3)?.uppercase().orEmpty()
    if (amPm == "PM" && hour in 1..11) hour += 12
    if (amPm == "AM" && hour == 12) hour = 0
    return hour.coerceIn(0, 23) to minute
  }

  private fun nextFutureDateAtTime(
    date: CycleDate,
    hour24: Int,
    minute: Int,
    nowEpochMs: Long,
    timeZone: TimeZone
  ): Long? {
    val cal = Calendar.getInstance(timeZone).apply {
      clear()
      set(Calendar.YEAR, date.year)
      set(Calendar.MONTH, date.month - 1)
      set(Calendar.DAY_OF_MONTH, date.day)
      set(Calendar.HOUR_OF_DAY, hour24)
      set(Calendar.MINUTE, minute)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }
    return if (cal.timeInMillis > nowEpochMs + 10_000L) cal.timeInMillis else null
  }

  private fun nextDailyTime(
    hour24: Int,
    minute: Int,
    nowEpochMs: Long,
    timeZone: TimeZone
  ): Long {
    val cal = Calendar.getInstance(timeZone).apply {
      timeInMillis = nowEpochMs
      set(Calendar.HOUR_OF_DAY, hour24)
      set(Calendar.MINUTE, minute)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
      if (timeInMillis <= nowEpochMs + 10_000L) {
        add(Calendar.DAY_OF_YEAR, 1)
      }
    }
    return cal.timeInMillis
  }
}

/**
 * Real offline Android AlarmManager + NotificationManager scheduler for BloomCycle.
 *
 * Uses Play-policy-safe `AlarmManagerCompat.setAndAllowWhileIdle` (zero restricted exact-alarm
 * permissions) and creates dedicated NotificationChannels on Android 8+ (API 26+).
 */
object BloomReminderScheduler {
  const val CHANNEL_CYCLE = "bloomcycle_cycle_reminders"
  const val CHANNEL_WELLNESS = "bloomcycle_wellness_reminders"
  const val EXTRA_REMINDER_TYPE = "com.example.notifications.EXTRA_REMINDER_TYPE"
  const val ACTION_FIRE_REMINDER = "com.example.notifications.ACTION_FIRE_REMINDER"

  fun hasNotificationPermission(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
    return ContextCompat.checkSelfPermission(
      context,
      Manifest.permission.POST_NOTIFICATIONS
    ) == PackageManager.PERMISSION_GRANTED
  }

  fun ensureChannels(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

    val cycleChannel = NotificationChannel(
      CHANNEL_CYCLE,
      "Cycle Reminders",
      NotificationManager.IMPORTANCE_DEFAULT
    ).apply {
      description = "Local reminders for upcoming period, ovulation, fertile window, and cycle checkpoints."
      enableVibration(true)
    }

    val wellnessChannel = NotificationChannel(
      CHANNEL_WELLNESS,
      "Daily & Wellness Reminders",
      NotificationManager.IMPORTANCE_DEFAULT
    ).apply {
      description = "Local daily log, medication, hydration, and self-care reminders."
      enableVibration(true)
    }

    manager.createNotificationChannel(cycleChannel)
    manager.createNotificationChannel(wellnessChannel)
  }

  fun syncSchedules(
    context: Context,
    prefs: AppPreferences,
    prediction: CyclePrediction?,
    nowEpochMs: Long = System.currentTimeMillis(),
    timeZone: TimeZone = TimeZone.getDefault()
  ): Map<BloomReminderType, Long> {
    val appContext = context.applicationContext
    ensureChannels(appContext)

    if (!prefs.masterNotificationsEnabled) {
      cancelAll(appContext)
      return emptyMap()
    }

    val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
      ?: return emptyMap()
    val scheduled = linkedMapOf<BloomReminderType, Long>()

    for (type in BloomReminderType.entries) {
      val triggerAt = ReminderTriggerCalculator.computeNextTriggerMillis(
        type = type,
        prefs = prefs,
        prediction = prediction,
        nowEpochMs = nowEpochMs,
        timeZone = timeZone
      )
      if (triggerAt != null) {
        val pendingIntent = buildReminderPendingIntent(
          context = appContext,
          type = type,
          flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
          AlarmManagerCompat.setAndAllowWhileIdle(
            alarmManager,
            AlarmManager.RTC_WAKEUP,
            triggerAt,
            pendingIntent
          )
          scheduled[type] = triggerAt
        }
      } else {
        cancelReminder(appContext, alarmManager, type)
      }
    }
    return scheduled
  }

  fun cancelAll(context: Context) {
    val appContext = context.applicationContext
    val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    for (type in BloomReminderType.entries) {
      cancelReminder(appContext, alarmManager, type)
    }
  }

  fun postReminderNotification(
    context: Context,
    type: BloomReminderType,
    prefs: AppPreferences
  ): Boolean {
    val appContext = context.applicationContext
    if (!prefs.masterNotificationsEnabled) return false
    if (!ReminderTriggerCalculator.isEnabled(type, prefs)) return false
    if (!hasNotificationPermission(appContext)) return false

    ensureChannels(appContext)
    val copy = ReminderTriggerCalculator.buildNotificationCopy(type, prefs)

    val openAppIntent = Intent(appContext, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val contentPendingIntent = PendingIntent.getActivity(
      appContext,
      type.notificationId,
      openAppIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val visibility = if (prefs.showNotificationsOnLockScreen && !prefs.hideSensitiveNotificationContent && !prefs.hideSensitiveInfo) {
      NotificationCompat.VISIBILITY_PUBLIC
    } else {
      NotificationCompat.VISIBILITY_PRIVATE
    }

    val builder = NotificationCompat.Builder(appContext, type.channelId)
      .setSmallIcon(R.drawable.ic_bloom_sakura_mark)
      .setContentTitle(copy.title)
      .setContentText(copy.body)
      .setStyle(NotificationCompat.BigTextStyle().bigText(copy.body))
      .setAutoCancel(true)
      .setVisibility(visibility)
      .setPriority(NotificationCompat.PRIORITY_DEFAULT)
      .setContentIntent(contentPendingIntent)

    if (prefs.notificationSound.equals("Silent", ignoreCase = true)) {
      builder.setSilent(true)
    }
    if (!prefs.notificationVibration) {
      builder.setVibrate(longArrayOf(0L))
    }

    return runCatching {
      NotificationManagerCompat.from(appContext).notify(type.notificationId, builder.build())
      true
    }.getOrDefault(false)
  }

  private fun cancelReminder(context: Context, alarmManager: AlarmManager, type: BloomReminderType) {
    val existing = buildReminderPendingIntent(
      context = context,
      type = type,
      flags = PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
    )
    if (existing != null) {
      alarmManager.cancel(existing)
      existing.cancel()
    }
  }

  internal fun buildReminderPendingIntent(
    context: Context,
    type: BloomReminderType,
    flags: Int
  ): PendingIntent? {
    val intent = Intent(context, BloomReminderReceiver::class.java).apply {
      action = ACTION_FIRE_REMINDER
      putExtra(EXTRA_REMINDER_TYPE, type.name)
    }
    return PendingIntent.getBroadcast(context, type.requestCode, intent, flags)
  }
}
