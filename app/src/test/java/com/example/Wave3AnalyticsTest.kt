package com.example

import com.example.data.excel.ExcelXlsxEngine
import com.example.domain.analytics.CycleAnalyticsEngine
import com.example.domain.model.ActivityLevel
import com.example.domain.model.AnalyticsWindow
import com.example.domain.model.CyclePhase
import com.example.domain.model.DailyEntry
import com.example.domain.model.DefaultCatalog
import com.example.domain.model.FlowLevel
import com.example.domain.model.MoodSwingLevel
import com.example.domain.model.UserProfile
import com.example.util.CycleDate
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Wave3AnalyticsTest {

  private val standardProfile = UserProfile(
    id = "u-wave3",
    name = "Maya",
    dob = CycleDate(1996, 5, 10),
    defaultCycleLength = 28
  )

  // -------------------------------------------------------------------------
  // Cycle-1: Long-cycle history truncation
  // -------------------------------------------------------------------------

  @Test
  fun `Cycle-1 preserves Day 42 symptoms cramps and age-trend attribution in active long cycle`() {
    val start = CycleDate(2026, 1, 1)
    val entries = buildList {
      // Period on Days 1..5
      for (d in 0..4) {
        add(
          DailyEntry(
            date = start.plusDays(d),
            isPeriod = true,
            flowLevel = FlowLevel.MEDIUM,
            crampScore = if (d == 0) 2 else 1
          )
        )
      }
      // Day 42 (offset 41): symptom & cramp well beyond old endDate + 35 (Day 40) and Day 32 cramp cutoff
      add(
        DailyEntry(
          date = start.plusDays(41),
          isPeriod = false,
          crampScore = 3,
          symptoms = listOf("Migraine"),
          moods = listOf("Tired")
        )
      )
    }

    val snapshot = CycleAnalyticsEngine.buildAnalyticsSnapshot(
      profile = standardProfile,
      entries = entries,
      showFertileWindow = true,
      today = start.plusDays(42) // Day 43
    )

    // No invented period start; single active cycle
    assertEquals(1, snapshot.totalCyclesCount)
    assertEquals(1, snapshot.cycles.size)
    assertNull(snapshot.cycles.single().cycleLengthDays)
    assertEquals(43, snapshot.currentCycleDay)

    // Active cycle includes Day 42 symptom and cramp
    val activeCycle = snapshot.cycles.single()
    assertTrue("Expected Day 42 Migraine in active cycle", "Migraine" in activeCycle.associatedSymptoms)
    assertEquals(1, activeCycle.symptomCounts["Migraine"])
    assertEquals(3, activeCycle.maxCrampScore)

    // computeSymptomStats uses consistent unbounded active-cycle boundary
    val migraineStat = snapshot.symptomFrequencies.firstOrNull { it.symptom == "Migraine" }
    assertNotNull(migraineStat)
    assertEquals(1, migraineStat?.totalLogs)
    assertEquals(1, migraineStat?.cycleCount)

    // computeCrampByCycleDay does not drop Day 42 (Day-32 cutoff removed)
    val day42Cramp = snapshot.crampByCycleDay.firstOrNull { it.first == 42 }
    assertNotNull("Expected Day 42 cramp in crampByCycleDay", day42Cramp)
    assertEquals(3.0f, day42Cramp!!.second, 0.001f)

    // computeAgeTrends uses consistent cycle boundary and captures Day 42 symptom
    assertEquals(1, snapshot.ageTrends.size)
    assertEquals("Migraine", snapshot.ageTrends.single().topSymptom)
  }

  // -------------------------------------------------------------------------
  // Cycle-2: Isolated mid-cycle bleeding vs overrides and legitimate short cycles
  // -------------------------------------------------------------------------

  @Test
  fun `Cycle-2 ignores single isolated mid-cycle bleeding on Day 9 without splitting cycle`() {
    val cycle1Start = CycleDate(2026, 1, 1)
    val entries = buildList {
      // Genuine period Days 1..4
      for (d in 0..3) {
        add(DailyEntry(date = cycle1Start.plusDays(d), isPeriod = true, flowLevel = FlowLevel.MEDIUM))
      }
      // Single isolated bleeding entry on Day 9 with no override
      add(
        DailyEntry(
          date = cycle1Start.plusDays(8),
          isPeriod = true,
          flowLevel = FlowLevel.LIGHT,
          crampScore = 2,
          symptoms = listOf("Bloating")
        )
      )
      // Genuine period starting Day 29 (Jan 29..Feb 1)
      val cycle2Start = cycle1Start.plusDays(28)
      for (d in 0..3) {
        add(DailyEntry(date = cycle2Start.plusDays(d), isPeriod = true, flowLevel = FlowLevel.HEAVY))
      }
    }

    val cycles = CycleAnalyticsEngine.deriveCycles(entries, standardProfile)
    assertEquals("Isolated Day 9 bleeding must not split into 3 cycles", 2, cycles.size)
    assertEquals(cycle1Start, cycles[0].startDate)
    assertEquals(cycle1Start.plusDays(3), cycles[0].endDate)
    assertEquals(4, cycles[0].periodDurationDays)
    assertEquals(28, cycles[0].cycleLengthDays)
    assertTrue("Day 9 symptom must remain attributed to Cycle 1", "Bloating" in cycles[0].associatedSymptoms)
    assertEquals(2, cycles[0].maxCrampScore)

    assertEquals(cycle1Start.plusDays(28), cycles[1].startDate)
    assertEquals(4, cycles[1].periodDurationDays)
    assertNull(cycles[1].cycleLengthDays)

    // On Day 9 itself, active cycle day must not reset to 1 and must not report Period Day 9
    val midCycleSnapshot = CycleAnalyticsEngine.buildAnalyticsSnapshot(
      profile = standardProfile,
      entries = entries.filter { it.date <= cycle1Start.plusDays(8) },
      showFertileWindow = false,
      today = cycle1Start.plusDays(8)
    )
    assertEquals(9, midCycleSnapshot.currentCycleDay)
    assertNull(midCycleSnapshot.currentPeriodDay)
  }

  @Test
  fun `Cycle-2 preserves explicit period-start overrides and legitimate multi-day short cycles`() {
    val start = CycleDate(2026, 1, 1)

    // Case A: explicit isPeriodStartOverride on Day 9 starts a new cycle as requested by user
    val overrideEntries = buildList {
      for (d in 0..3) {
        add(DailyEntry(date = start.plusDays(d), isPeriod = true, flowLevel = FlowLevel.MEDIUM))
      }
      add(
        DailyEntry(
          date = start.plusDays(8),
          isPeriod = true,
          flowLevel = FlowLevel.LIGHT,
          isPeriodStartOverride = true
        )
      )
      for (d in 0..3) {
        add(DailyEntry(date = start.plusDays(28 + d), isPeriod = true, flowLevel = FlowLevel.MEDIUM))
      }
    }
    val overrideCycles = CycleAnalyticsEngine.deriveCycles(overrideEntries, standardProfile)
    assertEquals(3, overrideCycles.size)
    assertEquals(start, overrideCycles[0].startDate)
    assertEquals(start.plusDays(8), overrideCycles[1].startDate)
    assertEquals(start.plusDays(28), overrideCycles[2].startDate)

    // Case B: genuine multi-day short cycle (14 days apart, 3 days of bleeding, no override)
    val shortCycleEntries = buildList {
      for (d in 0..3) {
        add(DailyEntry(date = start.plusDays(d), isPeriod = true, flowLevel = FlowLevel.MEDIUM))
      }
      for (d in 0..2) {
        add(DailyEntry(date = start.plusDays(14 + d), isPeriod = true, flowLevel = FlowLevel.MEDIUM))
      }
    }
    val shortCycles = CycleAnalyticsEngine.deriveCycles(shortCycleEntries, standardProfile)
    assertEquals(2, shortCycles.size)
    assertEquals(14, shortCycles[0].cycleLengthDays)
    assertEquals(3, shortCycles[1].periodDurationDays)

    // Case C: single-day period at normal cycle spacing (28 days apart) is preserved
    val spacedSingleDay = buildList {
      for (d in 0..3) {
        add(DailyEntry(date = start.plusDays(d), isPeriod = true, flowLevel = FlowLevel.MEDIUM))
      }
      add(DailyEntry(date = start.plusDays(28), isPeriod = true, flowLevel = FlowLevel.LIGHT))
    }
    val spacedCycles = CycleAnalyticsEngine.deriveCycles(spacedSingleDay, standardProfile)
    assertEquals(2, spacedCycles.size)
    assertEquals(28, spacedCycles[0].cycleLengthDays)
  }

  // -------------------------------------------------------------------------
  // Pred-1: Overdue period prediction (no auto-advancing loop)
  // -------------------------------------------------------------------------

  @Test
  fun `Pred-1 reports explicit overdue state instead of projecting a future cycle 45 days after start`() {
    // 3 completed 28-day cycles + active cycle starting 2026-03-26
    val starts = listOf(
      CycleDate(2026, 1, 1),
      CycleDate(2026, 1, 29),
      CycleDate(2026, 2, 26),
      CycleDate(2026, 3, 26)
    )
    val entries = buildPeriodEntries(starts, periodDuration = 5)
    val today = CycleDate(2026, 3, 26).plusDays(45) // 45 days elapsed (Cycle Day 46), 17 days overdue on 28d avg

    val snapshot = CycleAnalyticsEngine.buildAnalyticsSnapshot(
      profile = standardProfile,
      entries = entries,
      showFertileWindow = true,
      today = today
    )

    val pred = snapshot.prediction
    assertNotNull(pred)
    assertEquals(CycleDate(2026, 3, 26).plusDays(28), pred!!.nextPeriodStart)
    assertTrue("Expected prediction to be marked overdue", pred.isOverdue)
    assertEquals(17, pred.daysOverdue)
    assertEquals(-17, pred.daysUntilNextPeriod)
    assertEquals(46, snapshot.currentCycleDay)
    assertTrue(
      "Expected confidenceNote to communicate uncertainty and passed estimate",
      pred.confidenceNote.contains("17 day(s) ago") &&
        pred.confidenceNote.contains("not medical certainty", ignoreCase = true)
    )
  }

  // -------------------------------------------------------------------------
  // Pred-2: Cycle-phase boundary derived from estimated cycle length
  // -------------------------------------------------------------------------

  @Test
  fun `Pred-2 classifies Day 15 consistently across 36-day and 24-day cycles regardless of fertile window toggle`() {
    // 36-day cycle history (period 5d): est. ovulation = Day 23, fertile window = Days 18..24
    val starts36 = listOf(
      CycleDate(2026, 1, 1),
      CycleDate(2026, 2, 6),
      CycleDate(2026, 3, 14),
      CycleDate(2026, 4, 19)
    )
    val entries36 = buildPeriodEntries(starts36, periodDuration = 5)
    val day15Of36 = starts36.last().plusDays(14) // Day 15

    val snap36ShowFertile = CycleAnalyticsEngine.buildAnalyticsSnapshot(
      profile = standardProfile.copy(defaultCycleLength = 36),
      entries = entries36,
      showFertileWindow = true,
      today = day15Of36
    )
    val snap36HideFertile = CycleAnalyticsEngine.buildAnalyticsSnapshot(
      profile = standardProfile.copy(defaultCycleLength = 36),
      entries = entries36,
      showFertileWindow = false,
      today = day15Of36
    )

    assertEquals(15, snap36ShowFertile.currentCycleDay)
    assertEquals(CyclePhase.FOLLICULAR, snap36ShowFertile.currentPhase)
    assertEquals(CyclePhase.FOLLICULAR, snap36HideFertile.currentPhase)
    assertNotNull(snap36ShowFertile.prediction?.fertileWindowStart)
    assertNull("Hiding fertile window must keep fertile dates null without mutating preference", snap36HideFertile.prediction?.fertileWindowStart)

    // Day 26 of 36-day cycle is LUTEAL in both modes
    val day26Of36 = starts36.last().plusDays(25)
    assertEquals(
      CyclePhase.LUTEAL,
      CycleAnalyticsEngine.buildAnalyticsSnapshot(standardProfile, entries36, true, day26Of36).currentPhase
    )
    assertEquals(
      CyclePhase.LUTEAL,
      CycleAnalyticsEngine.buildAnalyticsSnapshot(standardProfile, entries36, false, day26Of36).currentPhase
    )

    // 24-day cycle history (period 5d): est. ovulation = Day 11, fertile window = Days 6..12 -> Day 15 is LUTEAL
    val starts24 = listOf(
      CycleDate(2026, 1, 1),
      CycleDate(2026, 1, 25),
      CycleDate(2026, 2, 18),
      CycleDate(2026, 3, 14)
    )
    val entries24 = buildPeriodEntries(starts24, periodDuration = 5)
    val day15Of24 = starts24.last().plusDays(14)

    assertEquals(
      CyclePhase.LUTEAL,
      CycleAnalyticsEngine.buildAnalyticsSnapshot(standardProfile, entries24, true, day15Of24).currentPhase
    )
    assertEquals(
      CyclePhase.LUTEAL,
      CycleAnalyticsEngine.buildAnalyticsSnapshot(standardProfile, entries24, false, day15Of24).currentPhase
    )
  }

  // -------------------------------------------------------------------------
  // Analytics-1: LAST_6 and LAST_12 window consistency
  // -------------------------------------------------------------------------

  @Test
  fun `Analytics-1 uses consistent selected window denominator for LAST_6 and LAST_12 Peak Cramp Timing`() {
    // Build 14 consecutive 28-day cycles where Day 1 always has peak crampScore = 4
    val base = CycleDate(2025, 1, 1)
    val allEntries14 = buildList {
      for (c in 0 until 14) {
        val cStart = base.plusDays(c * 28)
        for (d in 0..3) {
          add(
            DailyEntry(
              date = cStart.plusDays(d),
              isPeriod = true,
              flowLevel = FlowLevel.MEDIUM,
              crampScore = if (d == 0) 4 else 1
            )
          )
        }
      }
    }

    // Verify 8-cycle subset under LAST_6 reports 6 of 6 (not 6 of 8)
    val cutoff8 = base.plusDays(8 * 28)
    val entries8 = allEntries14.filter { it.date < cutoff8 }
    val snapLast6 = CycleAnalyticsEngine.buildAnalyticsSnapshot(
      profile = standardProfile,
      entries = entries8,
      showFertileWindow = false,
      today = base.plusDays(7 * 28 + 10),
      window = AnalyticsWindow.LAST_6
    )

    assertEquals(AnalyticsWindow.LAST_6, snapLast6.selectedWindow)
    assertEquals(8, snapLast6.totalCyclesCount)
    assertEquals(6, snapLast6.windowedCyclesCount)
    val peak6 = snapLast6.personalInsights.firstOrNull { it.title == "Peak Cramp Timing" }
    assertNotNull(peak6)
    assertTrue(
      "Expected '6 of 6 cycle(s)' under LAST_6, got: ${peak6!!.statement}",
      peak6.statement.contains("6 of 6 cycle(s)")
    )

    // Verify 14-cycle history under LAST_12 reports 12 of 12 (not 12 of 14)
    val snapLast12 = CycleAnalyticsEngine.buildAnalyticsSnapshot(
      profile = standardProfile,
      entries = allEntries14,
      showFertileWindow = false,
      today = base.plusDays(13 * 28 + 10),
      window = AnalyticsWindow.LAST_12
    )

    assertEquals(AnalyticsWindow.LAST_12, snapLast12.selectedWindow)
    assertEquals(14, snapLast12.totalCyclesCount)
    assertEquals(12, snapLast12.windowedCyclesCount)
    val peak12 = snapLast12.personalInsights.firstOrNull { it.title == "Peak Cramp Timing" }
    assertNotNull(peak12)
    assertTrue(
      "Expected '12 of 12 cycle(s)' under LAST_12, got: ${peak12!!.statement}",
      peak12.statement.contains("12 of 12 cycle(s)")
    )
  }

  // -------------------------------------------------------------------------
  // Analytics-2: Missing activity vs explicit rest days & custom negative moods
  // -------------------------------------------------------------------------

  @Test
  fun `Analytics-2 does not treat unlogged activity as rest days but preserves explicit rest comparisons`() {
    val start = CycleDate(2026, 6, 1)

    // 3 active days + 3 days where activity was NOT logged at all (ActivityLevel.NONE, exerciseMinutes = null)
    val omittedActivityEntries = listOf(
      DailyEntry(date = start, symptoms = listOf("Bloating"), activityLevel = ActivityLevel.MODERATE),
      DailyEntry(date = start.plusDays(1), symptoms = emptyList(), activityLevel = ActivityLevel.HIGH),
      DailyEntry(date = start.plusDays(2), symptoms = emptyList(), activityLevel = ActivityLevel.LIGHT),
      DailyEntry(date = start.plusDays(3), symptoms = listOf("Headache", "Fatigue"), crampScore = 3, activityLevel = ActivityLevel.NONE, exerciseMinutes = null),
      DailyEntry(date = start.plusDays(4), symptoms = listOf("Headache", "Nausea"), crampScore = 4, activityLevel = ActivityLevel.NONE, exerciseMinutes = null),
      DailyEntry(date = start.plusDays(5), symptoms = listOf("Back pain"), crampScore = 3, activityLevel = ActivityLevel.NONE, exerciseMinutes = null)
    )

    val omittedSnapshot = CycleAnalyticsEngine.buildAnalyticsSnapshot(
      profile = standardProfile,
      entries = omittedActivityEntries,
      showFertileWindow = false,
      today = start.plusDays(6)
    )
    assertFalse(
      "Entries with unlogged activity must NOT be classified as rest days",
      omittedSnapshot.crossFactorInsights.any { it.title == "Physical Activity vs. Symptoms" }
    )

    // Now log explicit rest/inactivity (ActivityLevel.REST or exerciseMinutes = 0) on those 3 days
    val explicitRestEntries = listOf(
      DailyEntry(date = start, symptoms = emptyList(), crampScore = 0, activityLevel = ActivityLevel.MODERATE),
      DailyEntry(date = start.plusDays(1), symptoms = emptyList(), crampScore = 0, activityLevel = ActivityLevel.HIGH),
      DailyEntry(date = start.plusDays(2), symptoms = listOf("Bloating"), crampScore = 1, activityLevel = ActivityLevel.LIGHT),
      DailyEntry(date = start.plusDays(3), symptoms = listOf("Headache", "Fatigue"), crampScore = 3, activityLevel = ActivityLevel.REST),
      DailyEntry(date = start.plusDays(4), symptoms = listOf("Headache", "Nausea"), crampScore = 4, activityLevel = ActivityLevel.REST),
      DailyEntry(date = start.plusDays(5), symptoms = listOf("Back pain"), crampScore = 3, activityLevel = ActivityLevel.NONE, exerciseMinutes = 0)
    )

    val explicitSnapshot = CycleAnalyticsEngine.buildAnalyticsSnapshot(
      profile = standardProfile,
      entries = explicitRestEntries,
      showFertileWindow = false,
      today = start.plusDays(6)
    )
    val activityInsight = explicitSnapshot.crossFactorInsights.firstOrNull { it.title == "Physical Activity vs. Symptoms" }
    assertNotNull("Explicit rest days + active days must produce a valid comparison", activityInsight)
    assertEquals(6, activityInsight?.sampleDays)
  }

  @Test
  fun `Analytics-2 includes custom negative moods in Stress vs Mood evaluation`() {
    assertTrue(DefaultCatalog.isNegativeMood("Overwhelmed"))
    assertTrue(DefaultCatalog.isNegativeMood("Low, drained"))
    assertTrue(DefaultCatalog.isNegativeMood("Frustrated"))
    assertFalse(DefaultCatalog.isNegativeMood("Happy"))
    assertFalse(DefaultCatalog.isNegativeMood("Calm, focused"))
    assertFalse(DefaultCatalog.isNegativeMood("Not sad"))

    val start = CycleDate(2026, 7, 1)
    val entries = listOf(
      // High-stress days with ONLY custom negative moods (not in DefaultCatalog.negativeMoods) and no mood swings
      DailyEntry(date = start, stressLevel = 4, moods = listOf("Overwhelmed"), moodSwingLevel = MoodSwingLevel.NONE),
      DailyEntry(date = start.plusDays(1), stressLevel = 5, moods = listOf("Low, drained"), moodSwingLevel = MoodSwingLevel.NONE),
      DailyEntry(date = start.plusDays(2), stressLevel = 3, moods = listOf("Frustrated"), moodSwingLevel = MoodSwingLevel.NONE),
      // Low-stress days with positive/neutral moods
      DailyEntry(date = start.plusDays(3), stressLevel = 1, moods = listOf("Calm, focused"), moodSwingLevel = MoodSwingLevel.NONE),
      DailyEntry(date = start.plusDays(4), stressLevel = 1, moods = listOf("Happy"), moodSwingLevel = MoodSwingLevel.NONE),
      DailyEntry(date = start.plusDays(5), stressLevel = 2, moods = listOf("Peaceful"), moodSwingLevel = MoodSwingLevel.NONE)
    )

    val snapshot = CycleAnalyticsEngine.buildAnalyticsSnapshot(
      profile = standardProfile,
      entries = entries,
      showFertileWindow = false,
      today = start.plusDays(6)
    )

    val stressInsight = snapshot.crossFactorInsights.firstOrNull { it.title == "Stress vs. Mood Patterns" }
    assertNotNull(stressInsight)
    assertEquals("Higher stress: 100% mood shifts", stressInsight?.comparisonMetricA)
    assertEquals("Lower stress: 0% mood shifts", stressInsight?.comparisonMetricB)
  }

  // -------------------------------------------------------------------------
  // Edge-1: Missing profile / DOB and malformed imported DOB
  // -------------------------------------------------------------------------

  @Test
  fun `Edge-1 excludes age trends without fabricating age 25 when profile or DOB is missing`() {
    val starts = listOf(
      CycleDate(2026, 1, 1),
      CycleDate(2026, 1, 29),
      CycleDate(2026, 2, 26)
    )
    val entries = buildPeriodEntries(starts, periodDuration = 4).mapIndexed { idx, entry ->
      if (idx == 0) entry.copy(symptoms = listOf("Headache"), moods = listOf("Calm"), crampScore = 3)
      else entry
    }

    // Null profile
    val noProfileSnapshot = CycleAnalyticsEngine.buildAnalyticsSnapshot(
      profile = null,
      entries = entries,
      showFertileWindow = true,
      today = CycleDate(2026, 3, 5)
    )
    assertTrue("Age trends must be empty when profile is null", noProfileSnapshot.ageTrends.isEmpty())
    assertTrue("No cycle may have a fabricated age 25", noProfileSnapshot.cycles.all { it.userAgeAtStart == null })
    // All other analytics remain intact
    assertEquals(3, noProfileSnapshot.totalCyclesCount)
    assertEquals(28.0f, noProfileSnapshot.averageCycleLength!!, 0.001f)
    assertNotNull(noProfileSnapshot.prediction)
    assertTrue(noProfileSnapshot.symptomFrequencies.isNotEmpty())

    // Profile with null DOB
    val noDobProfile = UserProfile(id = "u-nodob", name = "Alex", dob = null, defaultCycleLength = 28)
    val noDobSnapshot = CycleAnalyticsEngine.buildAnalyticsSnapshot(
      profile = noDobProfile,
      entries = entries,
      showFertileWindow = false,
      today = CycleDate(2026, 3, 5)
    )
    assertTrue(noDobSnapshot.ageTrends.isEmpty())
    assertNull(noDobProfile.ageOn(CycleDate(2026, 3, 5)))
    assertEquals(3, noDobSnapshot.totalCyclesCount)
  }

  @Test
  fun `Edge-1 malformed imported DOB does not substitute 1998-01-01 and surfaces a clear warning`() {
    val workbookWithInvalidDob = buildWorkbookWithProfileDob("not-a-date")
    val parsed = ExcelXlsxEngine.parseWorkbook(ByteArrayInputStream(workbookWithInvalidDob))

    assertNotNull(parsed.profile)
    assertEquals("Nora", parsed.profile?.name)
    assertNull("Malformed DOB must remain null rather than substituting 1998-01-01", parsed.profile?.dob)
    assertTrue(
      "Expected transparent warning for invalid imported DOB",
      parsed.warnings.any { it.contains("not-a-date") && it.contains("invalid", ignoreCase = true) }
    )

    // Future DOB is also rejected cleanly without fabricating a fallback date
    val workbookWithFutureDob = buildWorkbookWithProfileDob("2099-12-31")
    val parsedFuture = ExcelXlsxEngine.parseWorkbook(ByteArrayInputStream(workbookWithFutureDob))
    assertNull(parsedFuture.profile?.dob)
    assertTrue(parsedFuture.warnings.any { it.contains("2099-12-31") })

    // Round-trip export/import of a profile with null DOB keeps dob null without spurious warnings
    val nullDobProfile = UserProfile(id = "u-blank", name = "Sia", dob = null, defaultCycleLength = 29)
    val entries = listOf(DailyEntry(date = CycleDate(2026, 5, 1), isPeriod = true, flowLevel = FlowLevel.MEDIUM))
    val snapshot = CycleAnalyticsEngine.buildAnalyticsSnapshot(nullDobProfile, entries, false, CycleDate(2026, 5, 3))
    val out = ByteArrayOutputStream()
    ExcelXlsxEngine.exportWorkbook(out, nullDobProfile, entries, snapshot)
    val roundTripped = ExcelXlsxEngine.parseWorkbook(ByteArrayInputStream(out.toByteArray()))
    assertNull(roundTripped.profile?.dob)
    assertTrue(roundTripped.warnings.isEmpty())
  }

  // -------------------------------------------------------------------------
  // Helpers
  // -------------------------------------------------------------------------

  private fun buildPeriodEntries(starts: List<CycleDate>, periodDuration: Int): List<DailyEntry> =
    starts.flatMap { start ->
      (0 until periodDuration).map { d ->
        DailyEntry(
          date = start.plusDays(d),
          isPeriod = true,
          flowLevel = FlowLevel.MEDIUM
        )
      }
    }

  private fun buildWorkbookWithProfileDob(rawDob: String): ByteArray {
    val workbookXml = """
      <?xml version="1.0" encoding="UTF-8"?>
      <workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
        <sheets>
          <sheet name="Daily_Entries" sheetId="1" r:id="rId1"/>
          <sheet name="Profile" sheetId="2" r:id="rId2"/>
        </sheets>
      </workbook>
    """.trimIndent().toByteArray()

    val relsXml = """
      <?xml version="1.0" encoding="UTF-8"?>
      <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
        <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
        <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet2.xml"/>
      </Relationships>
    """.trimIndent().toByteArray()

    val dailySheetXml = """
      <?xml version="1.0" encoding="UTF-8"?>
      <worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
        <sheetData>
          <row r="1">
            <c r="A1" t="inlineStr"><is><t>Date</t></is></c>
            <c r="B1" t="inlineStr"><is><t>IsPeriod</t></is></c>
          </row>
          <row r="2">
            <c r="A2" t="inlineStr"><is><t>2026-04-01</t></is></c>
            <c r="B2" t="inlineStr"><is><t>YES</t></is></c>
          </row>
        </sheetData>
      </worksheet>
    """.trimIndent().toByteArray()

    val profileSheetXml = """
      <?xml version="1.0" encoding="UTF-8"?>
      <worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
        <sheetData>
          <row r="1">
            <c r="A1" t="inlineStr"><is><t>Field</t></is></c>
            <c r="B1" t="inlineStr"><is><t>Value</t></is></c>
          </row>
          <row r="2">
            <c r="A2" t="inlineStr"><is><t>Name</t></is></c>
            <c r="B2" t="inlineStr"><is><t>Nora</t></is></c>
          </row>
          <row r="3">
            <c r="A3" t="inlineStr"><is><t>DateOfBirth</t></is></c>
            <c r="B3" t="inlineStr"><is><t>$rawDob</t></is></c>
          </row>
        </sheetData>
      </worksheet>
    """.trimIndent().toByteArray()

    val out = ByteArrayOutputStream()
    ZipOutputStream(out).use { zip ->
      mapOf(
        "xl/workbook.xml" to workbookXml,
        "xl/_rels/workbook.xml.rels" to relsXml,
        "xl/worksheets/sheet1.xml" to dailySheetXml,
        "xl/worksheets/sheet2.xml" to profileSheetXml
      ).forEach { (name, bytes) ->
        zip.putNextEntry(ZipEntry(name))
        zip.write(bytes)
        zip.closeEntry()
      }
    }
    return out.toByteArray()
  }
}
