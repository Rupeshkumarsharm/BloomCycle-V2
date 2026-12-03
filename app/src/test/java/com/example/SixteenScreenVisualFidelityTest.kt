package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppPreferences
import com.example.domain.analytics.CycleAnalyticsEngine
import com.example.domain.model.ActivityLevel
import com.example.domain.model.AnalyticsWindow
import com.example.domain.model.DailyEntry
import com.example.domain.model.FlowLevel
import com.example.domain.model.MoodSwingLevel
import com.example.domain.model.RelationshipStatus
import com.example.domain.model.UserProfile
import com.example.ui.components.PinLockOverlay
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.CycleDetailsShellScreen
import com.example.ui.screens.CycleHistoryShellScreen
import com.example.ui.screens.DailyLogMoreDetailsScreen
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.LogScreen
import com.example.ui.screens.MyProfileScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.RemindersScreen
import com.example.ui.screens.TodayDashboardScreen
import com.example.ui.screens.YouSettingsScreen
import com.example.ui.theme.BloomCycleTheme
import com.example.ui.viewmodel.BloomUiState
import com.example.util.CycleDate
import com.example.util.DeviceAuthPlan
import java.io.File
import java.io.FileOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders all 16 BloomCycle screens with realistic cycle data using Robolectric Native Graphics,
 * verifies logo & botanical resources, validates key UI elements, and exports rendered PNG
 * screenshots to `app/build/visual_qa/` for visual inspection against supplied references.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xhdpi")
class SixteenScreenVisualFidelityTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val today = CycleDate(2026, 10, 14)

  private fun buildRichUiState(): BloomUiState {
    val profile = UserProfile(
      id = "riya-profile",
      name = "Riya Sharma",
      dob = CycleDate(2001, 6, 14),
      relationshipStatus = RelationshipStatus.IN_RELATIONSHIP,
      defaultCycleLength = 28,
      createdAtMillis = 1_700_000_000_000L
    )

    val entries = mutableListOf<DailyEntry>()
    val cycleStarts = listOf(
      CycleDate(2026, 5, 22),
      CycleDate(2026, 6, 19),
      CycleDate(2026, 7, 17),
      CycleDate(2026, 8, 15),
      CycleDate(2026, 9, 12),
      CycleDate(2026, 10, 10)
    )
    cycleStarts.forEachIndexed { idx, start ->
      val periodLen = if (idx % 2 == 0) 5 else 4
      for (d in 0 until periodLen) {
        val date = start.plusDays(d)
        val flow = when (d) {
          0 -> FlowLevel.MEDIUM
          1 -> FlowLevel.HEAVY
          2 -> FlowLevel.MEDIUM
          else -> FlowLevel.LIGHT
        }
        entries.add(
          DailyEntry(
            date = date,
            isPeriod = true,
            flowLevel = flow,
            crampScore = if (d == 1) 3 else if (d == 0) 2 else 1,
            moods = listOf(if (d <= 1) "Tired" else "Calm"),
            moodSwingLevel = if (d == 1) MoodSwingLevel.MILD else MoodSwingLevel.NONE,
            symptoms = if (d <= 1) listOf("Cramps", "Bloating", "Fatigue") else listOf("Headache"),
            sleepDurationHours = if (d <= 1) 6.5f else 7.5f,
            energyLevel = if (d <= 1) 2 else 4,
            stressLevel = if (d <= 1) 3 else 2,
            activityLevel = ActivityLevel.LIGHT,
            exerciseMinutes = 25,
            waterCups = 6,
            notes = if (date == today) "Mild cramps eased after warm tea and a short evening walk." else ""
          )
        )
      }
      val mid = start.plusDays(13)
      if (mid < today) {
        entries.add(
          DailyEntry(
            date = mid,
            isPeriod = false,
            moods = listOf("Happy", "Energetic"),
            symptoms = listOf("Clear skin"),
            sleepDurationHours = 8.0f,
            energyLevel = 5,
            stressLevel = 1,
            activityLevel = ActivityLevel.MODERATE,
            exerciseMinutes = 40,
            waterCups = 8,
            notes = "Feeling energized and focused today."
          )
        )
      }
    }

    val snapshot = CycleAnalyticsEngine.buildAnalyticsSnapshot(
      profile = profile,
      entries = entries,
      showFertileWindow = true,
      today = today,
      window = AnalyticsWindow.ALL
    )

    return BloomUiState(
      isLoaded = true,
      onboardingCompleted = true,
      profile = profile,
      preferences = AppPreferences(
        onboardingCompleted = true,
        showFertileWindow = true,
        pinEnabled = true,
        darkThemePreference = "LIGHT",
        heightCm = 167,
        weightKg = 56,
        bodyFatEstimate = "24–28%",
        bloodGroup = "B+",
        lifestyle = "Moderately Active",
        healthGoal = "Stay Regular & Healthy",
        masterNotificationsEnabled = true,
        periodReminderEnabled = true,
        ovulationReminderEnabled = true,
        fertileWindowReminderEnabled = true,
        dailyLogReminderEnabled = true
      ),
      entries = entries,
      entriesByDate = entries.associateBy { it.date },
      currentDate = today,
      selectedDate = today,
      analytics = snapshot
    )
  }

  private fun saveScreenshot(fileName: String) {
    composeRule.waitForIdle()
    val outDir = File("build/visual_qa").apply { mkdirs() }
    val outFile = File(outDir, fileName)
    var captured: Bitmap? = null
    composeRule.runOnUiThread {
      val rootView: View = composeRule.activity.window.decorView.findViewById(android.R.id.content)
      val w = rootView.width.coerceAtLeast(824)
      val h = rootView.height.coerceAtLeast(1830)
      if (rootView.width <= 0 || rootView.height <= 0) {
        rootView.measure(
          View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
          View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY)
        )
        rootView.layout(0, 0, w, h)
      }
      val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
      val canvas = Canvas(bmp)
      rootView.draw(canvas)
      captured = bmp
    }
    val bmp = requireNotNull(captured) { "Failed to render bitmap for $fileName" }
    FileOutputStream(outFile).use { stream ->
      bmp.compress(Bitmap.CompressFormat.PNG, 92, stream)
    }
    bmp.recycle()
    assertTrue("Screenshot $fileName must be non-empty", outFile.exists() && outFile.length() > 1000L)
  }

  private fun renderAndCapture(fileName: String, content: @Composable () -> Unit) {
    composeRule.setContent {
      BloomCycleTheme(darkThemePreference = "LIGHT") {
        Box(modifier = Modifier.fillMaxSize()) {
          content()
        }
      }
    }
    composeRule.waitForIdle()
    saveScreenshot(fileName)
  }

  @Test
  fun `uploaded emblem logos and extracted medallions decode intact with square logo proportions`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val res = context.resources

    val logoIds = listOf(
      R.drawable.bloomcycle_emblem_foreground,
      R.drawable.bloomcycle_logo_play_512,
      R.drawable.bloomcycle_emblem_trimmed
    )
    logoIds.forEach { resId ->
      val bmp = BitmapFactory.decodeResource(res, resId)
      assertNotNull("Logo drawable $resId must decode", bmp)
      assertEquals("Logo drawable $resId must preserve exact 1:1 square aspect ratio", bmp.width, bmp.height)
      bmp.recycle()
    }

    val medallionIds = listOf(
      R.drawable.medallion_privacy_shield,
      R.drawable.medallion_profile_setup,
      R.drawable.medallion_past_cycles,
      R.drawable.medallion_privacy_pin,
      R.drawable.avatar_default_bloom
    )
    medallionIds.forEach { resId ->
      val bmp = BitmapFactory.decodeResource(res, resId)
      assertNotNull("Medallion/avatar drawable $resId must decode", bmp)
      assertTrue(bmp.width > 50 && bmp.height > 50)
      bmp.recycle()
    }
  }

  @Test(timeout = 60_000)
  fun `capture screens 01 to 05 onboarding flow`() {
    composeRule.setContent {
      BloomCycleTheme(darkThemePreference = "LIGHT") {
        OnboardingScreen(
          onCompleteOnboarding = { _, _, _ -> },
          onTriggerExcelRestore = {}
        )
      }
    }
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("splash_uploaded_emblem").assertIsDisplayed()
    saveScreenshot("screen_01_splash.png")

    composeRule.onNodeWithTag("onboarding_next_btn").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("privacy_shield_medallion").assertIsDisplayed()
    saveScreenshot("screen_02_privacy_pledge.png")

    composeRule.onNodeWithTag("onboarding_next_btn").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("profile_setup_medallion").assertIsDisplayed()
    saveScreenshot("screen_03_profile_setup.png")

    composeRule.onNodeWithTag("onboarding_next_btn").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("past_cycles_medallion").assertIsDisplayed()
    saveScreenshot("screen_04_past_cycles.png")

    composeRule.onNodeWithTag("onboarding_next_btn").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("privacy_pin_medallion").assertIsDisplayed()
    saveScreenshot("screen_05_privacy_pin.png")
  }

  @Test(timeout = 60_000)
  fun `capture screen 06 pin lock`() {
    renderAndCapture("screen_06_pin_lock.png") {
      PinLockOverlay(
        userName = "Riya Sharma",
        errorMessage = null,
        recoveryErrorMessage = null,
        lockoutRemainingSeconds = 0,
        isVerifyingPin = false,
        hasPendingBackupAction = false,
        resolveDeviceAuthPlan = { DeviceAuthPlan.UseConfirmDeviceCredentialIntent },
        isRecoverySetupOpen = false,
        onPinSubmitted = {},
        onClearError = {},
        onStartPinRecovery = {},
        onPinRecoveryConfirmed = {},
        onCancelPinRecovery = {}
      )
    }
    composeRule.onNodeWithTag("pin_lock_screen").assertIsDisplayed()
    composeRule.onNodeWithTag("pin_biometric_btn").assertIsDisplayed()
    composeRule.onNodeWithTag("forgot_pin_btn").assertIsDisplayed()
  }

  @Test(timeout = 60_000)
  fun `capture screen 07 today dashboard`() {
    val state = buildRichUiState()
    renderAndCapture("screen_07_today.png") {
      TodayDashboardScreen(
        uiState = state,
        onQuickTogglePeriodToday = {},
        onOpenTodayLog = {},
        onOpenCalendar = {},
        onOpenInsights = {}
      )
    }
    composeRule.onNodeWithTag("screen_home_today").assertIsDisplayed()
  }

  @Test(timeout = 60_000)
  fun `capture screen 08 calendar`() {
    val state = buildRichUiState()
    renderAndCapture("screen_08_calendar.png") {
      CalendarScreen(
        uiState = state,
        onSelectDate = {},
        onEditSelectedDay = {}
      )
    }
    composeRule.onNodeWithTag("calendar_month_header").assertIsDisplayed()
  }

  @Test(timeout = 60_000)
  fun `capture screen 09 daily wellness log`() {
    val state = buildRichUiState()
    renderAndCapture("screen_09_daily_log.png") {
      LogScreen(
        uiState = state,
        onSelectDate = {},
        onSaveEntry = {},
        onAddCustomOption = { _, _ -> },
        onBack = {}
      )
    }
    composeRule.onNodeWithTag("screen_daily_log").assertIsDisplayed()
  }

  @Test(timeout = 60_000)
  fun `capture screen 10 daily log more details`() {
    val state = buildRichUiState()
    renderAndCapture("screen_10_more_details.png") {
      DailyLogMoreDetailsScreen(
        uiState = state,
        onSaveEntry = {},
        onAddCustomOption = { _, _ -> },
        onBack = {}
      )
    }
    composeRule.onNodeWithTag("screen_daily_log_more_details").assertIsDisplayed()
  }

  @Test(timeout = 60_000)
  fun `capture screen 11 insights`() {
    val state = buildRichUiState()
    renderAndCapture("screen_11_insights.png") {
      InsightsScreen(
        uiState = state,
        onSelectWindow = {}
      )
    }
    composeRule.onNodeWithTag("screen_insights").assertIsDisplayed()
  }

  @Test(timeout = 60_000)
  fun `capture screen 12 cycle history`() {
    val state = buildRichUiState()
    renderAndCapture("screen_12_cycle_history.png") {
      CycleHistoryShellScreen(
        uiState = state,
        onOpenCycleDetails = {},
        onOpenDailyLog = {}
      )
    }
    composeRule.onNodeWithTag("screen_cycle_history").assertIsDisplayed()
  }

  @Test(timeout = 60_000)
  fun `capture screen 13a and 13b cycle details`() {
    val state = buildRichUiState()
    composeRule.setContent {
      BloomCycleTheme(darkThemePreference = "LIGHT") {
        CycleDetailsShellScreen(
          uiState = state,
          cycleIndex = state.analytics.cycles.lastIndex,
          onBack = {},
          onOpenCalendar = {}
        )
      }
    }
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("cycle_details_shell").assertIsDisplayed()
    saveScreenshot("screen_13a_cycle_details_summary.png")

    composeRule.onNodeWithTag("cycle_details_tab_daily_logs").performClick()
    composeRule.waitForIdle()
    saveScreenshot("screen_13b_cycle_details_logs.png")
  }

  @Test(timeout = 60_000)
  fun `capture screen 14 settings and preferences`() {
    val state = buildRichUiState()
    renderAndCapture("screen_14_settings.png") {
      YouSettingsScreen(
        uiState = state,
        onSaveProfile = {},
        onToggleFertileWindow = {},
        onSelectThemeMode = {},
        onSetPin = {},
        onDisablePin = {},
        onLockNow = {},
        onExportExcel = {},
        onImportExcel = {},
        onAddCustomOption = { _, _ -> },
        onDeleteCustomOption = {},
        onClearAllData = {}
      )
    }
    composeRule.onNodeWithTag("screen_settings").assertIsDisplayed()
  }

  @Test(timeout = 60_000)
  fun `capture screen 15 my profile`() {
    val state = buildRichUiState()
    renderAndCapture("screen_15_my_profile.png") {
      MyProfileScreen(
        uiState = state,
        onBack = {},
        onSaveProfile = {},
        onUpdateExtendedProfile = { _, _, _, _, _, _, _, _ -> },
        onPickAvatar = {},
        onClearAvatar = {}
      )
    }
    composeRule.onNodeWithTag("screen_my_profile").assertIsDisplayed()
    composeRule.onNodeWithTag("profile_list")
      .performScrollToNode(hasTestTag("profile_quick_stats_card"))
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("profile_quick_stats_card").assertIsDisplayed()
    saveScreenshot("screen_15b_my_profile_stats.png")
  }

  @Test(timeout = 60_000)
  fun `capture screen 16 reminders and notifications`() {
    val state = buildRichUiState()
    renderAndCapture("screen_16_reminders.png") {
      RemindersScreen(
        uiState = state,
        onBack = {},
        onUpdateReminders = {}
      )
    }
    composeRule.onNodeWithTag("screen_reminders").assertIsDisplayed()
    composeRule.onNodeWithTag("reminders_master_switch").assertIsDisplayed()
  }
}
