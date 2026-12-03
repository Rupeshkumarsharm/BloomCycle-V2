package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.analytics.CycleAnalyticsEngine
import com.example.domain.model.DailyEntry
import com.example.domain.model.FlowLevel
import com.example.ui.components.BloomBrandHeader
import com.example.ui.components.BloomPrimaryGradientButton
import com.example.ui.components.BloomProgressBar
import com.example.ui.components.BloomSectionHeading
import com.example.ui.components.BloomSurfaceCard
import com.example.ui.components.BloomSurfaceTier
import com.example.ui.components.BotanicalDecorativeLayer
import com.example.ui.components.BotanicalMotif
import com.example.ui.components.BotanicalPlacement
import com.example.ui.components.BotanicalPresets
import com.example.ui.components.DiscreetCopy
import com.example.ui.theme.BloomTheme
import com.example.ui.theme.PhaseFollicular
import com.example.ui.theme.PhaseMenstrual
import com.example.ui.theme.PhaseOvulation
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.SpottingDotColor
import com.example.ui.theme.flowCellBackgroundColor
import com.example.ui.theme.flowCellForegroundColor
import com.example.ui.viewmodel.BloomUiState
import com.example.util.CycleDate
import java.util.Locale

internal fun buildCalendarDayContentDescription(
  date: CycleDate,
  isToday: Boolean,
  isSelected: Boolean,
  entry: DailyEntry?,
  cycleDay: Int?,
  isPredictedPeriod: Boolean,
  isFertile: Boolean,
  isOvulation: Boolean
): String {
  val parts = mutableListOf<String>()
  parts.add(date.mediumLabel())
  if (isToday) parts.add("Today")
  if (isSelected) parts.add("Selected")
  if (cycleDay != null) parts.add("Cycle Day $cycleDay")

  if (entry?.isPeriod == true) {
    val flowPart = if (entry.flowLevel != FlowLevel.NONE) {
      "Period, ${entry.flowLevel.label.lowercase(Locale.US)} flow"
    } else {
      "Period"
    }
    parts.add(flowPart)
  } else if (isPredictedPeriod) {
    parts.add("Estimated period")
  }

  if (entry?.spotting == true) {
    parts.add("Spotting")
  }
  if (isOvulation) {
    parts.add("Estimated ovulation day")
  } else if (isFertile) {
    parts.add("Estimated fertile window")
  }
  if ((entry?.crampScore ?: 0) > 0) {
    parts.add("Cramps ${entry!!.crampScore} out of 5")
  }
  if (!entry?.notes.isNullOrBlank()) {
    parts.add("Has note")
  }
  return parts.joinToString(", ")
}

/**
 * Screen 08: BloomCycle Cycle Calendar in Soft Sakura Pink.
 * Preserves 100% of WCAG AA contrast, TalkBack semantics, and calendar test tags.
 */
@Composable
fun CalendarScreen(
  uiState: BloomUiState,
  onSelectDate: (CycleDate) -> Unit,
  onEditSelectedDay: (CycleDate) -> Unit,
  onOpenReminders: () -> Unit = {},
  onOpenMenu: () -> Unit = {}
) {
  val today = uiState.currentDate
  var displayedMonth by remember { mutableStateOf(uiState.selectedDate.atDay(1)) }
  val selectedDate = uiState.selectedDate
  val prediction = uiState.analytics.prediction
  val showFertile = uiState.preferences.showFertileWindow
  val hideSensitive = uiState.preferences.hideSensitiveInfo
  val colors = BloomTheme.colors

  LaunchedEffect(selectedDate.year, selectedDate.month) {
    val targetMonth = selectedDate.atDay(1)
    if (displayedMonth != targetMonth) {
      displayedMonth = targetMonth
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(colors.rootBackground)
      .testTag("screen_calendar")
  ) {
    BotanicalDecorativeLayer(placements = BotanicalPresets.HeaderCornerAccent)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val isWide = maxWidth >= 720.dp

      if (isWide) {
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
          Column(
            modifier = Modifier
              .weight(1.25f)
              .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            BloomBrandHeader(
              onMenuClick = onOpenMenu,
              onNotificationClick = onOpenReminders,
              showNotificationDot = uiState.preferences.masterNotificationsEnabled
            )
            BloomSectionHeading(title = "Cycle Calendar")
            CalendarMonthCard(
              displayedMonth = displayedMonth,
              selectedDate = selectedDate,
              today = today,
              uiState = uiState,
              showFertile = showFertile,
              onPrevMonth = { displayedMonth = displayedMonth.previousMonth() },
              onNextMonth = { displayedMonth = displayedMonth.nextMonth() },
              onJumpToday = {
                displayedMonth = today.atDay(1)
                onSelectDate(today)
              },
              onSelectDay = onSelectDate
            )
            CalendarLegendRow(showFertile = showFertile, hideSensitive = hideSensitive)
          }
          Column(
            modifier = Modifier
              .weight(1f)
              .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            SelectedDayInspectorCard(
              date = selectedDate,
              entry = uiState.entriesByDate[selectedDate],
              uiState = uiState,
              prediction = prediction,
              showFertile = showFertile,
              hideSensitive = hideSensitive,
              onEditDay = { onEditSelectedDay(selectedDate) }
            )
            CalendarCycleSummaryCard(uiState = uiState, hideSensitive = hideSensitive)
            CalendarThisCycleProgressCard(uiState = uiState)
          }
        }
      } else {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          BloomBrandHeader(
            onMenuClick = onOpenMenu,
            onNotificationClick = onOpenReminders,
            showNotificationDot = uiState.preferences.masterNotificationsEnabled
          )
          BloomSectionHeading(title = "Cycle Calendar")
          CalendarMonthCard(
            displayedMonth = displayedMonth,
            selectedDate = selectedDate,
            today = today,
            uiState = uiState,
            showFertile = showFertile,
            onPrevMonth = { displayedMonth = displayedMonth.previousMonth() },
            onNextMonth = { displayedMonth = displayedMonth.nextMonth() },
            onJumpToday = {
              displayedMonth = today.atDay(1)
              onSelectDate(today)
            },
            onSelectDay = onSelectDate
          )
          CalendarLegendRow(showFertile = showFertile, hideSensitive = hideSensitive)
          SelectedDayInspectorCard(
            date = selectedDate,
            entry = uiState.entriesByDate[selectedDate],
            uiState = uiState,
            prediction = prediction,
            showFertile = showFertile,
            hideSensitive = hideSensitive,
            onEditDay = { onEditSelectedDay(selectedDate) }
          )
          CalendarCycleSummaryCard(uiState = uiState, hideSensitive = hideSensitive)
          CalendarThisCycleProgressCard(uiState = uiState)
          Spacer(modifier = Modifier.height(6.dp))
        }
      }
    }
  }
}

@Composable
private fun CalendarMonthCard(
  displayedMonth: CycleDate,
  selectedDate: CycleDate,
  today: CycleDate,
  uiState: BloomUiState,
  showFertile: Boolean,
  onPrevMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onJumpToday: () -> Unit,
  onSelectDay: (CycleDate) -> Unit
) {
  val prediction = uiState.analytics.prediction
  val cycles = uiState.analytics.cycles
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography

  BloomSurfaceCard(
    tier = BloomSurfaceTier.WHITE,
    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      IconButton(
        onClick = onPrevMonth,
        modifier = Modifier
          .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
          .testTag("calendar_prev_month")
      ) {
        Icon(Icons.Filled.ChevronLeft, contentDescription = "Previous month", tint = colors.secondaryBrand)
      }
      Text(
        text = displayedMonth.monthYearLabel(),
        style = typography.headlineSmall.copy(fontFamily = PlayfairDisplayFontFamily),
        color = colors.textHeadline,
        modifier = Modifier.testTag("calendar_month_header")
      )
      Row(verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = onJumpToday, modifier = Modifier.testTag("calendar_today_btn")) {
          Text("Today", color = colors.primaryAction, style = typography.labelMedium)
        }
        IconButton(
          onClick = onNextMonth,
          modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .testTag("calendar_next_month")
        ) {
          Icon(Icons.Filled.ChevronRight, contentDescription = "Next month", tint = colors.secondaryBrand)
        }
      }
    }

    Spacer(modifier = Modifier.height(6.dp))
    Row(modifier = Modifier.fillMaxWidth()) {
      listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach { dow ->
        Text(
          text = dow,
          modifier = Modifier.weight(1f),
          textAlign = TextAlign.Center,
          style = typography.labelSmall,
          color = colors.textMuted
        )
      }
    }
    Spacer(modifier = Modifier.height(6.dp))

    val daysInMonth = CycleDate.daysInMonth(displayedMonth.year, displayedMonth.month)
    val leadingBlanks = displayedMonth.atDay(1).dayOfWeekIso() - 1
    val cells = buildList<CycleDate?> {
      repeat(leadingBlanks) { add(null) }
      for (d in 1..daysInMonth) add(displayedMonth.atDay(d))
      while (size % 7 != 0) add(null)
    }

    cells.chunked(7).forEach { week ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
      ) {
        week.forEach { date ->
          if (date == null) {
            Spacer(modifier = Modifier.weight(1f).padding(vertical = 2.dp).height(50.dp))
          } else {
            val entry = uiState.entriesByDate[date]
            val isPeriod = entry?.isPeriod == true
            val isPredictedPeriod = !isPeriod && prediction != null &&
              date >= prediction.nextPeriodStart && date <= prediction.estimatedPeriodEnd
            val isFertile = showFertile && !isPeriod && prediction?.fertileWindowStart != null &&
              prediction.fertileWindowEnd != null &&
              date >= prediction.fertileWindowStart && date <= prediction.fertileWindowEnd
            val isOvulation = showFertile && prediction?.estimatedOvulationDay == date
            val isSelected = date == selectedDate
            val isToday = date == today

            val cycleForDay = cycles.lastOrNull { it.startDate <= date }
            val cycleDay = cycleForDay?.let {
              val d = it.startDate.daysUntil(date) + 1
              if (d >= 1) d else null
            }

            val periodBg = flowCellBackgroundColor(entry?.flowLevel, isPeriod)
            val periodFg = flowCellForegroundColor(
              flowLevel = entry?.flowLevel,
              isPeriod = isPeriod,
              defaultOnSurface = colors.textBody
            )
            val primaryColor = colors.primaryAccent
            val dayDescription = buildCalendarDayContentDescription(
              date = date,
              isToday = isToday,
              isSelected = isSelected,
              entry = entry,
              cycleDay = cycleDay,
              isPredictedPeriod = isPredictedPeriod,
              isFertile = isFertile,
              isOvulation = isOvulation
            )

            Box(
              modifier = Modifier
                .weight(1f)
                .padding(vertical = 2.dp)
                .height(50.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                  when {
                    isPeriod -> periodBg
                    isOvulation -> PhaseOvulation.copy(alpha = if (colors.isDark) 0.34f else 0.22f)
                    isFertile -> PhaseFollicular.copy(alpha = if (colors.isDark) 0.26f else 0.20f)
                    else -> Color.Transparent
                  }
                )
                .drawBehind {
                  if (isPredictedPeriod) {
                    drawRoundRect(
                      color = primaryColor,
                      style = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 5f), 0f)
                      ),
                      cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx())
                    )
                  }
                }
                .then(
                  if (isSelected) {
                    Modifier.border(2.dp, colors.secondaryBrand, RoundedCornerShape(16.dp))
                  } else if (isToday) {
                    Modifier.border(1.5.dp, colors.primaryAccent, RoundedCornerShape(16.dp))
                  } else Modifier
                )
                .clickable(
                  role = Role.Button,
                  onClickLabel = "Select ${date.mediumLabel()}"
                ) { onSelectDay(date) }
                .semantics(mergeDescendants = true) {
                  contentDescription = dayDescription
                  selected = isSelected
                }
                .testTag("cal_day_${date.toIsoString()}"),
              contentAlignment = Alignment.Center
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
              ) {
                Text(
                  text = date.day.toString(),
                  style = typography.bodyMedium,
                  fontWeight = if (isSelected || isToday || isPeriod) FontWeight.Bold else FontWeight.Medium,
                  color = periodFg,
                  modifier = Modifier.clearAndSetSemantics {}
                )

                Row(
                  horizontalArrangement = Arrangement.spacedBy(2.5.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.height(7.dp)
                ) {
                  if (entry?.spotting == true) {
                    Box(Modifier.size(4.5.dp).clip(CircleShape).background(SpottingDotColor))
                  }
                  if ((entry?.crampScore ?: 0) > 0) {
                    Box(
                      Modifier
                        .size(4.5.dp)
                        .clip(CircleShape)
                        .background(if (isPeriod) periodFg.copy(alpha = 0.9f) else colors.primaryAccent)
                    )
                  }
                  if (entry?.moods?.isNotEmpty() == true || entry?.symptoms?.isNotEmpty() == true) {
                    Box(
                      Modifier
                        .size(4.5.dp)
                        .clip(CircleShape)
                        .background(if (isPeriod) periodFg.copy(alpha = 0.75f) else PhaseOvulation)
                    )
                  }
                  if (isOvulation) {
                    Box(Modifier.size(5.dp).clip(CircleShape).background(PhaseOvulation))
                  }
                }
              }

              if (!entry?.notes.isNullOrBlank()) {
                Icon(
                  imageVector = Icons.Filled.Bookmark,
                  contentDescription = null,
                  tint = if (isPeriod) periodFg else colors.primaryAction,
                  modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(3.dp)
                    .size(9.dp)
                )
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CalendarLegendRow(showFertile: Boolean, hideSensitive: Boolean) {
  BloomSurfaceCard(
    tier = BloomSurfaceTier.WHITE,
    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
  ) {
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      CalendarLegendItem(DiscreetCopy.periodTerm(hideSensitive), PhaseMenstrual, outlined = false)
      if (showFertile) {
        CalendarLegendItem(DiscreetCopy.fertileTerm(hideSensitive), PhaseFollicular, outlined = false)
        CalendarLegendItem(DiscreetCopy.ovulationTerm(hideSensitive), PhaseOvulation, outlined = false)
      }
      CalendarLegendItem("Today", BloomTheme.colors.primaryAccent, outlined = true)
    }
  }
}

@Composable
private fun CalendarLegendItem(label: String, color: Color, outlined: Boolean) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp)
  ) {
    Box(
      modifier = Modifier
        .size(10.dp)
        .clip(CircleShape)
        .background(if (outlined) Color.Transparent else color)
        .then(if (outlined) Modifier.border(1.5.dp, color, CircleShape) else Modifier)
    )
    Text(
      text = label,
      style = BloomTheme.typography.bodySmall,
      color = BloomTheme.colors.textMuted
    )
  }
}

@Composable
private fun SelectedDayInspectorCard(
  date: CycleDate,
  entry: DailyEntry?,
  uiState: BloomUiState,
  prediction: com.example.domain.model.CyclePrediction?,
  showFertile: Boolean,
  hideSensitive: Boolean,
  onEditDay: () -> Unit
) {
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography
  val cycle = uiState.analytics.cycles.lastOrNull { it.startDate <= date }
  val cycleDay = cycle?.let {
    val diff = it.startDate.daysUntil(date) + 1
    if (diff >= 1) diff else null
  }

  BloomSurfaceCard(
    tier = BloomSurfaceTier.WHITE,
    contentPadding = PaddingValues(14.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = date.mediumLabel(),
          style = typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = colors.textHeadline
        )
        if (cycleDay != null) {
          Text(
            text = "Cycle Day $cycleDay",
            style = typography.labelMedium,
            color = colors.primaryAction
          )
        }
      }
      BloomPrimaryGradientButton(
        text = if (entry?.hasAnyDetails == true) "Edit Log" else "Log Day",
        leadingIcon = Icons.Filled.EditNote,
        onClick = onEditDay,
        modifier = Modifier.testTag("calendar_edit_day_btn")
      )
    }

    if (entry != null && entry.hasAnyDetails) {
      Spacer(modifier = Modifier.height(10.dp))
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (entry.isPeriod) {
          Text(
            text = "• ${DiscreetCopy.periodTerm(hideSensitive)}: ${entry.flowLevel.label} flow",
            style = typography.bodySmall,
            color = colors.textBody
          )
        }
        if (entry.moods.isNotEmpty()) {
          Text("• Mood: ${entry.moods.joinToString(", ")}", style = typography.bodySmall, color = colors.textBody)
        }
        if (entry.symptoms.isNotEmpty()) {
          Text("• Symptoms: ${entry.symptoms.joinToString(", ")}", style = typography.bodySmall, color = colors.textBody)
        }
        if (entry.crampScore > 0) {
          Text("• Cramps: ${entry.crampScore}/5", style = typography.bodySmall, color = colors.textBody)
        }
        if (entry.sleepDurationHours != null) {
          Text("• Sleep: ${entry.sleepDurationHours}h", style = typography.bodySmall, color = colors.textBody)
        }
        if (entry.notes.isNotBlank()) {
          Text("• Note: ${entry.notes}", style = typography.bodySmall, color = colors.textMuted)
        }
      }
    } else if (showFertile && prediction?.estimatedOvulationDay == date) {
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = "Estimated ${DiscreetCopy.ovulationTerm(hideSensitive).lowercase()} day based on your local history.",
        style = typography.bodySmall,
        color = colors.textMuted
      )
    }
  }
}

@Composable
private fun CalendarCycleSummaryCard(uiState: BloomUiState, hideSensitive: Boolean) {
  val snapshot = uiState.analytics
  val pred = snapshot.prediction
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography

  BloomSurfaceCard(tier = BloomSurfaceTier.WHITE) {
    Text(
      text = "Cycle Summary",
      style = typography.headlineSmall.copy(fontFamily = PlayfairDisplayFontFamily),
      color = colors.textHeadline
    )
    Spacer(modifier = Modifier.height(10.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      SummaryStatColumn(
        label = "Cycle Length",
        value = snapshot.averageCycleLength?.let { "${CycleAnalyticsEngine.format1(it)} Days" }
          ?: "${uiState.profile?.defaultCycleLength ?: 28} Days",
        modifier = Modifier.weight(1f)
      )
      SummaryStatColumn(
        label = "${DiscreetCopy.periodTerm(hideSensitive)} Length",
        value = snapshot.averagePeriodDuration?.let { "${CycleAnalyticsEngine.format1(it)} Days" } ?: "5 Days",
        modifier = Modifier.weight(1f)
      )
      SummaryStatColumn(
        label = if (hideSensitive) "Next Est." else "Next Period",
        value = pred?.nextPeriodStart?.shortLabel() ?: "—",
        modifier = Modifier.weight(1f)
      )
    }
  }
}

@Composable
private fun SummaryStatColumn(label: String, value: String, modifier: Modifier = Modifier) {
  val colors = BloomTheme.colors
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = colors.surfaceCardTint,
    border = BorderStroke(1.dp, colors.borderSubtle),
    modifier = modifier
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
      Text(
        text = label,
        style = BloomTheme.typography.bodySmall,
        color = colors.textMuted,
        textAlign = TextAlign.Center,
        maxLines = 1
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
private fun CalendarThisCycleProgressCard(uiState: BloomUiState) {
  val snapshot = uiState.analytics
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography
  val expectedLen = snapshot.prediction?.estimatedCycleLength ?: uiState.profile?.defaultCycleLength ?: 28
  val currentDay = snapshot.currentCycleDay ?: 0
  val progress = if (currentDay > 0) (currentDay.toFloat() / expectedLen.coerceAtLeast(1)).coerceIn(0f, 1f) else 0f

  BloomSurfaceCard(
    tier = BloomSurfaceTier.WHITE,
    botanicalPlacements = listOf(
      BotanicalPlacement(
        motif = BotanicalMotif.BOTTOM_RIGHT_CLUSTER,
        alignment = Alignment.BottomEnd,
        width = 96.dp,
        height = 70.dp,
        offsetX = 10.dp,
        offsetY = 8.dp,
        alpha = 0.80f
      )
    )
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "This Cycle",
        style = typography.headlineSmall.copy(fontFamily = PlayfairDisplayFontFamily),
        color = colors.textHeadline
      )
      Surface(
        shape = BloomTheme.shapes.pill,
        color = colors.surfaceCardTint,
        border = BorderStroke(1.dp, colors.borderSubtle)
      ) {
        Text(
          text = if (currentDay > 0) "Day $currentDay of $expectedLen" else "Not started",
          style = typography.labelMedium,
          color = colors.primaryAction,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
      }
    }
    Spacer(modifier = Modifier.height(10.dp))
    BloomProgressBar(progress = progress, height = 10.dp)
  }
}
