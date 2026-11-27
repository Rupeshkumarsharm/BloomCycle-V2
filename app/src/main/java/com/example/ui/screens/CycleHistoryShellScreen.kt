package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.model.CyclePhase
import com.example.ui.components.BloomBrandHeader
import com.example.ui.components.BloomMetricCard
import com.example.ui.components.BloomPhaseBadge
import com.example.ui.components.BloomProgressBar
import com.example.ui.components.BloomSectionHeading
import com.example.ui.components.BloomSurfaceCard
import com.example.ui.components.BloomSurfaceTier
import com.example.ui.components.BotanicalDecorativeLayer
import com.example.ui.components.BotanicalPresets
import com.example.ui.theme.BloomTheme
import com.example.ui.viewmodel.BloomUiState
import kotlin.math.roundToInt

/**
 * Phase 1 navigation shell for the dedicated History destination (Screen 12 foundation).
 * Displays real derived cycle history from Room/CycleAnalyticsEngine using the Soft Sakura
 * design tokens and reusable components without prematurely building the full Screen 12 layout.
 */
@Composable
fun CycleHistoryShellScreen(
  uiState: BloomUiState,
  onOpenCycleDetails: (Int) -> Unit,
  onOpenDailyLog: () -> Unit
) {
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography
  val spacing = BloomTheme.spacing
  val cyclesNewestFirst = uiState.analytics.cycles.reversed()

  Box(modifier = Modifier.fillMaxSize()) {
    BotanicalDecorativeLayer(
      placements = BotanicalPresets.HeaderCornerAccent,
      modifier = Modifier.fillMaxSize()
    )

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 680.dp)
        .align(Alignment.TopCenter)
        .testTag("history_screen_list"),
      contentPadding = PaddingValues(
        start = spacing.screenMargin,
        end = spacing.screenMargin,
        top = spacing.sm,
        bottom = 28.dp
      ),
      verticalArrangement = Arrangement.spacedBy(spacing.gutter)
    ) {
      item {
        BloomBrandHeader(showSubtitle = true, showSubtitleRules = true)
      }

      item {
        BloomSectionHeading(
          title = "Cycle History",
          subtitle = "Your past cycles, periods and key patterns",
          icon = Icons.Filled.History
        )
      }

      item {
        val avgCycle = uiState.analytics.averageCycleLength?.roundToInt()?.let { "$it days" } ?: "—"
        val avgPeriod = uiState.analytics.averagePeriodDuration?.roundToInt()?.let { "$it days" } ?: "—"
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(spacing.sm)
        ) {
          BloomMetricCard(
            label = "Total Cycles",
            value = cyclesNewestFirst.size.toString(),
            icon = Icons.Filled.History,
            centered = true,
            modifier = Modifier.weight(1f)
          )
          BloomMetricCard(
            label = "Avg. Cycle",
            value = avgCycle,
            icon = Icons.Filled.CalendarMonth,
            centered = true,
            modifier = Modifier.weight(1f)
          )
          BloomMetricCard(
            label = "Avg. Period",
            value = avgPeriod,
            icon = Icons.Filled.WaterDrop,
            centered = true,
            modifier = Modifier.weight(1f)
          )
        }
      }

      if (cyclesNewestFirst.isEmpty()) {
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
        item {
          BloomSectionHeading(
            title = "Cycle Records",
            icon = Icons.Filled.WaterDrop
          )
        }

        itemsIndexed(
          items = cyclesNewestFirst,
          key = { _, cycle -> cycle.startDate.toIsoString() }
        ) { reversedIdx, cycle ->
          val originalIndex = uiState.analytics.cycles.lastIndex - reversedIdx
          val isCurrent = cycle.cycleLengthDays == null
          val periodEndLabel = cycle.endDate.shortLabel()
          val rangeLabel = "${cycle.startDate.shortLabel()} – $periodEndLabel"
          val lengthLabel = cycle.cycleLengthDays?.let { "$it days" } ?: "Ongoing"

          BloomSurfaceCard(
            tier = if (isCurrent) BloomSurfaceTier.BLUSH_TINT else BloomSurfaceTier.WHITE,
            onClick = { onOpenCycleDetails(originalIndex) },
            modifier = Modifier.testTag("history_cycle_row_$originalIndex")
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = rangeLabel,
                  style = typography.titleMedium,
                  color = colors.textHeadline
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "Cycle Length: $lengthLabel  |  Period: ${cycle.periodDurationDays} days",
                  style = typography.bodySmall,
                  color = colors.textMuted
                )
              }
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                if (isCurrent) {
                  BloomPhaseBadge(
                    phase = CyclePhase.MENSTRUAL,
                    labelOverride = "Current"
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
        }
      }
    }
  }
}

/**
 * Phase 1 navigation shell for Individual Cycle Details (Screen 13 destination).
 */
@Composable
fun CycleDetailsShellScreen(
  uiState: BloomUiState,
  cycleIndex: Int,
  onBack: () -> Unit,
  onOpenCalendar: () -> Unit
) {
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography
  val spacing = BloomTheme.spacing
  val cycle = uiState.analytics.cycles.getOrNull(cycleIndex)

  Box(modifier = Modifier.fillMaxSize()) {
    BotanicalDecorativeLayer(
      placements = BotanicalPresets.HeaderCornerAccent,
      modifier = Modifier.fillMaxSize()
    )

    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 680.dp)
        .align(Alignment.TopCenter)
        .padding(horizontal = spacing.screenMargin, vertical = spacing.sm)
        .testTag("cycle_details_shell"),
      verticalArrangement = Arrangement.spacedBy(spacing.gutter)
    ) {
      BloomBrandHeader(
        onBackClick = onBack,
        showSubtitle = true,
        showSubtitleRules = true
      )

      if (cycle == null) {
        BloomSurfaceCard(tier = BloomSurfaceTier.WHITE) {
          Text(
            text = "Cycle not found",
            style = typography.headlineSmall,
            color = colors.textHeadline
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Return to Cycle History to choose an available cycle record.",
            style = typography.bodyMedium,
            color = colors.textMuted
          )
        }
      } else {
        BloomSectionHeading(
          title = "Cycle Details",
          subtitle = "${cycle.startDate.shortLabel()} – ${cycle.endDate.shortLabel()}"
        )

        val cycleLength = cycle.cycleLengthDays
        val isCurrent = cycleLength == null
        BloomSurfaceCard(tier = BloomSurfaceTier.BLUSH_TINT) {
          Text(
            text = if (isCurrent) "Current Cycle" else "Cycle ${cycleIndex + 1} of ${uiState.analytics.cycles.size}",
            style = typography.labelMedium,
            color = colors.primaryAction
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = cycleLength?.let { "$it Days" } ?: "In Progress",
            style = typography.headlineLarge,
            color = colors.textHeadline
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Period Length: ${cycle.periodDurationDays} days",
            style = typography.bodyMedium,
            color = colors.textBody
          )
          if (cycleLength != null && cycleLength > 0) {
            Spacer(modifier = Modifier.height(10.dp))
            BloomProgressBar(progress = (cycle.periodDurationDays.toFloat() / cycleLength.toFloat()))
          }
        }

        BloomSurfaceCard(
          tier = BloomSurfaceTier.WHITE,
          onClick = onOpenCalendar
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "View in Calendar",
                style = typography.titleMedium,
                color = colors.textHeadline
              )
              Text(
                text = "Inspect individual days, flow, and fertile estimates.",
                style = typography.bodySmall,
                color = colors.textMuted
              )
            }
            Icon(
              imageVector = Icons.Filled.ChevronRight,
              contentDescription = "View in Calendar",
              tint = colors.secondaryBrand
            )
          }
        }
      }
    }
  }
}
