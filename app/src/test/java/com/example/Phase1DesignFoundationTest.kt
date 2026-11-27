package com.example

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.sp
import androidx.test.core.app.ApplicationProvider
import com.example.domain.model.AnalyticsSnapshot
import com.example.domain.model.CyclePhase
import com.example.domain.model.DerivedCycle
import com.example.ui.components.BloomBottomNavigationBar
import com.example.ui.components.BloomBrandHeader
import com.example.ui.components.BloomCycleRingProgress
import com.example.ui.components.BloomPhaseBadge
import com.example.ui.components.BloomPrimaryGradientButton
import com.example.ui.components.BloomSegmentedControl
import com.example.ui.components.BloomSelectableChip
import com.example.ui.components.BotanicalMotif
import com.example.ui.navigation.BottomNavDestination
import com.example.ui.navigation.CycleDetailsRoute
import com.example.ui.navigation.DailyLogRoute
import com.example.ui.navigation.ProfileRoute
import com.example.ui.navigation.RemindersRoute
import com.example.ui.screens.CycleHistoryShellScreen
import com.example.ui.theme.BloomCycleTheme
import com.example.ui.theme.DefaultBloomTypographyTokens
import com.example.ui.theme.LightBloomExtendedColors
import com.example.ui.theme.PhaseFollicular
import com.example.ui.theme.PhaseLuteal
import com.example.ui.theme.PhaseMenstrual
import com.example.ui.theme.PhaseOvulation
import com.example.ui.theme.SakuraPrimary
import com.example.ui.theme.SakuraRootBackground
import com.example.ui.theme.SakuraSecondary
import com.example.ui.theme.SakuraTertiary
import com.example.ui.viewmodel.BloomUiState
import com.example.util.CycleDate
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class Phase1DesignFoundationTest {

  @get:Rule
  val composeRule = createComposeRule()

  @Test
  fun `soft sakura color tokens match Colour DESIGN specification`() {
    assertEquals(Color(0xFFD65A7F), SakuraPrimary)
    assertEquals(Color(0xFF763349), SakuraSecondary)
    assertEquals(Color(0xFFF28C9F), SakuraTertiary)
    assertEquals(Color(0xFFFFF5F7), SakuraRootBackground)
    assertEquals(Color(0xFFE86988), PhaseMenstrual)
    assertEquals(Color(0xFF8EB897), PhaseFollicular)
    assertEquals(Color(0xFFA384C6), PhaseOvulation)
    assertEquals(Color(0xFFF0A679), PhaseLuteal)

    assertEquals(SakuraRootBackground, LightBloomExtendedColors.rootBackground)
    assertEquals(SakuraPrimary, LightBloomExtendedColors.primaryAccent)
    assertEquals(SakuraSecondary, LightBloomExtendedColors.secondaryBrand)
    assertEquals(SakuraTertiary, LightBloomExtendedColors.tertiaryAccent)
  }

  @Test
  fun `font resources botanical drawables and SIL OFL licenses are bundled`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val res = context.resources

    assertNotEquals(0, R.font.playfair_display)
    assertNotEquals(0, R.font.plus_jakarta_sans)
    assertEquals(2.20.sp, DefaultBloomTypographyTokens.brandSub.letterSpacing)

    assertNotEquals(0, R.drawable.ic_bloom_sakura_mark)
    BotanicalMotif.entries.forEach { motif ->
      assertNotEquals("Missing drawable for ${motif.name}", 0, motif.drawableRes)
      assertNotEquals("", res.getResourceEntryName(motif.drawableRes))
    }

    val licenseText = context.assets.open("FONT_LICENSES.txt").bufferedReader().use { it.readText() }
    assertTrue("License must attribute Playfair Display", licenseText.contains("Playfair Display"))
    assertTrue("License must attribute Plus Jakarta Sans", licenseText.contains("Plus Jakarta Sans"))
    assertTrue("License must include SIL OFL 1.1", licenseText.contains("SIL OPEN FONT LICENSE Version 1.1"))
  }

  @Test
  fun `navigation model defines exact 5 primary tabs and serializable non-tab routes`() {
    val labels = BottomNavDestination.entries.map { it.label }
    assertEquals(listOf("Home", "Calendar", "Insights", "History", "Settings"), labels)

    val dailyJson = Json.encodeToString(DailyLogRoute(dateIso = "2026-10-14", openMoreDetails = true))
    val decodedDaily = Json.decodeFromString<DailyLogRoute>(dailyJson)
    assertEquals("2026-10-14", decodedDaily.dateIso)
    assertTrue(decodedDaily.openMoreDetails)

    val detailsJson = Json.encodeToString(CycleDetailsRoute(cycleIndex = 2))
    val decodedDetails = Json.decodeFromString<CycleDetailsRoute>(detailsJson)
    assertEquals(2, decodedDetails.cycleIndex)

    assertEquals(ProfileRoute, Json.decodeFromString<ProfileRoute>(Json.encodeToString(ProfileRoute)))
    assertEquals(RemindersRoute, Json.decodeFromString<RemindersRoute>(Json.encodeToString(RemindersRoute)))
  }

  @Test(timeout = 30_000)
  fun `shared sakura components and 5-tab bottom bar render and respond to interaction`() {
    var selectedTab by mutableStateOf(BottomNavDestination.HOME)
    var buttonClicks = 0
    var chipSelected by mutableStateOf(false)
    var selectedOption by mutableStateOf("All Cycles")

    composeRule.setContent {
      BloomCycleTheme {
        Column {
          BloomBrandHeader(showSubtitle = true)
          BloomPhaseBadge(phase = CyclePhase.FOLLICULAR)
          BloomCycleRingProgress(progress = 0.5f) {
            Text("Day 14")
          }
          BloomPrimaryGradientButton(
            text = "Continue",
            onClick = { buttonClicks++ },
            modifier = Modifier.testTag("test_primary_btn")
          )
          BloomSelectableChip(
            label = "Cramps",
            selected = chipSelected,
            onClick = { chipSelected = !chipSelected },
            modifier = Modifier.testTag("test_chip")
          )
          BloomSegmentedControl(
            options = listOf("All Cycles", "Last 6"),
            selectedOption = selectedOption,
            labelFor = { it },
            onSelect = { selectedOption = it },
            testTagPrefix = "test_seg"
          )
          BloomBottomNavigationBar(
            destinations = BottomNavDestination.entries,
            isSelected = { it == selectedTab },
            onSelect = { selectedTab = it }
          )
        }
      }
    }
    composeRule.waitForIdle()

    composeRule.onNodeWithText("BloomCycle").assertIsDisplayed()
    composeRule.onNodeWithText("MENSTRUAL WELLNESS").assertIsDisplayed()
    composeRule.onNodeWithText(CyclePhase.FOLLICULAR.label).assertIsDisplayed()

    composeRule.onNodeWithTag("test_primary_btn").performClick()
    composeRule.onNodeWithTag("test_chip").performClick()
    composeRule.onNodeWithTag("test_seg_1").performClick()
    composeRule.onNodeWithTag("nav_history").performClick()
    composeRule.waitForIdle()

    assertEquals(1, buttonClicks)
    assertTrue(chipSelected)
    assertEquals("Last 6", selectedOption)
    assertEquals(BottomNavDestination.HISTORY, selectedTab)
    composeRule.onNodeWithTag("nav_history").assertIsSelected()
  }

  @Test(timeout = 30_000)
  fun `history shell screen lists derived cycles and opens cycle details`() {
    val cycle = DerivedCycle(
      cycleIndex = 1,
      startDate = CycleDate(2026, 10, 10),
      endDate = CycleDate(2026, 10, 14),
      periodDurationDays = 5,
      cycleLengthDays = 28,
      averageCrampScore = 2.0f,
      maxCrampScore = 3,
      totalSymptomLogs = 4,
      dominantMood = "Calm",
      userAgeAtStart = 28
    )
    val uiState = BloomUiState(
      isLoaded = true,
      onboardingCompleted = true,
      currentDate = CycleDate(2026, 10, 20),
      selectedDate = CycleDate(2026, 10, 20),
      analytics = AnalyticsSnapshot.Empty.copy(
        cycles = listOf(cycle),
        completedCyclesCount = 1,
        totalCyclesCount = 1,
        averageCycleLength = 28f,
        averagePeriodDuration = 5f,
        cycleVariabilityDays = 1f
      )
    )
    var openedIndex = -1

    composeRule.setContent {
      BloomCycleTheme {
        CycleHistoryShellScreen(
          uiState = uiState,
          onOpenCycleDetails = { openedIndex = it },
          onOpenDailyLog = {}
        )
      }
    }
    composeRule.waitForIdle()

    composeRule.onNodeWithText("Cycle History").assertIsDisplayed()
    composeRule.onNodeWithTag("history_cycle_row_0").performClick()
    composeRule.waitForIdle()
    assertEquals(0, openedIndex)
  }
}
