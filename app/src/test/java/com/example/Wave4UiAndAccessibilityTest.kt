package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertContentDescriptionContains
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.data.PastCycleRange
import com.example.domain.analytics.CycleAnalyticsEngine
import com.example.domain.model.DailyEntry
import com.example.domain.model.DerivedCycle
import com.example.domain.model.FlowLevel
import com.example.domain.model.RelationshipStatus
import com.example.domain.model.UserProfile
import com.example.ui.components.CrampByCycleDayChart
import com.example.ui.components.CycleDatePickerDialog
import com.example.ui.components.CycleLengthTrendChart
import com.example.ui.components.DailyLogEditor
import com.example.ui.components.computeTrendChartHorizontalGeometry
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.YouSettingsScreen
import com.example.ui.theme.BloomCycleTheme
import com.example.ui.viewmodel.BloomUiState
import com.example.util.CycleDate
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class Wave4UiAndAccessibilityTest {

  @get:Rule
  val composeRule = createComposeRule()

  // ---------------------------------------------------------------------------
  // Edge-2: Sleep duration Clear action + Locale.US formatting
  // ---------------------------------------------------------------------------

  @Test(timeout = 30_000)
  fun `edge2 dailyLogEditor formats sleep with US locale and clears sleep duration back to null`() {
    val previousLocale = Locale.getDefault()
    Locale.setDefault(Locale.FRANCE)
    try {
      val date = CycleDate(2026, 10, 14)
      val saved = mutableListOf<DailyEntry>()
      val initialEntry = DailyEntry(
        date = date,
        sleepDurationHours = 7.5f
      )

      composeRule.setContent {
        BloomCycleTheme {
          Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            DailyLogEditor(
              date = date,
              existingEntry = initialEntry,
              periodDayNumber = null,
              customOptions = emptyList(),
              onSaveEntry = { saved.add(it) },
              onAddCustomOption = { _, _ -> }
            )
          }
        }
      }
      composeRule.waitForIdle()

      composeRule.onNodeWithTag("more_details_toggle", useUnmergedTree = true)
        .performScrollTo()
        .performClick()
      composeRule.waitForIdle()

      // Even under Locale.FRANCE, sleep duration must use Locale.US ("7.5 hrs", not "7,5 hrs")
      composeRule.onNodeWithTag("sleep_duration_value")
        .performScrollTo()
        .assertTextEquals("7.5 hrs")

      // Clear button resets sleepDurationHours to null and hides itself
      composeRule.onNodeWithTag("clear_sleep_duration_btn")
        .performScrollTo()
        .assertIsDisplayed()
        .performClick()
      composeRule.waitForIdle()

      composeRule.onNodeWithTag("sleep_duration_value").assertTextEquals("Not logged")
      composeRule.onNodeWithTag("clear_sleep_duration_btn").assertDoesNotExist()
      assertTrue(saved.isNotEmpty())
      assertNull(saved.last().sleepDurationHours)
    } finally {
      Locale.setDefault(previousLocale)
    }
  }

  // ---------------------------------------------------------------------------
  // Edge-3 UI: Onboarding historical period duration validation
  // ---------------------------------------------------------------------------

  @Test(timeout = 30_000)
  fun `edge3 onboarding displays validation error for overlong period range and refuses silent truncation`() {
    val today = CycleDate.today()
    val defaultEnd = today.minusDays(24)
    val completedRanges = mutableListOf<PastCycleRange>()

    composeRule.setContent {
      BloomCycleTheme {
        OnboardingScreen(
          onCompleteOnboarding = { _, ranges, _ -> completedRanges.addAll(ranges) },
          onTriggerExcelRestore = {}
        )
      }
    }
    composeRule.waitForIdle()

    // Step 0 -> Step 1 -> Step 2 (Optional past cycles)
    composeRule.onNodeWithTag("onboarding_next_btn").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("onboarding_next_btn").performClick()
    composeRule.waitForIdle()

    // Change Period End Date to today (28 days after default start = 29 inclusive days > 15 max)
    composeRule.onNodeWithTag("past_cycle_end_btn").performClick()
    composeRule.waitForIdle()
    if (defaultEnd.year != today.year || defaultEnd.month != today.month) {
      composeRule.onNodeWithTag("date_picker_next_month").performClick()
      composeRule.waitForIdle()
    }
    composeRule.onNodeWithTag("date_picker_day_${today.day}").performClick()
    composeRule.onNodeWithTag("date_picker_confirm").performClick()
    composeRule.waitForIdle()

    // Validation warning must be visible and tapping Add must NOT add a silently truncated cycle
    composeRule.onNodeWithTag("past_cycle_validation_error").assertIsDisplayed()
    composeRule.onNodeWithTag("add_past_cycle_btn").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithText("Added history (1)").assertDoesNotExist()
  }

  // ---------------------------------------------------------------------------
  // Life-1: CalendarScreen displayedMonth sync & EditProfileDialog scrollability
  // ---------------------------------------------------------------------------

  @Test(timeout = 30_000)
  fun `life1 calendarScreen syncs displayedMonth on external selectedDate change and preserves manual browsing`() {
    val today = CycleDate(2026, 10, 15)
    var selectedDate by mutableStateOf(today)

    composeRule.setContent {
      BloomCycleTheme {
        CalendarScreen(
          uiState = BloomUiState(
            isLoaded = true,
            currentDate = today,
            selectedDate = selectedDate
          ),
          onSelectDate = { selectedDate = it },
          onEditSelectedDay = {}
        )
      }
    }
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("calendar_month_header").assertTextEquals("October 2026")

    // External selectedDate change to a different month -> displayedMonth syncs automatically
    Snapshot.withMutableSnapshot {
      selectedDate = CycleDate(2026, 8, 12)
    }
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("calendar_month_header").assertTextEquals("August 2026")

    // Manual month navigation still works
    composeRule.onNodeWithTag("calendar_prev_month").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("calendar_month_header").assertTextEquals("July 2026")

    // Same-month selectedDate update (still August) must NOT reset manual month browsing away from July
    Snapshot.withMutableSnapshot {
      selectedDate = CycleDate(2026, 8, 14)
    }
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("calendar_month_header").assertTextEquals("July 2026")

    // Jump back via calendar_today_btn
    composeRule.onNodeWithTag("calendar_today_btn").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("calendar_month_header").assertTextEquals("October 2026")
  }

  @Test(timeout = 30_000)
  @Config(sdk = [36], qualifiers = "w640dp-h360dp-land")
  fun `life1 editProfileDialog scrolls vertically in compact landscape height and keeps controls reachable`() {
    var savedProfile: UserProfile? = null
    val initialProfile = UserProfile(
      id = "u-clara",
      name = "Clara",
      dob = CycleDate(1996, 6, 15),
      relationshipStatus = RelationshipStatus.SINGLE,
      defaultCycleLength = 28
    )

    composeRule.mainClock.autoAdvance = false
    composeRule.setContent {
      BloomCycleTheme {
        YouSettingsScreen(
          uiState = BloomUiState(
            isLoaded = true,
            profile = initialProfile,
            currentDate = CycleDate(2026, 10, 15),
            selectedDate = CycleDate(2026, 10, 15)
          ),
          onSaveProfile = { savedProfile = it },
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
    }
    composeRule.mainClock.advanceTimeBy(100L)

    composeRule.onNodeWithTag("edit_profile_btn").performClick()
    composeRule.mainClock.advanceTimeBy(100L)

    // Select Custom relationship status inside scrollable dialog content
    composeRule.onNodeWithTag("edit_profile_rel_custom")
      .performScrollTo()
      .performClick()
    composeRule.mainClock.advanceTimeBy(100L)

    // Scroll to the newly revealed custom relationship field and enter text
    composeRule.onNodeWithTag("edit_profile_custom_relationship_input")
      .performScrollTo()
      .assertIsDisplayed()
      .performTextInput("Long-term partner")
    composeRule.mainClock.advanceTimeBy(100L)

    // Cancel and Save buttons remain visible and actionable
    composeRule.onNodeWithTag("edit_profile_cancel_btn").assertIsDisplayed()
    composeRule.onNodeWithTag("edit_profile_save_btn").assertIsDisplayed().performClick()
    composeRule.mainClock.advanceTimeBy(100L)

    assertNotNull(savedProfile)
    assertEquals(RelationshipStatus.CUSTOM, savedProfile?.relationshipStatus)
    assertEquals("Long-term partner", savedProfile?.customRelationshipLabel)
  }

  // ---------------------------------------------------------------------------
  // A11y-1: Density-aware chart hit-testing at density 3.0f (xxhdpi)
  // ---------------------------------------------------------------------------

  @Test(timeout = 30_000)
  @Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
  fun `a11y1 cycleLengthTrendChart hit testing at 3x density selects exact plotted points`() {
    val cycles = (1..6).map { idx ->
      DerivedCycle(
        cycleIndex = idx,
        startDate = CycleDate(2026, idx, 1),
        endDate = CycleDate(2026, idx, 5),
        periodDurationDays = 5,
        cycleLengthDays = 27 + (idx % 3),
        averageCrampScore = 2.0f,
        maxCrampScore = 3,
        totalSymptomLogs = 4,
        dominantMood = "Calm",
        userAgeAtStart = 30
      )
    }

    var observedDensity: Density? = null
    composeRule.setContent {
      BloomCycleTheme {
        observedDensity = LocalDensity.current
        Box(modifier = Modifier.width(320.dp)) {
          CycleLengthTrendChart(
            cycles = cycles,
            averageLength = 28.0f
          )
        }
      }
    }
    composeRule.waitForIdle()

    val testDensity = checkNotNull(observedDensity)
    assertEquals(3.0f, testDensity.density, 0.01f)

    // Initially selects last cycle (Cycle 6)
    composeRule.onNodeWithTag("cycle_length_selected_summary")
      .assertTextContains("Cycle 6", substring = true)

    // Tap near the boundary just left of the midpoint between Cycle 1 (72px) and Cycle 2 (240px):
    // at 3x density, midpoint is 156px so x=150px MUST select Cycle 1 (old hardcoded 24f bug had
    // midpoint at 116px and would have mis-selected Cycle 2!)
    composeRule.onNodeWithTag("cycle_length_trend_chart").performTouchInput {
      val geom = computeTrendChartHorizontalGeometry(width.toFloat(), testDensity)
      val mid01 = (geom.xForIndex(0, cycles.size) + geom.xForIndex(1, cycles.size)) / 2f
      click(Offset(mid01 - 6f, centerY))
    }
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("cycle_length_selected_summary")
      .assertTextContains("Cycle 1", substring = true)

    // Tap just right of midpoint -> selects Cycle 2
    composeRule.onNodeWithTag("cycle_length_trend_chart").performTouchInput {
      val geom = computeTrendChartHorizontalGeometry(width.toFloat(), testDensity)
      val mid01 = (geom.xForIndex(0, cycles.size) + geom.xForIndex(1, cycles.size)) / 2f
      click(Offset(mid01 + 6f, centerY))
    }
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("cycle_length_selected_summary")
      .assertTextContains("Cycle 2", substring = true)

    // Tap Cycle 6 exact x coordinate -> selects Cycle 6
    composeRule.onNodeWithTag("cycle_length_trend_chart").performTouchInput {
      val geom = computeTrendChartHorizontalGeometry(width.toFloat(), testDensity)
      click(Offset(geom.xForIndex(5, cycles.size), centerY))
    }
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("cycle_length_selected_summary")
      .assertTextContains("Cycle 6", substring = true)
  }

  // ---------------------------------------------------------------------------
  // A11y-3: Touch targets (>=48dp) & TalkBack semantics (Picker, Calendar, Charts)
  // ---------------------------------------------------------------------------

  @Test(timeout = 30_000)
  fun `a11y3 cycleDatePickerDialog day cells meet 48dp height and expose date selection semantics`() {
    var picked: CycleDate? = null
    composeRule.setContent {
      BloomCycleTheme {
        CycleDatePickerDialog(
          title = "Pick Date",
          initialDate = CycleDate(2026, 10, 15),
          minYear = 2020,
          maxYear = 2026,
          onDismiss = {},
          onDateSelected = { picked = it }
        )
      }
    }
    composeRule.waitForIdle()

    val day15 = composeRule.onNodeWithTag("date_picker_day_15")
    day15.assertHeightIsAtLeast(48.dp)
    day15.assertIsSelected()
    day15.assertContentDescriptionContains("Oct 15, 2026, selected", substring = false)

    val day20 = composeRule.onNodeWithTag("date_picker_day_20")
    day20.assertHeightIsAtLeast(48.dp)
    day20.assertIsNotSelected()
    day20.performClick()
    composeRule.waitForIdle()

    day20.assertIsSelected()
    composeRule.onNodeWithTag("date_picker_confirm").performClick()
    composeRule.waitForIdle()
    assertEquals(CycleDate(2026, 10, 20), picked)
  }

  @Test(timeout = 30_000)
  @Config(sdk = [36], qualifiers = "w360dp-h800dp")
  fun `a11y3 calendarScreen day cells meet 48dp height and expose accurate TalkBack descriptions`() {
    val today = CycleDate(2026, 10, 15)
    val periodDay = DailyEntry(
      date = CycleDate(2026, 10, 10),
      isPeriod = true,
      flowLevel = FlowLevel.HEAVY,
      spotting = true,
      crampScore = 3,
      notes = "Heating pad helped"
    )
    val entries = listOf(periodDay)
    val analytics = CycleAnalyticsEngine.buildAnalyticsSnapshot(
      profile = UserProfile(id = "u-maya", name = "Maya", dob = CycleDate(1996, 1, 1), defaultCycleLength = 28),
      entries = entries,
      showFertileWindow = true,
      today = today
    )

    composeRule.setContent {
      BloomCycleTheme {
        CalendarScreen(
          uiState = BloomUiState(
            isLoaded = true,
            currentDate = today,
            selectedDate = CycleDate(2026, 10, 10),
            entries = entries,
            entriesByDate = entries.associateBy { it.date },
            analytics = analytics
          ),
          onSelectDate = {},
          onEditSelectedDay = {}
        )
      }
    }
    composeRule.waitForIdle()

    // Logged period day cell: >= 48dp height, selected, rich accurate description
    val loggedNode = composeRule.onNodeWithTag("cal_day_2026-10-10")
    loggedNode.assertHeightIsAtLeast(48.dp)
    loggedNode.assertIsSelected()
    val loggedDesc = loggedNode.fetchSemanticsNode().config[SemanticsProperties.ContentDescription].joinToString(" ")
    assertTrue("Expected date in '$loggedDesc'", loggedDesc.contains("Oct 10, 2026"))
    assertTrue("Expected Selected in '$loggedDesc'", loggedDesc.contains("Selected"))
    assertTrue("Expected Period heavy flow in '$loggedDesc'", loggedDesc.contains("Period, heavy flow"))
    assertTrue("Expected Spotting in '$loggedDesc'", loggedDesc.contains("Spotting"))
    assertTrue("Expected Cramps 3 out of 5 in '$loggedDesc'", loggedDesc.contains("Cramps 3 out of 5"))
    assertTrue("Expected Has note in '$loggedDesc'", loggedDesc.contains("Has note"))

    // Plain unlogged day before period: >= 48dp height, NOT selected, omits absent fields
    val plainNode = composeRule.onNodeWithTag("cal_day_2026-10-05")
    plainNode.assertHeightIsAtLeast(48.dp)
    plainNode.assertIsNotSelected()
    val plainDesc = plainNode.fetchSemanticsNode().config[SemanticsProperties.ContentDescription].joinToString(" ")
    assertEquals("Oct 5, 2026", plainDesc)
    assertFalse(plainDesc.contains("Period"))
    assertFalse(plainDesc.contains("Spotting"))
    assertFalse(plainDesc.contains("Cramps"))
    assertFalse(plainDesc.contains("Has note"))
  }

  @Test(timeout = 30_000)
  fun `a11y3 charts expose data driven TalkBack summaries and custom accessibility actions`() {
    val cycles = listOf(
      DerivedCycle(1, CycleDate(2026, 7, 1), CycleDate(2026, 7, 5), 5, 28, 2.0f, 3, 2, "Calm", 30),
      DerivedCycle(2, CycleDate(2026, 7, 29), CycleDate(2026, 8, 2), 5, 30, 2.5f, 4, 3, "Tired", 30)
    )
    val crampByDay = listOf(1 to 2.0f, 2 to 4.5f, 3 to 1.5f)

    composeRule.setContent {
      BloomCycleTheme {
        Column {
          CycleLengthTrendChart(cycles = cycles, averageLength = 29.0f)
          CrampByCycleDayChart(crampByDay = crampByDay)
        }
      }
    }
    composeRule.waitForIdle()

    // CycleLengthTrendChart semantics + "Previous cycle" custom action
    val trendNode = composeRule.onNodeWithTag("cycle_length_trend_chart").fetchSemanticsNode()
    val trendDesc = trendNode.config[SemanticsProperties.ContentDescription].joinToString(" ")
    assertTrue(trendDesc.contains("2 completed cycles"))
    assertTrue(trendDesc.contains("Range 28 to 30 days"))
    assertTrue(trendDesc.contains("Cycle 2"))

    val prevCycleAction = trendNode.config[SemanticsActions.CustomActions]
      .firstOrNull { it.label == "Previous cycle" }
    assertNotNull("Expected 'Previous cycle' accessibility action", prevCycleAction)
    composeRule.runOnIdle { assertTrue(prevCycleAction!!.action()) }
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("cycle_length_selected_summary")
      .assertTextContains("Cycle 1", substring = true)

    // CrampByCycleDayChart semantics (initially selects peak Day 2) + "Next cycle day" custom action
    val crampNode = composeRule.onNodeWithTag("cramp_by_cycle_day_chart").fetchSemanticsNode()
    val crampDesc = crampNode.config[SemanticsProperties.ContentDescription].joinToString(" ")
    assertTrue(crampDesc.contains("Peak average cramp is 4.5 out of 5 on Cycle Day 2"))

    val nextDayAction = crampNode.config[SemanticsActions.CustomActions]
      .firstOrNull { it.label == "Next cycle day" }
    assertNotNull("Expected 'Next cycle day' accessibility action", nextDayAction)
    composeRule.runOnIdle { assertTrue(nextDayAction!!.action()) }
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("cramp_selected_summary")
      .assertTextContains("Cycle Day 3", substring = true)
  }
}
