package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.domain.model.AnalyticsSnapshot
import com.example.domain.model.AnalyticsWindow
import com.example.domain.model.CyclePhase
import com.example.ui.components.BloomBrandHeader
import com.example.ui.components.BloomDonutChart
import com.example.ui.components.BloomProgressBar
import com.example.ui.components.BloomSectionHeading
import com.example.ui.components.BloomSegmentedControl
import com.example.ui.components.BloomSmoothAreaChart
import com.example.ui.components.BloomSurfaceCard
import com.example.ui.components.BloomSurfaceTier
import com.example.ui.components.BotanicalDecorativeLayer
import com.example.ui.components.BotanicalMotif
import com.example.ui.components.BotanicalPlacement
import com.example.ui.components.BotanicalPresets
import com.example.ui.components.CrampByCycleDayChart
import com.example.ui.components.CycleLengthTrendChart
import com.example.ui.components.DiscreetCopy
import com.example.ui.theme.BloomTheme
import com.example.ui.theme.PhaseFollicular
import com.example.ui.theme.PhaseLuteal
import com.example.ui.theme.PhaseMenstrual
import com.example.ui.theme.PhaseOvulation
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.phaseColorsFor
import com.example.ui.viewmodel.BloomUiState
import kotlin.math.roundToInt

private enum class InsightsRangeTab(val label: String, val maxCycles: Int?, val window: AnalyticsWindow) {
  THIS_CYCLE("This Cycle", 1, AnalyticsWindow.LAST_6),
  THREE_CYCLES("3 Cycles", 3, AnalyticsWindow.LAST_6),
  SIX_CYCLES("6 Cycles", 6, AnalyticsWindow.LAST_6),
  TWELVE_CYCLES("12 Cycles", 12, AnalyticsWindow.LAST_12)
}

/**
 * Screen 11: BloomCycle Insights & Analytics Dashboard.
 * Matches `11_BloomCycle_Insights_Dashboard.webp` while preserving all deep-dive analytics
 * (CycleLengthTrendChart, CrampByCycleDayChart, Cross-Factor Patterns, Age Trends, and Anomalies).
 */
@Composable
fun InsightsScreen(
  uiState: BloomUiState,
  onSelectWindow: (AnalyticsWindow) -> Unit,
  onOpenReminders: () -> Unit = {},
  onOpenMenu: () -> Unit = {}
) {
  val snapshot = uiState.analytics
  val hideSensitive = uiState.preferences.hideSensitiveInfo
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography

  var selectedRange by remember(uiState.analyticsWindow) {
    mutableStateOf(
      when (uiState.analyticsWindow) {
        AnalyticsWindow.LAST_6 -> InsightsRangeTab.SIX_CYCLES
        AnalyticsWindow.LAST_12 -> InsightsRangeTab.TWELVE_CYCLES
        AnalyticsWindow.ALL -> InsightsRangeTab.TWELVE_CYCLES
      }
    )
  }
  var showDeepDive by remember { mutableStateOf(false) }

  val filteredCycles = remember(snapshot.cycles, selectedRange) {
    val max = selectedRange.maxCycles
    if (max != null && snapshot.cycles.size > max) snapshot.cycles.takeLast(max) else snapshot.cycles
  }
  val completedTrend = remember(filteredCycles) {
    filteredCycles.filter { it.cycleLengthDays != null }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(colors.rootBackground)
      .testTag("screen_insights"),
    contentAlignment = Alignment.TopCenter
  ) {
    BotanicalDecorativeLayer(placements = BotanicalPresets.HeaderCornerAccent)

    LazyColumn(
      modifier = Modifier
        .widthIn(max = 720.dp)
        .fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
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
          title = "Insights & Analytics",
          subtitle = "Local patterns computed strictly on your device"
        )
      }

      // 4-pill time window selector
      item {
        BloomSegmentedControl(
          options = InsightsRangeTab.entries,
          selectedOption = selectedRange,
          labelFor = { it.label },
          onSelect = { tab ->
            selectedRange = tab
            onSelectWindow(tab.window)
          },
          testTagPrefix = "insights_range"
        )
      }

      // 4-column Cycle Overview Metric Strip
      item {
        val lastLen = snapshot.cycles.lastOrNull { it.cycleLengthDays != null }?.cycleLengthDays
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          CompactInsightMetric(
            label = "Cycle Length",
            value = snapshot.averageCycleLength?.let { "${it.roundToInt()}d" }
              ?: "${uiState.profile?.defaultCycleLength ?: 28}d",
            modifier = Modifier.weight(1f)
          )
          CompactInsightMetric(
            label = if (hideSensitive) "Active Days" else "Period",
            value = snapshot.averagePeriodDuration?.let { "${it.roundToInt()}d" } ?: "—",
            modifier = Modifier.weight(1f)
          )
          CompactInsightMetric(
            label = "Last Cycle",
            value = lastLen?.let { "${it}d" } ?: "—",
            modifier = Modifier.weight(1f)
          )
          CompactInsightMetric(
            label = if (hideSensitive) "Next Est." else "Next Period",
            value = snapshot.prediction?.nextPeriodStart?.shortLabel() ?: "—",
            modifier = Modifier.weight(1f)
          )
        }
      }

      // Cycle Trend Smooth Area-Line Chart Card
      item {
        BloomSurfaceCard(tier = BloomSurfaceTier.WHITE) {
          Text(
            text = "Cycle Trend",
            style = typography.headlineSmall.copy(fontFamily = PlayfairDisplayFontFamily),
            color = colors.textHeadline
          )
          Text(
            text = if (completedTrend.isNotEmpty()) {
              "Tap a point to inspect cycle length across recent cycles"
            } else {
              "Log 2+ period starts to chart your cycle length trend"
            },
            style = typography.bodySmall,
            color = colors.textMuted
          )
          Spacer(modifier = Modifier.height(10.dp))
          if (completedTrend.isNotEmpty()) {
            BloomSmoothAreaChart(
              labels = completedTrend.map { it.startDate.shortLabel() },
              values = completedTrend.map { (it.cycleLengthDays ?: 28).toFloat() },
              unitSuffix = " days",
              chartHeight = 148.dp
            )
          } else {
            Text(
              text = "Your trend line will appear automatically after two logged periods.",
              style = typography.bodyMedium,
              color = colors.textMuted
            )
          }
        }
      }

      // Side-by-side Symptom Patterns & Mood Analysis Donut Card
      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          BloomSurfaceCard(
            tier = BloomSurfaceTier.WHITE,
            contentPadding = PaddingValues(12.dp),
            modifier = Modifier
              .weight(1.05f)
              .fillMaxHeight()
          ) {
            Text(
              text = "Symptom Patterns",
              style = typography.titleMedium.copy(fontFamily = PlayfairDisplayFontFamily),
              color = colors.textHeadline
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (snapshot.symptomFrequencies.isEmpty()) {
              Text(
                text = "Log symptoms in Daily Log to see top patterns.",
                style = typography.bodySmall,
                color = colors.textMuted
              )
            } else {
              val maxLogs = snapshot.symptomFrequencies.maxOf { it.totalLogs }.coerceAtLeast(1)
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                snapshot.symptomFrequencies.take(4).forEach { stat ->
                  val pct = ((stat.totalLogs.toFloat() / maxLogs) * 100f).roundToInt()
                  Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                      Text(
                        text = stat.symptom,
                        style = typography.labelSmall,
                        color = colors.textBody,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                      )
                      Text(
                        text = "${stat.totalLogs}x",
                        style = typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.primaryAction
                      )
                    }
                    BloomProgressBar(progress = pct / 100f, height = 6.dp)
                  }
                }
              }
            }
          }

          BloomSurfaceCard(
            tier = BloomSurfaceTier.WHITE,
            contentPadding = PaddingValues(12.dp),
            modifier = Modifier
              .weight(0.95f)
              .fillMaxHeight()
          ) {
            Text(
              text = "Mood Analysis",
              style = typography.titleMedium.copy(fontFamily = PlayfairDisplayFontFamily),
              color = colors.textHeadline
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (snapshot.moodDistribution.isEmpty()) {
              Text(
                text = "Log moods to view your distribution.",
                style = typography.bodySmall,
                color = colors.textMuted
              )
            } else {
              val moodColors = listOf(PhaseMenstrual, PhaseFollicular, PhaseOvulation, PhaseLuteal)
              val topMoods = snapshot.moodDistribution.take(4)
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
              ) {
                BloomDonutChart(
                  slices = topMoods.map { it.mood to it.percentage },
                  colorsList = moodColors,
                  size = 86.dp,
                  strokeWidth = 14.dp
                )
                Column(verticalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.fillMaxWidth()) {
                  topMoods.forEachIndexed { idx, m ->
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically
                    ) {
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                      ) {
                        Box(
                          modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(moodColors[idx % moodColors.size])
                        )
                        Text(
                          text = m.mood,
                          style = typography.bodySmall,
                          color = colors.textBody,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis
                        )
                      }
                      Text(
                        text = "${m.percentage.roundToInt()}%",
                        style = typography.labelSmall,
                        color = colors.textMuted
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }

      // Phase-wise Insights (4 pastel phase cards)
      item {
        BloomSurfaceCard(tier = BloomSurfaceTier.WHITE) {
          Text(
            text = "Phase-wise Insights",
            style = typography.headlineSmall.copy(fontFamily = PlayfairDisplayFontFamily),
            color = colors.textHeadline
          )
          Spacer(modifier = Modifier.height(10.dp))
          val phases = listOf(
            Triple(CyclePhase.MENSTRUAL, "Days 1–5", "Rest, warmth, and lighter exertion"),
            Triple(CyclePhase.FOLLICULAR, "Days 6–12", "Rising energy and focus"),
            Triple(CyclePhase.FERTILE_WINDOW, "Days 13–16", "Peak vitality and mid-cycle window"),
            Triple(CyclePhase.LUTEAL, "Days 17–28", "Wind-down rhythm and sleep priority")
          )
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            phases.chunked(2).forEach { pair ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                pair.forEach { (phase, rangeText, defaultNote) ->
                  val spec = phaseColorsFor(phase, colors.isDark)
                  val avgEnergy = snapshot.energyByPhase[phase]
                  val detail = if (avgEnergy != null) {
                    "Avg energy ${CycleAnalyticsEngine.format1(avgEnergy)}/5"
                  } else {
                    defaultNote
                  }
                  Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = spec.container,
                    border = BorderStroke(1.dp, spec.border),
                    modifier = Modifier.weight(1f)
                  ) {
                    Column(
                      modifier = Modifier.padding(10.dp),
                      verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                      Text(
                        text = DiscreetCopy.phaseLabel(phase, hideSensitive).substringBefore(" ("),
                        style = typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = spec.onContainer,
                        maxLines = 1
                      )
                      Text(
                        text = rangeText,
                        style = typography.labelSmall,
                        color = spec.accent
                      )
                      Text(
                        text = detail,
                        style = typography.bodySmall,
                        color = spec.onContainer.copy(alpha = 0.85f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }

      // Your Key Insight Card with bottom-right sakura blossom
      item {
        val topInsight = snapshot.personalInsights.firstOrNull()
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
              alpha = 0.85f
            )
          )
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = colors.primaryAction, modifier = Modifier.size(18.dp))
            Text(
              text = "Your Key Insight",
              style = typography.headlineSmall.copy(fontFamily = PlayfairDisplayFontFamily),
              color = colors.textHeadline
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = topInsight?.statement
              ?: "Continue logging your cycle, sleep, and mood to unlock personalized local insights.",
            style = typography.bodyMedium,
            color = colors.textBody,
            modifier = Modifier.fillMaxWidth(0.84f)
          )
        }
      }

      // Deep Dive Analytics (Preserves 100% of Wave 3/4 Cramp-by-Day, Cross-Factor, Age Trends & Anomalies)
      item {
        BloomSurfaceCard(tier = BloomSurfaceTier.WHITE) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { showDeepDive = !showDeepDive }
              .padding(vertical = 2.dp)
              .testTag("insights_deep_dive_toggle"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Filled.Psychology, contentDescription = null, tint = colors.primaryAction, modifier = Modifier.size(20.dp))
              Column {
                Text(
                  text = "Deep Dive Analytics",
                  style = typography.titleMedium.copy(fontFamily = PlayfairDisplayFontFamily),
                  color = colors.textHeadline
                )
                Text(
                  text = "Cramp-by-day, Cross-Factor patterns, Age Trends & Anomalies",
                  style = typography.bodySmall,
                  color = colors.textMuted
                )
              }
            }
            Icon(
              imageVector = if (showDeepDive) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
              contentDescription = "Toggle deep dive analytics",
              tint = colors.secondaryBrand
            )
          }

          if (showDeepDive) {
            Spacer(modifier = Modifier.height(14.dp))
            DeepDiveAnalyticsBody(snapshot = snapshot)
          }
        }
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(Icons.Filled.Info, contentDescription = null, tint = colors.textMuted, modifier = Modifier.size(15.dp))
          Text(
            text = "All summaries are personal observations from your local logs, not medical diagnoses.",
            style = typography.bodySmall,
            color = colors.textMuted
          )
        }
      }
    }
  }
}

@Composable
private fun CompactInsightMetric(label: String, value: String, modifier: Modifier = Modifier) {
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

@Composable
private fun DeepDiveAnalyticsBody(snapshot: AnalyticsSnapshot) {
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography

  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text("Interactive Cycle Length History", style = typography.titleSmall, color = colors.textHeadline)
      CycleLengthTrendChart(
        cycles = snapshot.cycles,
        averageLength = snapshot.averageCycleLength
      )
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text("Cramp Intensity by Cycle Day", style = typography.titleSmall, color = colors.textHeadline)
      CrampByCycleDayChart(crampByDay = snapshot.crampByCycleDay)
    }

    if (snapshot.crossFactorInsights.isNotEmpty()) {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Cross-Factor Lifestyle Patterns", style = typography.titleSmall, color = colors.textHeadline)
        snapshot.crossFactorInsights.forEach { cf ->
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = colors.surfaceCardTint,
            border = BorderStroke(1.dp, colors.borderSubtle)
          ) {
            Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(cf.title, style = typography.titleSmall, color = colors.textHeadline)
              Text(cf.summary, style = typography.bodySmall, color = colors.textBody)
              Text(
                text = "${cf.comparisonMetricA}  •  ${cf.comparisonMetricB} (${cf.sampleDays} days)",
                style = typography.labelSmall,
                color = colors.primaryAction
              )
            }
          }
        }
      }
    }

    if (snapshot.ageTrends.isNotEmpty()) {
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Age-Based Personal History", style = typography.titleSmall, color = colors.textHeadline)
        snapshot.ageTrends.forEach { bucket ->
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = colors.surfaceCardTint,
            border = BorderStroke(1.dp, colors.borderSubtle)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(10.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text("Age ${bucket.ageYears} (${bucket.cycleCount} cycles)", style = typography.titleSmall, color = colors.textHeadline)
                Text(
                  text = buildString {
                    append("Avg period ${CycleAnalyticsEngine.format1(bucket.averagePeriodDuration)}d")
                    bucket.averageCycleLength?.let { append(" • Avg cycle ${CycleAnalyticsEngine.format1(it)}d") }
                  },
                  style = typography.bodySmall,
                  color = colors.textMuted
                )
              }
              bucket.topSymptom?.let {
                Text(it, style = typography.labelSmall, color = colors.primaryAction)
              }
            }
          }
        }
      }
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = colors.primaryAction, modifier = Modifier.size(16.dp))
        Text("Anomaly & Pattern Watch", style = typography.titleSmall, color = colors.textHeadline)
      }
      if (snapshot.anomalies.isEmpty()) {
        Text(
          text = "No unusual deviations detected compared with your personal history.",
          style = typography.bodySmall,
          color = colors.textMuted
        )
      } else {
        snapshot.anomalies.forEach { alert ->
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = colors.surfaceCardTint,
            border = BorderStroke(1.dp, colors.borderHover)
          ) {
            Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
              Text(alert.title, style = typography.titleSmall, color = colors.textHeadline)
              Text(alert.detail, style = typography.bodySmall, color = colors.textBody)
            }
          }
        }
      }
    }
  }
}
