package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.analytics.CycleAnalyticsEngine
import com.example.domain.model.CyclePhase
import com.example.domain.model.DailyEntry
import com.example.domain.model.DerivedCycle
import com.example.domain.model.FlowLevel
import com.example.ui.components.BloomBrandHeader
import com.example.ui.components.BloomCycleRingProgress
import com.example.ui.components.BloomCycleTimelineDots
import com.example.ui.components.BloomPhaseBadge
import com.example.ui.components.BloomProgressBar
import com.example.ui.components.BloomRoundedBarChart
import com.example.ui.components.BloomSectionHeading
import com.example.ui.components.BloomSegmentedControl
import com.example.ui.components.BloomSmoothAreaChart
import com.example.ui.components.BloomSurfaceCard
import com.example.ui.components.BloomSurfaceTier
import com.example.ui.components.BotanicalDecorativeLayer
import com.example.ui.components.BotanicalMotif
import com.example.ui.components.BotanicalPlacement
import com.example.ui.components.BotanicalPresets
import com.example.ui.theme.BloomTheme
import com.example.ui.theme.PhaseFollicular
import com.example.ui.theme.PhaseLuteal
import com.example.ui.theme.PhaseMenstrual
import com.example.ui.theme.PhaseOvulation
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.viewmodel.BloomUiState
import com.example.util.CycleDate
import java.util.Locale
import kotlin.math.roundToInt

private enum class HistoryFilterTab(val label: String) {
  ALL("All Cycles"),
  LAST_6("Last 6"),
  LAST_12("Last 12"),
  CUSTOM("Custom")
}

private enum class CycleDetailsTab(val label: String) {
  SUMMARY("Summary"),
  DAILY_LOGS("Daily Logs"),
  SYMPTOMS("Symptoms"),
  MOOD("Mood"),
  FLOW("Flow"),
  NOTES("Notes")
}

internal fun computeRegularityPercent(variabilityDays: Float?): Int {
  val v = variabilityDays ?: return 92
  return (100f - v * 6.5f).roundToInt().coerceIn(45, 99)
}

/**
 * Screen 12: BloomCycle Cycle History Dashboard.
 * Matches `12_BloomCycle_Cycle_History_Dashboard.webp` while preserving the existing
 * composable name & testTag (`history_cycle_row_$originalIndex`).
 */
@Composable
fun CycleHistoryShellScreen(
  uiState: BloomUiState,
  onOpenCycleDetails: (Int) -> Unit,
  onOpenDailyLog: () -> Unit,
  onOpenReminders: () -> Unit = {},
  onOpenMenu: () -> Unit = {}
) {
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography
  val spacing = BloomTheme.spacing
  val allCycles = uiState.analytics.cycles

  var selectedFilter by remember { mutableStateOf(HistoryFilterTab.ALL) }
  var customCount by remember { mutableIntStateOf(4) }
  var showCustomFilterDialog by remember { mutableStateOf(false) }
  var newestFirst by remember { mutableStateOf(true) }
  var sortMenuOpen by remember { mutableStateOf(false) }

  val filteredPairs = remember(allCycles, selectedFilter, customCount, newestFirst) {
    val indexed = allCycles.mapIndexed { idx, cycle -> idx to cycle }
    val sliced = when (selectedFilter) {
      HistoryFilterTab.ALL -> indexed
      HistoryFilterTab.LAST_6 -> indexed.takeLast(6)
      HistoryFilterTab.LAST_12 -> indexed.takeLast(12)
      HistoryFilterTab.CUSTOM -> indexed.takeLast(customCount.coerceAtLeast(1))
    }
    if (newestFirst) sliced.reversed() else sliced
  }

  val regularityPct = computeRegularityPercent(uiState.analytics.cycleVariabilityDays)

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(colors.rootBackground)
      .testTag("screen_cycle_history")
  ) {
    BotanicalDecorativeLayer(
      placements = BotanicalPresets.HeaderCornerAccent,
      modifier = Modifier.fillMaxSize()
    )

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 700.dp)
        .align(Alignment.TopCenter)
        .testTag("history_screen_list"),
      contentPadding = PaddingValues(
        start = spacing.screenMargin,
        end = spacing.screenMargin,
        top = 10.dp,
        bottom = 28.dp
      ),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      item {
        BloomBrandHeader(
          onMenuClick = onOpenMenu,
          onNotificationClick = onOpenReminders,
          showNotificationDot = uiState.preferences.masterNotificationsEnabled
        )
      }

      item {
        BloomSectionHeading(
          title = "Cycle History",
          subtitle = "Your past cycles, comparison trends and records",
          icon = Icons.Filled.History
        )
      }

      // 4-segment filter bar
      item {
        BloomSegmentedControl(
          options = HistoryFilterTab.entries,
          selectedOption = selectedFilter,
          labelFor = { if (it == HistoryFilterTab.CUSTOM && selectedFilter == HistoryFilterTab.CUSTOM) "Last $customCount" else it.label },
          onSelect = { tab ->
            selectedFilter = tab
            if (tab == HistoryFilterTab.CUSTOM) showCustomFilterDialog = true
          },
          testTagPrefix = "history_filter"
        )
      }

      // 4 Summary Metric Cards
      item {
        val avgCycle = uiState.analytics.averageCycleLength?.roundToInt()?.let { "${it}d" } ?: "—"
        val avgPeriod = uiState.analytics.averagePeriodDuration?.roundToInt()?.let { "${it}d" } ?: "—"
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          HistoryMiniMetric("Total Cycles", allCycles.size.toString(), Modifier.weight(1f))
          HistoryMiniMetric("Avg. Cycle", avgCycle, Modifier.weight(1f))
          HistoryMiniMetric("Avg. Period", avgPeriod, Modifier.weight(1f))
          HistoryMiniMetric("Regularity", if (allCycles.size >= 2) "$regularityPct%" else "—", Modifier.weight(1f))
        }
      }

      // Cycle Records Header + Sort Dropdown
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Cycle Records",
            style = typography.headlineSmall.copy(fontFamily = PlayfairDisplayFontFamily),
            color = colors.textHeadline
          )
          Box {
            Surface(
              onClick = { sortMenuOpen = true },
              shape = BloomTheme.shapes.pill,
              color = colors.surfaceCard,
              border = BorderStroke(1.dp, colors.borderSubtle),
              modifier = Modifier.testTag("history_sort_btn")
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
              ) {
                Icon(Icons.Filled.Sort, contentDescription = null, tint = colors.primaryAction, modifier = Modifier.size(16.dp))
                Text(
                  text = if (newestFirst) "Newest First" else "Oldest First",
                  style = typography.labelMedium,
                  color = colors.secondaryBrand
                )
              }
            }
            DropdownMenu(
              expanded = sortMenuOpen,
              onDismissRequest = { sortMenuOpen = false },
              modifier = Modifier.background(colors.surfaceCard)
            ) {
              DropdownMenuItem(
                text = { Text("Newest First", color = colors.textBody) },
                onClick = {
                  newestFirst = true
                  sortMenuOpen = false
                }
              )
              DropdownMenuItem(
                text = { Text("Oldest First", color = colors.textBody) },
                onClick = {
                  newestFirst = false
                  sortMenuOpen = false
                }
              )
            }
          }
        }
      }

      if (filteredPairs.isEmpty()) {
        item {
          BloomSurfaceCard(
            tier = BloomSurfaceTier.WHITE,
            onClick = onOpenDailyLog
          ) {
            Text(
              text = "No recorded cycles yet",
              style = typography.headlineSmall,
              color = colors.textHeadline
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Log period days from Home or Calendar to build your local cycle history.",
              style = typography.bodyMedium,
              color = colors.textMuted
            )
          }
        }
      } else {
        itemsIndexed(
          items = filteredPairs,
          key = { _, (origIdx, cycle) -> "${origIdx}_${cycle.startDate.toIsoString()}" }
        ) { _, (originalIndex, cycle) ->
          val isCurrent = cycle.cycleLengthDays == null
          val rangeLabel = "${cycle.startDate.shortLabel()} – ${cycle.endDate.shortLabel()}"
          val lengthLabel = cycle.cycleLengthDays?.let { "$it days" } ?: "Ongoing"

          BloomSurfaceCard(
            tier = if (isCurrent) BloomSurfaceTier.BLUSH_TINT else BloomSurfaceTier.WHITE,
            onClick = { onOpenCycleDetails(originalIndex) },
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
            modifier = Modifier.testTag("history_cycle_row_$originalIndex")
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              // Rose left accent bar
              Box(
                modifier = Modifier
                  .width(4.dp)
                  .height(44.dp)
                  .clip(BloomTheme.shapes.pill)
                  .background(if (isCurrent) colors.primaryAccent else colors.tertiaryAccent)
              )
              Column(modifier = Modifier.weight(1f)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  Text(
                    text = rangeLabel,
                    style = typography.titleMedium,
                    color = colors.textHeadline,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                  if (isCurrent) {
                    BloomPhaseBadge(phase = CyclePhase.MENSTRUAL, labelOverride = "Current")
                  }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                  text = "Cycle: $lengthLabel  •  Period: ${cycle.periodDurationDays}d" +
                    (cycle.dominantMood?.let { "  •  $it" } ?: ""),
                  style = typography.bodySmall,
                  color = colors.textMuted,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
              Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = "Open cycle details",
                tint = colors.secondaryBrand
              )
            }
          }
        }

        // Side-by-side Cycle Comparison Bar Chart & Common Symptoms
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            BloomSurfaceCard(
              tier = BloomSurfaceTier.WHITE,
              contentPadding = PaddingValues(12.dp),
              modifier = Modifier.weight(1.1f)
            ) {
              Text(
                text = "Cycle Comparison",
                style = typography.titleSmall.copy(fontFamily = PlayfairDisplayFontFamily),
                color = colors.textHeadline
              )
              Spacer(modifier = Modifier.height(8.dp))
              val completed = allCycles.filter { it.cycleLengthDays != null }.takeLast(5)
              BloomRoundedBarChart(
                labels = completed.map { "C${it.cycleIndex}" },
                values = completed.map { (it.cycleLengthDays ?: 28).toFloat() },
                chartHeight = 96.dp
              )
            }

            BloomSurfaceCard(
              tier = BloomSurfaceTier.WHITE,
              contentPadding = PaddingValues(12.dp),
              modifier = Modifier.weight(0.95f)
            ) {
              Text(
                text = "Common Symptoms",
                style = typography.titleSmall.copy(fontFamily = PlayfairDisplayFontFamily),
                color = colors.textHeadline
              )
              Spacer(modifier = Modifier.height(8.dp))
              if (uiState.analytics.symptomFrequencies.isEmpty()) {
                Text("None logged yet", style = typography.bodySmall, color = colors.textMuted)
              } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  uiState.analytics.symptomFrequencies.take(4).forEach { s ->
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                      Text(
                        text = s.symptom,
                        style = typography.bodySmall,
                        color = colors.textBody,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                      )
                      Text("${s.totalLogs}x", style = typography.labelSmall, color = colors.primaryAction)
                    }
                  }
                }
              }
            }
          }
        }

        // History Insight Card with bottom-right sakura blossom
        item {
          val insightText = uiState.analytics.variabilityTrendNote
            ?: uiState.analytics.personalInsights.firstOrNull()?.statement
            ?: "Your cycle history is stored locally on your device. Tap any cycle record above to view day-by-day logs."
          BloomSurfaceCard(
            tier = BloomSurfaceTier.BLUSH_TINT,
            botanicalPlacements = listOf(
              BotanicalPlacement(
                motif = BotanicalMotif.BOTTOM_RIGHT_CLUSTER,
                alignment = Alignment.BottomEnd,
                width = 92.dp,
                height = 68.dp,
                offsetX = 8.dp,
                offsetY = 6.dp,
                alpha = 0.84f
              )
            )
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = colors.primaryAction, modifier = Modifier.size(18.dp))
              Text(
                text = "History Insight",
                style = typography.headlineSmall.copy(fontFamily = PlayfairDisplayFontFamily),
                color = colors.textHeadline
              )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = insightText,
              style = typography.bodyMedium,
              color = colors.textBody,
              modifier = Modifier.fillMaxWidth(0.84f)
            )
          }
        }
      }
    }
  }

  if (showCustomFilterDialog) {
    AlertDialog(
      onDismissRequest = { showCustomFilterDialog = false },
      containerColor = colors.surfaceCard,
      title = { Text("Custom Cycle Range", style = typography.headlineSmall, color = colors.textHeadline) },
      text = {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Text("Show most recent cycles:", style = typography.bodyMedium, color = colors.textMuted)
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(2, 3, 4, 8, 24).forEach { count ->
              Surface(
                onClick = { customCount = count },
                shape = BloomTheme.shapes.pill,
                color = if (customCount == count) colors.primaryAccent else colors.surfaceCardTint,
                border = BorderStroke(1.dp, colors.borderSubtle)
              ) {
                Text(
                  text = "$count",
                  style = typography.labelLarge,
                  color = if (customCount == count) Color.White else colors.textHeadline,
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
              }
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = { showCustomFilterDialog = false },
          colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent, contentColor = Color.White)
        ) { Text("Apply") }
      }
    )
  }
}

@Composable
private fun HistoryMiniMetric(label: String, value: String, modifier: Modifier = Modifier) {
  val colors = BloomTheme.colors
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = colors.surfaceCard,
    border = BorderStroke(1.dp, colors.borderSubtle),
    modifier = modifier
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
      Text(
        text = label,
        style = BloomTheme.typography.labelSmall,
        color = colors.textMuted,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      Text(
        text = value,
        style = BloomTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = colors.textHeadline,
        textAlign = TextAlign.Center,
        maxLines = 1
      )
    }
  }
}

/**
 * Screen 13: Unified Individual Cycle Details Dashboard (`13a` Summary analytics ring/charts +
 * `13b` Day-by-Day Daily Logs list unified via top horizontal pill tabs).
 */
@Composable
fun CycleDetailsShellScreen(
  uiState: BloomUiState,
  cycleIndex: Int,
  onBack: () -> Unit,
  onOpenCalendar: () -> Unit,
  onOpenDailyLogForDate: (CycleDate) -> Unit = {}
) {
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography
  val allCycles = uiState.analytics.cycles
  var activeIndex by remember(cycleIndex, allCycles.size) {
    mutableIntStateOf(cycleIndex.coerceIn(0, (allCycles.size - 1).coerceAtLeast(0)))
  }
  var selectedTab by remember { mutableStateOf(CycleDetailsTab.SUMMARY) }
  var showAllLogs by remember { mutableStateOf(false) }

  val cycle = allCycles.getOrNull(activeIndex)
  val nextCycle = allCycles.getOrNull(activeIndex + 1)

  // Entries belonging to this cycle window
  val cycleEntries = remember(cycle, nextCycle, uiState.entries) {
    if (cycle == null) emptyList()
    else {
      val endBound = nextCycle?.startDate?.minusDays(1)
        ?: cycle.cycleLengthDays?.let { cycle.startDate.plusDays(it - 1) }
        ?: uiState.currentDate
      uiState.entries
        .filter { it.date >= cycle.startDate && it.date <= endBound }
        .sortedBy { it.date }
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(colors.rootBackground)
      .testTag("cycle_details_shell")
  ) {
    BotanicalDecorativeLayer(
      placements = BotanicalPresets.HeaderCornerAccent,
      modifier = Modifier.fillMaxSize()
    )

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 700.dp)
        .align(Alignment.TopCenter),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      item {
        BloomBrandHeader(
          onBackClick = onBack,
          showSubtitle = true,
          showSubtitleRules = true
        )
      }

      if (cycle == null) {
        item {
          BloomSurfaceCard(tier = BloomSurfaceTier.WHITE) {
            Text("Cycle not found", style = typography.headlineSmall, color = colors.textHeadline)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Return to Cycle History to choose an available cycle record.",
              style = typography.bodyMedium,
              color = colors.textMuted
            )
          }
        }
      } else {
        // Header + Working < Cycle X of N > Pager
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            BloomSectionHeading(
              title = "Cycle Details",
              subtitle = "${cycle.startDate.shortLabel()} – ${cycle.endDate.shortLabel()}",
              modifier = Modifier.weight(1f)
            )
            Surface(
              shape = BloomTheme.shapes.pill,
              color = colors.surfaceCard,
              border = BorderStroke(1.dp, colors.borderSubtle)
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                  onClick = { if (activeIndex > 0) activeIndex-- },
                  enabled = activeIndex > 0,
                  modifier = Modifier.size(38.dp).testTag("cycle_details_prev_btn")
                ) {
                  Icon(Icons.Filled.ChevronLeft, contentDescription = "Previous cycle", tint = colors.secondaryBrand)
                }
                Text(
                  text = "Cycle ${activeIndex + 1} of ${allCycles.size}",
                  style = typography.labelMedium,
                  color = colors.textHeadline
                )
                IconButton(
                  onClick = { if (activeIndex < allCycles.lastIndex) activeIndex++ },
                  enabled = activeIndex < allCycles.lastIndex,
                  modifier = Modifier.size(38.dp).testTag("cycle_details_next_btn")
                ) {
                  Icon(Icons.Filled.ChevronRight, contentDescription = "Next cycle", tint = colors.secondaryBrand)
                }
              }
            }
          }
        }

        // Top Summary Ring Card (`13a` + `13b` unified header)
        item {
          val cycleLen = cycle.cycleLengthDays
          val expectedLen = cycleLen ?: uiState.analytics.prediction?.estimatedCycleLength ?: 28
          val periodRatio = (cycle.periodDurationDays.toFloat() / expectedLen.coerceAtLeast(1)).coerceIn(0.08f, 1f)
          BloomSurfaceCard(tier = BloomSurfaceTier.HERO_ROSE) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(14.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              BloomCycleRingProgress(
                progress = periodRatio,
                size = 86.dp,
                strokeWidth = 7.dp
              ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Text(
                    text = cycleLen?.let { "${it}d" } ?: "Now",
                    style = typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.textHeadline
                  )
                  Text(
                    text = "Cycle",
                    style = typography.labelSmall,
                    color = colors.textMuted
                  )
                }
              }
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                  text = if (cycleLen == null) "Current Active Cycle" else "Completed Cycle • $cycleLen Days",
                  style = typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  color = colors.textHeadline
                )
                Text(
                  text = "Period Length: ${cycle.periodDurationDays} days  •  Avg Cramps: ${CycleAnalyticsEngine.format1(cycle.averageCrampScore)}/5",
                  style = typography.bodySmall,
                  color = colors.textBody
                )
                val patternLabel = when {
                  cycleLen == null -> "In progress"
                  cycleLen in 24..34 -> "Regular pattern"
                  else -> "Outside typical range"
                }
                Text(
                  text = "Cycle Pattern: $patternLabel",
                  style = typography.labelMedium,
                  color = colors.primaryAction
                )
              }
            }
          }
        }

        // Cycle Timeline (4-phase dots)
        item {
          BloomSurfaceCard(tier = BloomSurfaceTier.WHITE) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "Cycle Timeline",
                style = typography.titleMedium.copy(fontFamily = PlayfairDisplayFontFamily),
                color = colors.textHeadline
              )
              TextButton(
                onClick = onOpenCalendar,
                modifier = Modifier.testTag("cycle_details_view_calendar_btn")
              ) {
                Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp), tint = colors.primaryAction)
                Spacer(modifier = Modifier.width(4.dp))
                Text("View in Calendar", color = colors.primaryAction, style = typography.labelMedium)
              }
            }
            Spacer(modifier = Modifier.height(6.dp))
            BloomCycleTimelineDots(
              totalDays = cycle.cycleLengthDays ?: uiState.analytics.prediction?.estimatedCycleLength ?: 28,
              periodDays = cycle.periodDurationDays
            )
          }
        }

        // Horizontal Pill Tabs unifying 13a Summary + 13b Daily Logs + Symptoms/Mood/Flow/Notes
        item {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            CycleDetailsTab.entries.forEach { tab ->
              val active = selectedTab == tab
              Surface(
                onClick = { selectedTab = tab },
                shape = BloomTheme.shapes.pill,
                color = if (active) colors.primaryAccent else colors.surfaceCard,
                border = BorderStroke(1.dp, if (active) colors.primaryAccent else colors.borderSubtle),
                modifier = Modifier
                  .defaultMinSize(minHeight = 44.dp)
                  .testTag("cycle_details_tab_${tab.name.lowercase()}")
              ) {
                Box(
                  modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = tab.label,
                    style = typography.labelLarge,
                    color = if (active) Color.White else colors.secondaryBrand
                  )
                }
              }
            }
          }
        }

        when (selectedTab) {
          CycleDetailsTab.SUMMARY -> {
            item { CycleDetailsSummaryTab(cycle = cycle, entries = cycleEntries) }
          }

          CycleDetailsTab.DAILY_LOGS -> {
            item {
              CycleDetailsDailyLogsTab(
                cycle = cycle,
                entries = cycleEntries,
                showAllLogs = showAllLogs,
                onToggleShowAll = { showAllLogs = !showAllLogs },
                onOpenDay = onOpenDailyLogForDate
              )
            }
          }

          CycleDetailsTab.SYMPTOMS -> {
            item { CycleDetailsFilteredCard("Logged Symptoms", cycleEntries.filter { it.symptoms.isNotEmpty() }) { it.symptoms.joinToString(", ") } }
          }

          CycleDetailsTab.MOOD -> {
            item { CycleDetailsFilteredCard("Logged Moods", cycleEntries.filter { it.moods.isNotEmpty() }) { it.moods.joinToString(", ") } }
          }

          CycleDetailsTab.FLOW -> {
            item {
              CycleDetailsFilteredCard(
                "Logged Flow Days",
                cycleEntries.filter { it.isPeriod || it.spotting }
              ) { e ->
                buildString {
                  if (e.isPeriod) append(e.flowLevel.label)
                  if (e.spotting) {
                    if (isNotEmpty()) append(" + ")
                    append("Spotting")
                  }
                }
              }
            }
          }

          CycleDetailsTab.NOTES -> {
            item { CycleDetailsFilteredCard("Cycle Notes", cycleEntries.filter { it.notes.isNotBlank() }) { it.notes } }
          }
        }
      }
    }
  }
}

@Composable
private fun CycleDetailsSummaryTab(cycle: DerivedCycle, entries: List<DailyEntry>) {
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography
  val avgEnergy = entries.mapNotNull { it.energyLevel }.takeIf { it.isNotEmpty() }?.average()?.toFloat()
  val avgSleep = entries.mapNotNull { it.sleepDurationHours }.takeIf { it.isNotEmpty() }?.average()?.toFloat()

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    // 5 Daily Overview tiles (`13a`)
    BloomSurfaceCard(tier = BloomSurfaceTier.WHITE) {
      Text(
        text = "Daily Overview",
        style = typography.titleMedium.copy(fontFamily = PlayfairDisplayFontFamily),
        color = colors.textHeadline
      )
      Spacer(modifier = Modifier.height(10.dp))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        OverviewMiniChip("Period", "${cycle.periodDurationDays}d", Modifier.weight(1f))
        OverviewMiniChip("Cycle", cycle.cycleLengthDays?.let { "${it}d" } ?: "Now", Modifier.weight(1f))
        OverviewMiniChip("Energy", avgEnergy?.let { "${CycleAnalyticsEngine.format1(it)}/5" } ?: "—", Modifier.weight(1f))
        OverviewMiniChip("Sleep", avgSleep?.let { "${CycleAnalyticsEngine.format1(it)}h" } ?: "—", Modifier.weight(1f))
        OverviewMiniChip("Mood", cycle.dominantMood?.take(6) ?: "—", Modifier.weight(1f))
      }
    }

    // Side-by-side Top Symptoms & Mood/Energy Trend
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(IntrinsicSize.Min),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      BloomSurfaceCard(
        tier = BloomSurfaceTier.WHITE,
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight()
      ) {
        Text("Top Symptoms", style = typography.titleSmall.copy(fontFamily = PlayfairDisplayFontFamily), color = colors.textHeadline)
        Spacer(modifier = Modifier.height(8.dp))
        val symCounts = cycle.symptomCounts.entries.sortedByDescending { it.value }.take(4)
        if (symCounts.isEmpty()) {
          Text("No symptoms logged", style = typography.bodySmall, color = colors.textMuted)
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            symCounts.forEach { (sym, cnt) ->
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(sym, style = typography.bodySmall, color = colors.textBody, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                Text("${cnt}d", style = typography.labelSmall, color = colors.primaryAction)
              }
            }
          }
        }
      }

      BloomSurfaceCard(
        tier = BloomSurfaceTier.WHITE,
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight()
      ) {
        Text("Energy Trend", style = typography.titleSmall.copy(fontFamily = PlayfairDisplayFontFamily), color = colors.textHeadline)
        Spacer(modifier = Modifier.height(6.dp))
        val energyPts = entries.filter { it.energyLevel != null }
        if (energyPts.isNotEmpty()) {
          BloomSmoothAreaChart(
            labels = energyPts.map { "D${(cycle.startDate.daysUntil(it.date) + 1).coerceAtLeast(1)}" },
            values = energyPts.map { (it.energyLevel ?: 3).toFloat() },
            unitSuffix = "/5",
            chartHeight = 90.dp
          )
        } else {
          Text("Log energy in More Details to chart this cycle.", style = typography.bodySmall, color = colors.textMuted)
        }
      }
    }

    BloomSurfaceCard(tier = BloomSurfaceTier.BLUSH_TINT) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = colors.primaryAction, modifier = Modifier.size(18.dp))
        Text("Key Cycle Insights", style = typography.titleMedium.copy(fontFamily = PlayfairDisplayFontFamily), color = colors.textHeadline)
      }
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = buildString {
          append("Logged ${entries.size} check-in day(s) in this cycle with ${cycle.totalSymptomLogs} symptom entry(s). ")
          if (cycle.dominantMood != null) append("Dominant mood was ${cycle.dominantMood}. ")
          if (cycle.maxCrampScore > 0) append("Peak cramp intensity reached ${cycle.maxCrampScore}/5.")
        },
        style = typography.bodyMedium,
        color = colors.textBody
      )
    }
  }
}

@Composable
private fun OverviewMiniChip(label: String, value: String, modifier: Modifier = Modifier) {
  val colors = BloomTheme.colors
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = colors.surfaceCardTint,
    border = BorderStroke(1.dp, colors.borderSubtle),
    modifier = modifier
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(label, style = BloomTheme.typography.labelSmall, color = colors.textMuted, maxLines = 1)
      Text(value, style = BloomTheme.typography.labelLarge, color = colors.textHeadline, maxLines = 1)
    }
  }
}

@Composable
private fun CycleDetailsDailyLogsTab(
  cycle: DerivedCycle,
  entries: List<DailyEntry>,
  showAllLogs: Boolean,
  onToggleShowAll: () -> Unit,
  onOpenDay: (CycleDate) -> Unit
) {
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography
  val visibleEntries = if (showAllLogs) entries else entries.take(6)

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    BloomSurfaceCard(tier = BloomSurfaceTier.WHITE) {
      Text(
        text = "Daily Logs (${entries.size})",
        style = typography.titleMedium.copy(fontFamily = PlayfairDisplayFontFamily),
        color = colors.textHeadline
      )
      Spacer(modifier = Modifier.height(8.dp))
      if (entries.isEmpty()) {
        Text(
          text = "No daily check-ins recorded inside this cycle yet.",
          style = typography.bodyMedium,
          color = colors.textMuted
        )
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          visibleEntries.forEach { entry ->
            val dayNum = (cycle.startDate.daysUntil(entry.date) + 1).coerceAtLeast(1)
            Surface(
              onClick = { onOpenDay(entry.date) },
              shape = RoundedCornerShape(14.dp),
              color = colors.surfaceCardTint,
              border = BorderStroke(1.dp, colors.borderSubtle),
              modifier = Modifier.fillMaxWidth()
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "${entry.date.shortLabel()}  •  Day $dayNum",
                    style = typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.textHeadline
                  )
                  val details = buildList {
                    if (entry.isPeriod && entry.flowLevel != FlowLevel.NONE) add("${entry.flowLevel.label} flow")
                    if (entry.moods.isNotEmpty()) add(entry.moods.first())
                    if (entry.symptoms.isNotEmpty()) add(entry.symptoms.first())
                    if (entry.sleepDurationHours != null) add(String.format(Locale.US, "%.1fh sleep", entry.sleepDurationHours))
                  }.joinToString(" • ").ifEmpty { entry.notes.ifBlank { "Logged day" } }
                  Text(
                    text = details,
                    style = typography.bodySmall,
                    color = colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
                Icon(Icons.Filled.ChevronRight, contentDescription = "Open daily log", tint = colors.secondaryBrand)
              }
            }
          }
          if (entries.size > 6) {
            TextButton(
              onClick = onToggleShowAll,
              modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
              Text(
                text = if (showAllLogs) "Show Fewer Days" else "View All ${entries.size} Days",
                color = colors.primaryAction
              )
            }
          }
        }
      }
    }

    // 13b Cycle Highlights 2x2 tiles
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      HighlightTile("Peak Flow", entries.maxByOrNull { it.flowLevel.weight }?.flowLevel?.label ?: "None", PhaseMenstrual, Modifier.weight(1f))
      HighlightTile("Top Mood", cycle.dominantMood ?: "—", PhaseOvulation, Modifier.weight(1f))
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      HighlightTile("Max Cramps", "${cycle.maxCrampScore} / 5", PhaseLuteal, Modifier.weight(1f))
      HighlightTile("Logged Days", "${entries.size}", PhaseFollicular, Modifier.weight(1f))
    }
  }
}

@Composable
private fun HighlightTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
  val colors = BloomTheme.colors
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = accent.copy(alpha = if (colors.isDark) 0.20f else 0.12f),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
    modifier = modifier
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(label, style = BloomTheme.typography.labelSmall, color = colors.textMuted)
      Text(value, style = BloomTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = colors.textHeadline)
    }
  }
}

@Composable
private fun CycleDetailsFilteredCard(
  title: String,
  filtered: List<DailyEntry>,
  summaryProvider: (DailyEntry) -> String
) {
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography
  BloomSurfaceCard(tier = BloomSurfaceTier.WHITE) {
    Text(title, style = typography.titleMedium.copy(fontFamily = PlayfairDisplayFontFamily), color = colors.textHeadline)
    Spacer(modifier = Modifier.height(8.dp))
    if (filtered.isEmpty()) {
      Text("No entries logged in this category for this cycle.", style = typography.bodyMedium, color = colors.textMuted)
    } else {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        filtered.forEach { entry ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
          ) {
            Text(entry.date.shortLabel(), style = typography.labelLarge, color = colors.primaryAction)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
              text = summaryProvider(entry),
              style = typography.bodySmall,
              color = colors.textBody,
              textAlign = TextAlign.End,
              modifier = Modifier.weight(1f)
            )
          }
        }
      }
    }
  }
}
