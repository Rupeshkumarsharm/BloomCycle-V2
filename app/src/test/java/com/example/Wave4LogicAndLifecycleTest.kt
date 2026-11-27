package com.example

import android.content.Context
import android.content.Intent
import android.os.Looper
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.unit.Density
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.BloomDatabase
import com.example.data.BloomRepository
import com.example.data.PastCycleRange
import com.example.data.PreferencesStore
import com.example.domain.analytics.CycleAnalyticsEngine
import com.example.domain.model.DailyEntry
import com.example.domain.model.FlowLevel
import com.example.domain.model.UserProfile
import com.example.ui.components.computeTrendChartHorizontalGeometry
import com.example.ui.theme.flowCellBackgroundColor
import com.example.ui.theme.flowCellForegroundColor
import com.example.ui.theme.heroBannerColors
import com.example.ui.viewmodel.MainViewModel
import com.example.util.CycleDate
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Wave4LogicAndLifecycleTest {

  private lateinit var context: Context
  private lateinit var db: BloomDatabase
  private lateinit var prefsStore: PreferencesStore
  private lateinit var repo: BloomRepository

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

  private fun awaitCondition(timeoutMs: Long = 5_000L, predicate: () -> Boolean) {
    val deadline = System.currentTimeMillis() + timeoutMs
    while (System.currentTimeMillis() < deadline) {
      shadowOf(Looper.getMainLooper()).idle()
      if (predicate()) return
      Thread.sleep(15)
    }
    shadowOf(Looper.getMainLooper()).idle()
    assertTrue("Timed out waiting for expected state", predicate())
  }

  // ---------------------------------------------------------------------------
  // Arch-2: Midnight rollover & lifecycle date refresh
  // ---------------------------------------------------------------------------

  @Test
  fun `arch2 refreshCurrentDate updates currentDate selectedDate and analytics across midnight without db writes`() {
    val simulatedToday = AtomicReference(CycleDate(2026, 10, 10))
    runBlocking {
      repo.completeOnboarding(
        profile = UserProfile(id = "u-ava", name = "Ava", dob = CycleDate(1996, 5, 10), defaultCycleLength = 28),
        pastCycles = listOf(PastCycleRange(CycleDate(2026, 10, 1), CycleDate(2026, 10, 5))),
        optionalPin = null
      )
    }

    val vm = MainViewModel(
      repository = repo,
      currentDateProvider = { simulatedToday.get() }
    )

    val collector = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined).launch {
      vm.uiState.collect {}
    }

    try {
      awaitCondition { vm.uiState.value.isLoaded && vm.uiState.value.analytics.currentCycleDay == 10 }
      assertEquals(CycleDate(2026, 10, 10), vm.uiState.value.currentDate)
      assertEquals(CycleDate(2026, 10, 10), vm.uiState.value.selectedDate)
      assertEquals(10, vm.uiState.value.analytics.currentCycleDay)
      assertEquals(19, vm.uiState.value.analytics.prediction?.daysUntilNextPeriod)

      val entriesCountBefore = vm.uiState.value.entries.size

      // Cross midnight with ZERO database mutations
      simulatedToday.set(CycleDate(2026, 10, 11))
      assertTrue(vm.refreshCurrentDate())

      awaitCondition {
        vm.uiState.value.currentDate == CycleDate(2026, 10, 11) &&
          vm.uiState.value.analytics.currentCycleDay == 11
      }
      assertEquals(CycleDate(2026, 10, 11), vm.uiState.value.selectedDate)
      assertEquals(18, vm.uiState.value.analytics.prediction?.daysUntilNextPeriod)
      assertEquals(entriesCountBefore, vm.uiState.value.entries.size)

      // If the user explicitly selected a historical date, midnight rollover must preserve selectedDate
      val historicalDate = CycleDate(2026, 10, 3)
      vm.selectDate(historicalDate)
      awaitCondition { vm.uiState.value.selectedDate == historicalDate }

      simulatedToday.set(CycleDate(2026, 10, 12))
      assertTrue(vm.refreshCurrentDate())
      awaitCondition {
        vm.uiState.value.currentDate == CycleDate(2026, 10, 12) &&
          vm.uiState.value.analytics.currentCycleDay == 12
      }
      assertEquals(historicalDate, vm.uiState.value.selectedDate)
    } finally {
      collector.cancel()
    }
  }

  @Test
  fun `arch2 mainActivity refreshes date on resume and foreground date broadcast and unregisters on stop`() {
    val controller = Robolectric.buildActivity(MainActivity::class.java).create().start().resume()
    shadowOf(Looper.getMainLooper()).idle()
    val activity = controller.get()

    val countAfterResume = activity.mainViewModel.dateRefreshInvocations.get()
    assertTrue("Expected ON_RESUME to trigger refreshCurrentDate", countAfterResume >= 1)

    // Foreground midnight / date change broadcast triggers refreshCurrentDate
    activity.sendBroadcast(Intent(Intent.ACTION_DATE_CHANGED))
    shadowOf(Looper.getMainLooper()).idle()
    val countAfterDateBroadcast = activity.mainViewModel.dateRefreshInvocations.get()
    assertTrue(
      "Expected foreground ACTION_DATE_CHANGED to trigger refreshCurrentDate",
      countAfterDateBroadcast > countAfterResume
    )

    // After ON_STOP, broadcast receiver must be unregistered
    controller.pause().stop()
    shadowOf(Looper.getMainLooper()).idle()
    val countAfterStop = activity.mainViewModel.dateRefreshInvocations.get()
    activity.sendBroadcast(Intent(Intent.ACTION_DATE_CHANGED))
    shadowOf(Looper.getMainLooper()).idle()
    assertEquals(countAfterStop, activity.mainViewModel.dateRefreshInvocations.get())

    // Resuming again triggers a fresh date check
    controller.start().resume()
    shadowOf(Looper.getMainLooper()).idle()
    assertTrue(activity.mainViewModel.dateRefreshInvocations.get() > countAfterStop)

    controller.pause().stop().destroy()
  }

  // ---------------------------------------------------------------------------
  // Edge-3: Strict CycleDate parsing & onboarding period range validation
  // ---------------------------------------------------------------------------

  @Test
  fun `edge3 cycleDate parseOrNull validates year bounds leap years and rejects malformed inputs`() {
    // Reject negative, 5-digit, out-of-range, non-numeric, and invalid leap dates
    assertNull(CycleDate.parseOrNull("-5-01-01"))
    assertNull(CycleDate.parseOrNull("12345-01-01"))
    assertNull(CycleDate.parseOrNull("1899-12-31"))
    assertNull(CycleDate.parseOrNull("2101-01-01"))
    assertNull(CycleDate.parseOrNull("0999-06-15"))
    assertNull(CycleDate.parseOrNull("2023-02-29"))
    assertNull(CycleDate.parseOrNull("1900-02-29"))
    assertNull(CycleDate.parseOrNull("2100-02-29"))
    assertNull(CycleDate.parseOrNull("2026-13-01"))
    assertNull(CycleDate.parseOrNull("2026-00-10"))
    assertNull(CycleDate.parseOrNull("2026-04-31"))
    assertNull(CycleDate.parseOrNull("2026/10/10"))
    assertNull(CycleDate.parseOrNull("2026-10"))
    assertNull(CycleDate.parseOrNull("abcd-10-10"))
    assertNull(CycleDate.parseOrNull("2026-+1-01"))
    assertNull(CycleDate.parseOrNull(""))

    // Accept valid boundaries and leap years
    assertEquals(CycleDate(1900, 1, 1), CycleDate.parseOrNull("1900-01-01"))
    assertEquals(CycleDate(2100, 12, 31), CycleDate.parseOrNull("2100-12-31"))
    assertEquals(CycleDate(2024, 2, 29), CycleDate.parseOrNull("2024-02-29"))
    assertEquals(CycleDate(2000, 2, 29), CycleDate.parseOrNull("2000-02-29"))
    assertEquals(CycleDate(2026, 10, 15), CycleDate.parseOrNull("2026-10-15"))
    assertEquals(CycleDate(2026, 3, 5), CycleDate.parseOrNull("2026-3-5"))
  }

  @Test
  fun `edge3 repository rejects overlong and reversed past cycle ranges without silent truncation`() = runBlocking {
    val profile = UserProfile(id = "u-maya", name = "Maya", dob = CycleDate(1995, 4, 12), defaultCycleLength = 28)

    // 20-day span (21 inclusive days) must be rejected instead of silently clamped to 15 days
    val overlongRange = PastCycleRange(CycleDate(2026, 9, 1), CycleDate(2026, 9, 21))
    assertNotNull(PastCycleRange.validate(overlongRange.startDate, overlongRange.endDate))
    try {
      repo.completeOnboarding(profile, listOf(overlongRange), null)
      fail("Expected IllegalArgumentException for >15-day historical period range")
    } catch (expected: IllegalArgumentException) {
      assertTrue(expected.message.orEmpty().contains("15 days"))
    }
    assertEquals(0, repo.entriesFlow.first().size)
    assertFalse(repo.preferencesFlow.first().onboardingCompleted)

    // Reversed range must also be rejected
    val reversedRange = PastCycleRange(CycleDate(2026, 9, 10), CycleDate(2026, 9, 5))
    assertNotNull(PastCycleRange.validate(reversedRange.startDate, reversedRange.endDate))
    try {
      repo.completeOnboarding(profile, listOf(reversedRange), null)
      fail("Expected IllegalArgumentException for reversed historical period range")
    } catch (_: IllegalArgumentException) {
      // Expected
    }
    assertEquals(0, repo.entriesFlow.first().size)

    // Valid ranges (5-day and max-allowed 15-inclusive-day / 14-day diff) persist exact counts
    val valid5Day = PastCycleRange(CycleDate(2026, 7, 1), CycleDate(2026, 7, 5))
    val validMax15Day = PastCycleRange(CycleDate(2026, 8, 1), CycleDate(2026, 8, 15))
    assertNull(PastCycleRange.validate(valid5Day.startDate, valid5Day.endDate))
    assertNull(PastCycleRange.validate(validMax15Day.startDate, validMax15Day.endDate))

    repo.completeOnboarding(profile, listOf(valid5Day, validMax15Day), null)
    val persistedEntries = repo.entriesFlow.first()
    assertEquals(20, persistedEntries.size) // 5 + 15 exact days
    assertTrue(repo.preferencesFlow.first().onboardingCompleted)
  }

  // ---------------------------------------------------------------------------
  // Perf-1: Distinct analytics projection & background execution
  // ---------------------------------------------------------------------------

  @Test
  fun `perf1 analytics skips recomputation on note only updates runs off main thread and recomputes on relevant change`() {
    val today = CycleDate(2026, 10, 15)
    runBlocking {
      repo.completeOnboarding(
        profile = UserProfile(id = "u-lin", name = "Lin", dob = CycleDate(1994, 8, 20), defaultCycleLength = 28),
        pastCycles = listOf(PastCycleRange(CycleDate(2026, 10, 1), CycleDate(2026, 10, 5))),
        optionalPin = null
      )
    }

    val bgExecutor = Executors.newSingleThreadExecutor { r -> Thread(r, "test-analytics-bg") }
    val bgDispatcher = bgExecutor.asCoroutineDispatcher()
    val computeCount = AtomicInteger(0)
    val ranOnMainThread = AtomicReference(false)
    val mainThread = Looper.getMainLooper().thread

    val vm = MainViewModel(
      repository = repo,
      currentDateProvider = { today },
      analyticsDispatcher = bgDispatcher,
      analyticsCalculator = { profile, entries, showFertile, curToday, window ->
        if (Thread.currentThread() == mainThread) {
          ranOnMainThread.set(true)
        }
        computeCount.incrementAndGet()
        CycleAnalyticsEngine.buildAnalyticsSnapshot(profile, entries, showFertile, curToday, window)
      }
    )

    val collector = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined).launch {
      vm.uiState.collect {}
    }

    try {
      awaitCondition { vm.uiState.value.isLoaded && computeCount.get() >= 1 }
      assertFalse("Analytics must never execute on main thread", ranOnMainThread.get())

      // Seed initial entry on today (analytics-relevant because it adds a new entry date)
      val baseEntry = DailyEntry(
        date = today,
        isPeriod = false,
        crampScore = 0,
        notes = "draft 0"
      )
      vm.saveDailyEntry(baseEntry)
      awaitCondition { vm.uiState.value.entriesByDate[today]?.notes == "draft 0" }
      val countBeforeNotesBurst = computeCount.get()

      // Perform 20 rapid note/timestamp-only updates (analytics-irrelevant fields)
      for (i in 1..20) {
        vm.saveDailyEntry(
          baseEntry.copy(
            notes = "draft $i",
            flowChangesNote = "note $i",
            waterCups = i % 8,
            updatedAtMillis = 1_000_000L + i
          )
        )
      }

      awaitCondition { vm.uiState.value.entriesByDate[today]?.notes == "draft 20" }
      // Give background executor time to drain any queued tasks
      bgExecutor.submit {}.get()
      shadowOf(Looper.getMainLooper()).idle()

      assertEquals(
        "20 note/water/timestamp-only updates must NOT trigger full analytics recomputation",
        countBeforeNotesBurst,
        computeCount.get()
      )
      assertEquals("draft 20", runBlocking { repo.entriesFlow.first().first { it.date == today }.notes })

      // Now update an analytics-relevant field (crampScore + symptoms) -> MUST recompute accurately
      vm.saveDailyEntry(
        baseEntry.copy(
          notes = "draft 20",
          crampScore = 4,
          symptoms = listOf("Fatigue")
        )
      )
      awaitCondition {
        vm.uiState.value.analytics.symptomFrequencies.any { it.symptom == "Fatigue" } &&
          (vm.uiState.value.analytics.recentCrampAverage ?: 0f) > 0f
      }
      assertTrue(computeCount.get() > countBeforeNotesBurst)
      assertFalse("Analytics recomputation must remain off main thread", ranOnMainThread.get())
    } finally {
      collector.cancel()
      bgExecutor.shutdownNow()
    }
  }

  // ---------------------------------------------------------------------------
  // A11y-1 (geometry math) & A11y-2 (WCAG AA contrast math)
  // ---------------------------------------------------------------------------

  @Test
  fun `a11y1 trendChartHorizontalGeometry produces consistent density aware coordinates`() {
    for (densityValue in listOf(1f, 1.5f, 2f, 3f, 4f)) {
      val density = Density(densityValue)
      val widthPx = 320f * densityValue
      val geom = computeTrendChartHorizontalGeometry(widthPx, density)
      assertEquals(24f * densityValue, geom.leftPadPx, 0.01f)
      assertEquals(16f * densityValue, geom.rightPadPx, 0.01f)
      assertEquals(widthPx - 40f * densityValue, geom.plotWidthPx, 0.01f)

      val count = 6
      for (idx in 0 until count) {
        val x = geom.xForIndex(idx, count)
        assertEquals(idx, geom.closestIndexForX(x, count))
      }
      // Verify single-point safety
      assertEquals(0, geom.closestIndexForX(geom.xForIndex(0, 1), 1))
      assertTrue(abs(geom.xForIndex(0, 1) - (geom.leftPadPx + geom.plotWidthPx / 2f)) < 0.01f)
    }
  }

  @Test
  fun `a11y2 hero banner and calendar flow cells meet WCAG AA 4_5 contrast in light and dark themes`() {
    // Verify Hero Banner in both Light and Dark themes
    for (isDark in listOf(false, true)) {
      val colors = heroBannerColors(isDark)
      val mode = if (isDark) "Dark" else "Light"

      colors.gradientStops.forEachIndexed { idx, stop ->
        val primaryRatio = contrastRatio(colors.onHero, stop)
        assertTrue(
          "$mode hero onHero vs stop[$idx] contrast was $primaryRatio (< 4.5)",
          primaryRatio >= 4.5
        )
        val subtitleComposited = colors.onHero.copy(alpha = 0.94f).compositeOver(stop)
        val subtitleRatio = contrastRatio(subtitleComposited, stop)
        assertTrue(
          "$mode hero subtitle (94% alpha) vs stop[$idx] contrast was $subtitleRatio (< 4.5)",
          subtitleRatio >= 4.5
        )
      }

      val badgeRatio = contrastRatio(colors.onBadge, colors.badgeContainer)
      assertTrue("$mode hero badge contrast was $badgeRatio (< 4.5)", badgeRatio >= 4.5)

      val btnRatio = contrastRatio(colors.primaryButtonContent, colors.primaryButtonContainer)
      assertTrue("$mode hero primary button contrast was $btnRatio (< 4.5)", btnRatio >= 4.5)
    }

    // Verify Calendar flow-level period cells for every FlowLevel
    val flowLevels = listOf(
      FlowLevel.LIGHT,
      FlowLevel.MEDIUM,
      FlowLevel.HEAVY,
      FlowLevel.VERY_HEAVY,
      FlowLevel.NONE // default when isPeriod = true
    )
    for (level in flowLevels) {
      val bg = flowCellBackgroundColor(level, isPeriod = true)
      val fg = flowCellForegroundColor(level, isPeriod = true, defaultOnSurface = Color.Black)
      val ratio = contrastRatio(fg, bg)
      assertTrue(
        "Calendar period cell contrast for $level was $ratio (< 4.5)",
        ratio >= 4.5
      )
    }
  }

  private fun wcagLuminance(color: Color): Double {
    fun linearize(channel: Float): Double {
      val c = channel.toDouble()
      return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    }
    return 0.2126 * linearize(color.red) +
      0.7152 * linearize(color.green) +
      0.0722 * linearize(color.blue)
  }

  private fun contrastRatio(foreground: Color, background: Color): Double {
    val l1 = wcagLuminance(foreground)
    val l2 = wcagLuminance(background)
    val lighter = max(l1, l2)
    val darker = min(l1, l2)
    return (lighter + 0.05) / (darker + 0.05)
  }
}
