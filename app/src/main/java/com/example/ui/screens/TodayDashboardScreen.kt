package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.analytics.CycleAnalyticsEngine
import com.example.ui.components.BloomBrandHeader
import com.example.ui.components.BloomMetricCard
import com.example.ui.components.BloomPhaseBadge
import com.example.ui.components.BloomPrimaryGradientButton
import com.example.ui.components.BloomSurfaceCard
import com.example.ui.components.BloomSurfaceTier
import com.example.ui.components.BotanicalDecorativeLayer
import com.example.ui.components.BotanicalMotif
import com.example.ui.components.BotanicalPlacement
import com.example.ui.components.BotanicalPresets
import com.example.ui.components.DiscreetCopy
import com.example.ui.theme.BloomTheme
import com.example.ui.theme.PhaseFollicular
import com.example.ui.theme.PhaseLuteal
import com.example.ui.theme.PhaseMenstrual
import com.example.ui.theme.PhaseOvulation
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.viewmodel.BloomUiState

/**
 * Screen 07: BloomCycle Today Dashboard (Home).
 * Matches `7_BloomCycle_Today_Dashboard.webp` and `Master design.md` Section 7.
 */
@Composable
fun TodayDashboardScreen(
  uiState: BloomUiState,
  onQuickTogglePeriodToday: () -> Unit,
  onOpenTodayLog: () -> Unit,
  onOpenCalendar: () -> Unit,
  onOpenInsights: () -> Unit,
  onOpenMoreDetailsLog: () -> Unit = onOpenTodayLog,
  onOpenReminders: () -> Unit = {},
  onOpenMenu: () -> Unit = {}
) {
  val today = uiState.currentDate
  val todayEntry = uiState.entriesByDate[today]
  val snapshot = uiState.analytics
  val profile = uiState.profile
  val hideSensitive = uiState.preferences.hideSensitiveInfo
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography
  val pred = snapshot.prediction

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(colors.rootBackground)
      .testTag("screen_home_today"),
    contentAlignment = Alignment.TopCenter
  ) {
    BotanicalDecorativeLayer(placements = BotanicalPresets.HeaderCornerAccent)

    LazyColumn(
      modifier = Modifier
        .widthIn(max = 720.dp)
        .fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      // Brand Header
      item {
        BloomBrandHeader(
          onMenuClick = onOpenMenu,
          onNotificationClick = onOpenReminders,
          showNotificationDot = uiState.preferences.masterNotificationsEnabled,
          showSubtitle = true,
          showSubtitleRules = true
        )
      }

      // Hero Cycle Card with right-hand watercolor sakura blossom
      item {
        BloomSurfaceCard(
          tier = BloomSurfaceTier.HERO_ROSE,
          shape = BloomTheme.shapes.heroCard,
          botanicalPlacements = BotanicalPresets.HeroCardRightBlossom,
          contentPadding = PaddingValues(18.dp),
          modifier = Modifier.testTag("home_hero_card")
        ) {
          Column(
            modifier = Modifier.fillMaxWidth(0.76f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            if (!profile?.name.isNullOrBlank()) {
              Text(
                text = "Hello, ${profile!!.name} • ${today.shortLabel()}",
                style = typography.labelMedium,
                color = colors.secondaryBrand
              )
            }

            Text(
              text = snapshot.currentCycleDay?.let { "Cycle Day $it" } ?: "Start Your Log",
              style = typography.display.copy(
                fontFamily = PlayfairDisplayFontFamily,
                fontSize = 32.sp,
                lineHeight = 38.sp
              ),
              color = colors.textHeadline
            )

            BloomPhaseBadge(
              phase = snapshot.currentPhase,
              labelOverride = DiscreetCopy.phaseLabel(snapshot.currentPhase, hideSensitive)
            )
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Estimated Next Period / Checkpoint clickable pill card
          Surface(
            onClick = onOpenCalendar,
            shape = RoundedCornerShape(18.dp),
            color = colors.surfaceCard.copy(alpha = 0.94f),
            border = BorderStroke(1.dp, colors.borderSubtle),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("home_next_period_card")
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
              ) {
                Box(
                  modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceCardTint),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Filled.CalendarMonth,
                    contentDescription = null,
                    tint = colors.primaryAction,
                    modifier = Modifier.size(19.dp)
                  )
                }
                Column {
                  Text(
                    text = DiscreetCopy.nextEventTitle(hideSensitive),
                    style = typography.labelMedium,
                    color = colors.textMuted
                  )
                  Text(
                    text = when {
                      pred == null -> "Log 1+ period to estimate"
                      pred.isOverdue -> "${pred.daysOverdue} day(s) past estimate"
                      pred.daysUntilNextPeriod == 0 -> "Estimated today"
                      else -> "${pred.daysUntilNextPeriod} days left • ${pred.nextPeriodStart.shortLabel()}"
                    },
                    style = typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.textHeadline
                  )
                }
              }
              Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = "Open Calendar",
                tint = colors.secondaryBrand
              )
            }
          }
        }
      }

      // Quick Actions Row (+ Log Today gradient pill + 4 quick icon buttons)
      item {
        BloomSurfaceCard(
          tier = BloomSurfaceTier.WHITE,
          contentPadding = PaddingValues(14.dp)
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            BloomPrimaryGradientButton(
              text = if (todayEntry?.hasAnyDetails == true) "Update Today's Log" else "Log Today",
              leadingIcon = Icons.Filled.Add,
              onClick = onOpenTodayLog,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("dashboard_log_today_btn")
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              QuickActionSquareTile(
                label = if (todayEntry?.isPeriod == true) "Logged" else DiscreetCopy.periodTerm(hideSensitive),
                icon = Icons.Filled.WaterDrop,
                active = todayEntry?.isPeriod == true,
                onClick = onQuickTogglePeriodToday,
                modifier = Modifier
                  .weight(1f)
                  .testTag("dashboard_quick_period_btn")
              )
              QuickActionSquareTile(
                label = "Mood",
                icon = Icons.Filled.Mood,
                active = todayEntry?.moods?.isNotEmpty() == true,
                onClick = onOpenTodayLog,
                modifier = Modifier
                  .weight(1f)
                  .testTag("dashboard_quick_mood_btn")
              )
              QuickActionSquareTile(
                label = "Energy",
                icon = Icons.Filled.Bolt,
                active = todayEntry?.energyLevel != null,
                onClick = onOpenMoreDetailsLog,
                modifier = Modifier
                  .weight(1f)
                  .testTag("dashboard_quick_energy_btn")
              )
              QuickActionSquareTile(
                label = "More",
                icon = Icons.Filled.MoreHoriz,
                active = false,
                onClick = onOpenMoreDetailsLog,
                modifier = Modifier
                  .weight(1f)
                  .testTag("dashboard_quick_more_btn")
              )
            }
          }
        }
      }

      // 2x2 Summary Metrics Grid
      item {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            BloomMetricCard(
              label = "Average Cycle",
              value = snapshot.averageCycleLength?.let { "${CycleAnalyticsEngine.format1(it)} Days" }
                ?: "${profile?.defaultCycleLength ?: 28} Days",
              sublabel = if (snapshot.completedCyclesCount > 0) "${snapshot.completedCyclesCount} cycles" else "Baseline",
              icon = Icons.Filled.Timeline,
              iconTint = PhaseMenstrual,
              modifier = Modifier.weight(1f),
              onClick = onOpenInsights
            )
            BloomMetricCard(
              label = "Recent Cramps",
              value = snapshot.recentCrampAverage?.let {
                when {
                  it <= 1.2f -> "Mild (${CycleAnalyticsEngine.format1(it)})"
                  it <= 2.8f -> "Moderate (${CycleAnalyticsEngine.format1(it)})"
                  else -> "Strong (${CycleAnalyticsEngine.format1(it)})"
                }
              } ?: "None",
              sublabel = "30-day average",
              icon = Icons.Filled.Favorite,
              iconTint = PhaseLuteal,
              modifier = Modifier.weight(1f),
              onClick = onOpenMoreDetailsLog
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            BloomMetricCard(
              label = "Top Mood",
              value = snapshot.topLoggedMood ?: "Not logged",
              sublabel = if (snapshot.moodSwingRatePercent > 0f) "Swings ${snapshot.moodSwingRatePercent.toInt()}%" else "Log mood",
              icon = Icons.Filled.Mood,
              iconTint = PhaseOvulation,
              modifier = Modifier.weight(1f),
              onClick = onOpenTodayLog
            )
            BloomMetricCard(
              label = "Average Sleep",
              value = snapshot.averageSleepHours?.let { "${CycleAnalyticsEngine.format1(it)} hrs" } ?: "—",
              sublabel = "Daily check-ins",
              icon = Icons.Filled.Bedtime,
              iconTint = PhaseFollicular,
              modifier = Modifier.weight(1f),
              onClick = onOpenMoreDetailsLog
            )
          }
        }
      }

      // Your Insight Today Card with bottom-right sakura blossom
      item {
        val topInsight = snapshot.personalInsights.firstOrNull()
        BloomSurfaceCard(
          tier = BloomSurfaceTier.WHITE,
          onClick = onOpenInsights,
          botanicalPlacements = listOf(
            BotanicalPlacement(
              motif = BotanicalMotif.BOTTOM_RIGHT_CLUSTER,
              alignment = Alignment.BottomEnd,
              width = 96.dp,
              height = 74.dp,
              offsetX = 8.dp,
              offsetY = 6.dp,
              alpha = 0.85f
            )
          ),
          modifier = Modifier.testTag("home_insight_card")
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Icon(
              imageVector = Icons.Filled.AutoAwesome,
              contentDescription = null,
              tint = colors.primaryAction,
              modifier = Modifier.size(18.dp)
            )
            Text(
              text = "Your Insight Today",
              style = typography.headlineSmall.copy(fontFamily = PlayfairDisplayFontFamily),
              color = colors.textHeadline
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = topInsight?.statement
              ?: "Log your period, mood, and sleep locally to unlock personal cycle patterns computed strictly on your device.",
            style = typography.bodyMedium,
            color = colors.textBody,
            modifier = Modifier.fillMaxWidth(0.84f)
          )
        }
      }

      // Cycle Anomaly Notice Card
      item {
        val alert = snapshot.anomalies.firstOrNull()
        if (alert != null) {
          BloomSurfaceCard(
            tier = BloomSurfaceTier.BLUSH_TINT,
            onClick = onOpenInsights,
            modifier = Modifier.testTag("home_anomaly_card")
          ) {
            Row(
              verticalAlignment = Alignment.Top,
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              Icon(
                imageVector = Icons.Filled.WarningAmber,
                contentDescription = "Cycle notice",
                tint = colors.primaryAction,
                modifier = Modifier.size(22.dp)
              )
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                  text = "Cycle Anomaly Notice • ${alert.title}",
                  style = typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color = colors.textHeadline
                )
                Text(
                  text = alert.detail,
                  style = typography.bodySmall,
                  color = colors.textBody
                )
              }
            }
          }
        } else {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Filled.Info,
              contentDescription = null,
              tint = colors.textMuted,
              modifier = Modifier.size(15.dp)
            )
            Text(
              text = "All predictions are computed locally on your device and are observational, not medical advice.",
              style = typography.bodySmall,
              color = colors.textMuted
            )
          }
        }
      }
    }
  }
}

@Composable
private fun QuickActionSquareTile(
  label: String,
  icon: ImageVector,
  active: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val colors = BloomTheme.colors
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(16.dp),
    color = if (active) colors.primaryAccent else colors.surfaceCardTint,
    border = BorderStroke(1.dp, if (active) colors.primaryAccent else colors.borderSubtle),
    modifier = modifier.defaultMinSize(minHeight = 62.dp)
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (active) Color.White else colors.primaryAction,
        modifier = Modifier.size(20.dp)
      )
      Text(
        text = label,
        style = BloomTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
        color = if (active) Color.White else colors.secondaryBrand,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}
