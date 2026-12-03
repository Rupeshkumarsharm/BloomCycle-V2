package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.BloomDatabase
import com.example.data.PreferencesStore
import com.example.domain.analytics.CycleAnalyticsEngine
import com.example.util.CycleDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Receives scheduled local alarm intents, displays the privacy-aware notification,
 * and reschedules the next occurrence cleanly in the background.
 */
class BloomReminderReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent?) {
    if (intent?.action != BloomReminderScheduler.ACTION_FIRE_REMINDER) return
    val type = BloomReminderType.fromNameOrNull(
      intent.getStringExtra(BloomReminderScheduler.EXTRA_REMINDER_TYPE)
    ) ?: return

    val pendingResult = goAsync()
    val appContext = context.applicationContext
    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
      try {
        val prefs = PreferencesStore(appContext).preferencesFlow.first()
        if (prefs.masterNotificationsEnabled) {
          BloomReminderScheduler.postReminderNotification(appContext, type, prefs)
        }
        rescheduleFromLocalStore(appContext)
      } finally {
        pendingResult?.finish()
      }
    }
  }
}

/**
 * Re-registers all active local reminders automatically after device reboot, timezone change,
 * clock change, midnight date change, or app update.
 */
class BloomReminderRescheduleReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent?) {
    val action = intent?.action ?: return
    if (action !in ALLOWED_RESCHEDULE_ACTIONS) return

    val pendingResult = goAsync()
    val appContext = context.applicationContext
    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
      try {
        rescheduleFromLocalStore(appContext)
      } finally {
        pendingResult?.finish()
      }
    }
  }

  companion object {
    val ALLOWED_RESCHEDULE_ACTIONS: Set<String> = setOf(
      Intent.ACTION_BOOT_COMPLETED,
      Intent.ACTION_TIMEZONE_CHANGED,
      Intent.ACTION_TIME_CHANGED,
      Intent.ACTION_DATE_CHANGED,
      Intent.ACTION_MY_PACKAGE_REPLACED
    )
  }
}

internal suspend fun rescheduleFromLocalStore(appContext: Context) {
  val prefs = PreferencesStore(appContext).preferencesFlow.first()
  if (!prefs.masterNotificationsEnabled) {
    BloomReminderScheduler.cancelAll(appContext)
    return
  }
  val db = BloomDatabase.getInstance(appContext)
  val profile = db.userProfileDao().getProfileOnce()?.toDomain()
  val entries = db.dailyEntryDao().getAllEntriesOnce().map { it.toDomain() }
  val snapshot = CycleAnalyticsEngine.buildAnalyticsSnapshot(
    profile = profile,
    entries = entries,
    showFertileWindow = prefs.showFertileWindow,
    today = CycleDate.today()
  )
  BloomReminderScheduler.syncSchedules(
    context = appContext,
    prefs = prefs,
    prediction = snapshot.prediction
  )
}
