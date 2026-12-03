package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.LocalDining
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.MoodBad
import androidx.compose.material.icons.filled.SentimentDissatisfied
import androidx.compose.material.icons.filled.SentimentNeutral
import androidx.compose.material.icons.filled.SentimentSatisfiedAlt
import androidx.compose.material.icons.filled.SentimentVeryDissatisfied
import androidx.compose.material.icons.filled.Sick
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.CustomOptionType
import com.example.domain.model.DailyEntry
import com.example.domain.model.FlowLevel
import com.example.domain.model.MoodSwingLevel
import com.example.ui.components.BloomBrandHeader
import com.example.ui.components.BloomPhaseBadge
import com.example.ui.components.BloomPrimaryGradientButton
import com.example.ui.components.BloomSectionHeading
import com.example.ui.components.BloomSelectableChip
import com.example.ui.components.BloomSurfaceCard
import com.example.ui.components.BloomSurfaceTier
import com.example.ui.components.BloomTextField
import com.example.ui.components.BotanicalDecorativeLayer
import com.example.ui.components.BotanicalPresets
import com.example.ui.components.DiscreetCopy
import com.example.ui.theme.BloomTheme
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.viewmodel.BloomUiState
import com.example.util.CycleDate
import java.util.Locale

private enum class PeriodQuickStatus(val label: String, val icon: ImageVector) {
  ON_PERIOD("On Period", Icons.Filled.WaterDrop),
  SPOTTING("Spotting", Icons.Filled.Healing),
  NOT_TODAY("Not Today", Icons.Filled.Block),
  NOT_SURE("Not Sure", Icons.Filled.HelpOutline)
}

private data class SymptomTileSpec(
  val label: String,
  val entryValue: String,
  val icon: ImageVector
)

private data class MoodTileSpec(
  val label: String,
  val icon: ImageVector
)

private val PrimarySymptomGrid = listOf(
  SymptomTileSpec("Cramps", "Abdominal pain", Icons.Filled.Favorite),
  SymptomTileSpec("Headache", "Headache", Icons.Filled.Healing),
  SymptomTileSpec("Bloating", "Bloating", Icons.Filled.Spa),
  SymptomTileSpec("Fatigue", "Fatigue", Icons.Filled.Bedtime),
  SymptomTileSpec("Back Pain", "Back pain", Icons.Filled.Healing),
  SymptomTileSpec("Acne", "Acne", Icons.Filled.Face),
  SymptomTileSpec("Tender Breasts", "Breast tenderness", Icons.Filled.Favorite),
  SymptomTileSpec("Cravings", "Food cravings", Icons.Filled.LocalDining),
  SymptomTileSpec("Nausea", "Nausea", Icons.Filled.Sick),
  SymptomTileSpec("Dizziness", "Dizziness", Icons.Filled.Spa),
  SymptomTileSpec("Mood Swings", "Mood Swings", Icons.Filled.Mood)
)

private val PrimaryMoodRow = listOf(
  MoodTileSpec("Happy", Icons.Filled.SentimentSatisfiedAlt),
  MoodTileSpec("Calm", Icons.Filled.SentimentNeutral),
  MoodTileSpec("Sad", Icons.Filled.SentimentDissatisfied),
  MoodTileSpec("Anxious", Icons.Filled.MoodBad),
  MoodTileSpec("Irritated", Icons.Filled.SentimentVeryDissatisfied)
)

/**
 * Screen 09: Daily Wellness Log (Unified `09a` cycle-day/phase badge header + `09b` Period Status,
 * responsive symptom grid, Mood Today row, Sleep + Notes cards, and link to Screen 10 More Details).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LogScreen(
  uiState: BloomUiState,
  onSelectDate: (CycleDate) -> Unit,
  onSaveEntry: (DailyEntry) -> Unit,
  onAddCustomOption: (CustomOptionType, String) -> Unit,
  onBack: (() -> Unit)? = null,
  onOpenCalendar: () -> Unit = {},
  onOpenMoreDetails: () -> Unit = {}
) {
  val date = uiState.selectedDate
  val today = uiState.currentDate
  val existing = uiState.entriesByDate[date]
  val hideSensitive = uiState.preferences.hideSensitiveInfo
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography

  val cycleForDay = uiState.analytics.cycles.lastOrNull { it.startDate <= date }
  val cycleDay = cycleForDay?.let {
    val d = it.startDate.daysUntil(date) + 1
    if (d >= 1) d else null
  }
  val periodDay = if (
    existing?.isPeriod == true &&
    cycleForDay != null &&
    date >= cycleForDay.startDate &&
    date <= cycleForDay.endDate
  ) {
    (cycleForDay.startDate.daysUntil(date) + 1).coerceAtLeast(1)
  } else null

  var periodStatus by remember(date, existing?.updatedAtMillis) {
    mutableStateOf(
      when {
        existing?.isPeriod == true -> PeriodQuickStatus.ON_PERIOD
        existing?.spotting == true -> PeriodQuickStatus.SPOTTING
        existing != null && existing.hasAnyDetails -> PeriodQuickStatus.NOT_TODAY
        else -> PeriodQuickStatus.NOT_SURE
      }
    )
  }
  var selectedSymptoms by remember(date, existing?.updatedAtMillis) {
    mutableStateOf(existing?.symptoms.orEmpty().toSet())
  }
  var hasMoodSwings by remember(date, existing?.updatedAtMillis) {
    mutableStateOf((existing?.moodSwingLevel ?: MoodSwingLevel.NONE) != MoodSwingLevel.NONE)
  }
  var selectedMoods by remember(date, existing?.updatedAtMillis) {
    mutableStateOf(existing?.moods.orEmpty().toSet())
  }
  var sleepHours by remember(date, existing?.updatedAtMillis) {
    mutableStateOf(existing?.sleepDurationHours)
  }
  var notes by remember(date, existing?.updatedAtMillis) {
    mutableStateOf(existing?.notes.orEmpty())
  }

  var showAddSymptomDialog by remember { mutableStateOf(false) }
  var showAddMoodDialog by remember { mutableStateOf(false) }
  var showSleepDialog by remember { mutableStateOf(false) }
  var customInputText by remember { mutableStateOf("") }

  LaunchedEffect(date) {
    val e = uiState.entriesByDate[date]
    periodStatus = when {
      e?.isPeriod == true -> PeriodQuickStatus.ON_PERIOD
      e?.spotting == true -> PeriodQuickStatus.SPOTTING
      e != null && e.hasAnyDetails -> PeriodQuickStatus.NOT_TODAY
      else -> PeriodQuickStatus.NOT_SURE
    }
    selectedSymptoms = e?.symptoms.orEmpty().toSet()
    hasMoodSwings = (e?.moodSwingLevel ?: MoodSwingLevel.NONE) != MoodSwingLevel.NONE
    selectedMoods = e?.moods.orEmpty().toSet()
    sleepHours = e?.sleepDurationHours
    notes = e?.notes.orEmpty()
  }

  fun buildUpdatedEntry(): DailyEntry {
    val base = existing ?: DailyEntry(date = date)
    val isPeriod = periodStatus == PeriodQuickStatus.ON_PERIOD
    val isSpotting = periodStatus == PeriodQuickStatus.SPOTTING || base.spotting && isPeriod
    val nextFlow = when {
      isPeriod && base.flowLevel == FlowLevel.NONE -> FlowLevel.MEDIUM
      !isPeriod -> FlowLevel.NONE
      else -> base.flowLevel
    }
    val nextSwing = when {
      hasMoodSwings && base.moodSwingLevel == MoodSwingLevel.NONE -> MoodSwingLevel.MILD
      !hasMoodSwings -> MoodSwingLevel.NONE
      else -> base.moodSwingLevel
    }
    val nextCramps = when {
      "Abdominal pain" in selectedSymptoms && base.crampScore == 0 -> 2
      "Abdominal pain" !in selectedSymptoms && base.crampScore == 2 && existing?.crampScore != 2 -> 0
      else -> base.crampScore
    }
    return base.copy(
      date = date,
      isPeriod = isPeriod,
      flowLevel = nextFlow,
      spotting = isSpotting,
      crampScore = nextCramps,
      symptoms = selectedSymptoms.toList(),
      moods = selectedMoods.toList(),
      moodSwingLevel = nextSwing,
      sleepDurationHours = sleepHours,
      notes = notes.trim()
    )
  }

  val customSymptoms = uiState.customOptions.filter { it.type == CustomOptionType.SYMPTOM }
  val customMoods = uiState.customOptions.filter { it.type == CustomOptionType.MOOD }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(colors.rootBackground)
      .testTag("screen_daily_log"),
    contentAlignment = Alignment.TopCenter
  ) {
    BotanicalDecorativeLayer(placements = BotanicalPresets.HeaderCornerAccent)

    Column(
      modifier = Modifier
        .widthIn(max = 680.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      BloomBrandHeader(
        onBackClick = onBack,
        showSubtitle = true,
        showSubtitleRules = true,
        trailingContent = {
          IconButton(
            onClick = onOpenCalendar,
            modifier = Modifier
              .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
              .testTag("daily_log_calendar_btn")
          ) {
            Icon(
              imageVector = Icons.Filled.CalendarMonth,
              contentDescription = "Open Calendar",
              tint = colors.secondaryBrand
            )
          }
        }
      )

      BloomSectionHeading(
        title = "Daily Log",
        subtitle = "Quick check-in stored 100% locally"
      )

      // Unified 09a Cycle Badge + 09b Date Navigation Header Card
      BloomSurfaceCard(
        tier = BloomSurfaceTier.BLUSH_TINT,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          IconButton(
            onClick = { onSelectDate(date.minusDays(1)) },
            modifier = Modifier
              .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
              .testTag("log_prev_day")
          ) {
            Icon(Icons.Filled.ChevronLeft, contentDescription = "Previous day", tint = colors.secondaryBrand)
          }

          Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            Text(
              text = if (date == today) "Today • ${date.shortLabel()}" else date.mediumLabel(),
              style = typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = colors.textHeadline
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
              verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              if (cycleDay != null) {
                Surface(
                  shape = BloomTheme.shapes.pill,
                  color = colors.surfaceCard,
                  border = BorderStroke(1.dp, colors.borderSubtle)
                ) {
                  Text(
                    text = if (periodDay != null) "Cycle Day $cycleDay • Day $periodDay" else "Cycle Day $cycleDay",
                    style = typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.primaryAction,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                  )
                }
              }
              BloomPhaseBadge(
                phase = uiState.analytics.currentPhase,
                labelOverride = DiscreetCopy.phaseLabel(uiState.analytics.currentPhase, hideSensitive)
              )
            }
          }

          IconButton(
            onClick = { onSelectDate(date.plusDays(1)) },
            modifier = Modifier
              .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
              .testTag("log_next_day")
          ) {
            Icon(Icons.Filled.ChevronRight, contentDescription = "Next day", tint = colors.secondaryBrand)
          }
        }
      }

      AnimatedVisibility(visible = uiState.saveStatusMessage != null) {
        Surface(
          shape = BloomTheme.shapes.pill,
          color = colors.surfaceCardTint,
          border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.4f)),
          modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = colors.primaryAction, modifier = Modifier.size(16.dp))
            Text(
              text = uiState.saveStatusMessage.orEmpty(),
              style = typography.labelMedium,
              color = colors.secondaryBrand
            )
          }
        }
      }

      // 09b Period Status 4-circle selector
      BloomSurfaceCard(tier = BloomSurfaceTier.WHITE) {
        Text(
          text = if (hideSensitive) "Daily Status" else "Period Status",
          style = typography.titleMedium.copy(fontFamily = PlayfairDisplayFontFamily),
          color = colors.textHeadline
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          PeriodQuickStatus.entries.forEach { status ->
            val selected = periodStatus == status
            Column(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .clickable { periodStatus = status }
                .padding(vertical = 4.dp)
                .testTag("period_status_${status.name.lowercase()}"),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Box(contentAlignment = Alignment.TopEnd) {
                Box(
                  modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(if (selected) colors.primaryAccent else colors.surfaceCardTint)
                    .border(
                      width = if (selected) 2.dp else 1.dp,
                      color = if (selected) colors.primaryAction else colors.borderSubtle,
                      shape = CircleShape
                    ),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = status.icon,
                    contentDescription = status.label,
                    tint = if (selected) Color.White else colors.primaryAction,
                    modifier = Modifier.size(24.dp)
                  )
                }
                if (selected) {
                  Box(
                    modifier = Modifier
                      .size(18.dp)
                      .clip(CircleShape)
                      .background(colors.secondaryBrand),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                  }
                }
              }
              Text(
                text = status.label,
                style = typography.labelSmall.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                color = if (selected) colors.primaryAction else colors.textBody,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }
        }
      }

      // 09b Symptoms Grid (4-column icon tiles + Clear + Others)
      BloomSurfaceCard(tier = BloomSurfaceTier.WHITE) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Symptoms",
              style = typography.titleMedium.copy(fontFamily = PlayfairDisplayFontFamily),
              color = colors.textHeadline
            )
            Text(
              text = "Select all that apply",
              style = typography.bodySmall,
              color = colors.textMuted
            )
          }
          TextButton(
            onClick = {
              selectedSymptoms = emptySet()
              hasMoodSwings = false
            },
            modifier = Modifier.testTag("daily_log_clear_symptoms")
          ) {
            Text("Clear", color = colors.primaryAction)
          }
        }
        Spacer(modifier = Modifier.height(10.dp))

        val rows = (PrimarySymptomGrid + SymptomTileSpec("Others", "__ADD__", Icons.Filled.Add)).chunked(4)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          rows.forEach { rowItems ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              rowItems.forEach { item ->
                if (item.entryValue == "__ADD__") {
                  SymptomGridTile(
                    label = "Others",
                    icon = Icons.Filled.Add,
                    selected = false,
                    onClick = {
                      customInputText = ""
                      showAddSymptomDialog = true
                    },
                    modifier = Modifier
                      .weight(1f)
                      .testTag("daily_log_add_symptom_btn")
                  )
                } else {
                  val isSel = if (item.entryValue == "Mood Swings") {
                    hasMoodSwings
                  } else {
                    item.entryValue in selectedSymptoms
                  }
                  SymptomGridTile(
                    label = item.label,
                    icon = item.icon,
                    selected = isSel,
                    onClick = {
                      if (item.entryValue == "Mood Swings") {
                        hasMoodSwings = !hasMoodSwings
                      } else {
                        selectedSymptoms = if (isSel) selectedSymptoms - item.entryValue else selectedSymptoms + item.entryValue
                      }
                    },
                    modifier = Modifier.weight(1f)
                  )
                }
              }
              repeat(4 - rowItems.size) {
                Spacer(modifier = Modifier.weight(1f))
              }
            }
          }
        }

        if (customSymptoms.isNotEmpty()) {
          Spacer(modifier = Modifier.height(10.dp))
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            customSymptoms.forEach { opt ->
              val sel = opt.label in selectedSymptoms
              BloomSelectableChip(
                label = opt.label,
                selected = sel,
                onClick = {
                  selectedSymptoms = if (sel) selectedSymptoms - opt.label else selectedSymptoms + opt.label
                }
              )
            }
          }
        }
      }

      // Mood Today Row
      BloomSurfaceCard(tier = BloomSurfaceTier.WHITE) {
        Text(
          text = "Mood Today",
          style = typography.titleMedium.copy(fontFamily = PlayfairDisplayFontFamily),
          color = colors.textHeadline
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          PrimaryMoodRow.forEach { mood ->
            val sel = mood.label in selectedMoods
            Column(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .clickable {
                  selectedMoods = if (sel) selectedMoods - mood.label else selectedMoods + mood.label
                }
                .padding(vertical = 4.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              Box(
                modifier = Modifier
                  .size(46.dp)
                  .clip(CircleShape)
                  .background(if (sel) colors.primaryAccent else colors.surfaceCardTint)
                  .border(1.dp, if (sel) colors.primaryAction else colors.borderSubtle, CircleShape),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = mood.icon,
                  contentDescription = mood.label,
                  tint = if (sel) Color.White else colors.primaryAction,
                  modifier = Modifier.size(22.dp)
                )
              }
              Text(
                text = mood.label,
                style = typography.labelSmall,
                color = if (sel) colors.primaryAction else colors.textBody,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }
          Column(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(12.dp))
              .clickable {
                customInputText = ""
                showAddMoodDialog = true
              }
              .padding(vertical = 4.dp)
              .testTag("daily_log_add_mood_btn"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            Box(
              modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(colors.surfaceCardTint)
                .border(1.dp, colors.borderHover, CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Icon(Icons.Filled.Add, contentDescription = "Add custom mood", tint = colors.secondaryBrand, modifier = Modifier.size(20.dp))
            }
            Text("Others", style = typography.labelSmall, color = colors.secondaryBrand, maxLines = 1)
          }
        }

        if (customMoods.isNotEmpty()) {
          Spacer(modifier = Modifier.height(10.dp))
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            customMoods.forEach { opt ->
              val sel = opt.label in selectedMoods
              BloomSelectableChip(
                label = opt.label,
                selected = sel,
                onClick = {
                  selectedMoods = if (sel) selectedMoods - opt.label else selectedMoods + opt.label
                }
              )
            }
          }
        }
      }

      // Sleep Last Night + Notes (Side-by-side cards)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        BloomSurfaceCard(
          tier = BloomSurfaceTier.WHITE,
          onClick = { showSleepDialog = true },
          modifier = Modifier
            .weight(0.92f)
            .testTag("daily_log_sleep_card")
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Filled.Bedtime, contentDescription = null, tint = colors.primaryAction, modifier = Modifier.size(18.dp))
            Text("Sleep Last Night", style = typography.titleSmall, color = colors.textHeadline)
          }
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = sleepHours?.let { String.format(Locale.US, "%.1f hrs", it) } ?: "Tap to log",
            style = typography.headlineSmall,
            color = if (sleepHours != null) colors.primaryAction else colors.textMuted
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text("Tap to adjust", style = typography.bodySmall, color = colors.textMuted)
        }

        BloomSurfaceCard(
          tier = BloomSurfaceTier.WHITE,
          modifier = Modifier.weight(1.2f)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Filled.EditNote, contentDescription = null, tint = colors.primaryAction, modifier = Modifier.size(18.dp))
            Text("Notes (Optional)", style = typography.titleSmall, color = colors.textHeadline)
          }
          Spacer(modifier = Modifier.height(6.dp))
          BloomTextField(
            value = notes,
            onValueChange = { if (it.length <= 300) notes = it },
            placeholder = "How are you feeling?",
            singleLine = false,
            minLines = 2,
            maxLines = 3,
            modifier = Modifier.testTag("daily_log_notes_input")
          )
        }
      }

      // Link to Screen 10 (More Details: Flow, Energy, Stress, Cramps 0-5, Activity, Hydration & Meds)
      BloomSurfaceCard(
        tier = BloomSurfaceTier.BLUSH_TINT,
        onClick = {
          onSaveEntry(buildUpdatedEntry())
          onOpenMoreDetails()
        },
        modifier = Modifier.testTag("open_more_details_btn")
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
          ) {
            Icon(Icons.Filled.Tune, contentDescription = null, tint = colors.primaryAction, modifier = Modifier.size(20.dp))
            Column {
              Text("More Details", style = typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = colors.textHeadline)
              Text(
                text = "Flow intensity, Energy, Stress, Cramps (0–5), Activity & Meds",
                style = typography.bodySmall,
                color = colors.textMuted
              )
            }
          }
          Icon(Icons.Filled.ChevronRight, contentDescription = "Open More Details", tint = colors.secondaryBrand)
        }
      }

      BloomPrimaryGradientButton(
        text = "Save Log",
        onClick = { onSaveEntry(buildUpdatedEntry()) },
        modifier = Modifier
          .fillMaxWidth()
          .testTag("daily_log_save_btn")
      )

      if (onBack != null) {
        TextButton(
          onClick = onBack,
          modifier = Modifier
            .align(Alignment.CenterHorizontally)
            .defaultMinSize(minHeight = 48.dp)
            .testTag("daily_log_skip_btn")
        ) {
          Text(
            text = "Skip for Today",
            style = typography.labelLarge.copy(textDecoration = TextDecoration.Underline),
            color = colors.textMuted
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))
    }
  }

  if (showSleepDialog) {
    AlertDialog(
      onDismissRequest = { showSleepDialog = false },
      containerColor = colors.surfaceCard,
      title = { Text("Sleep Last Night", style = typography.headlineSmall, color = colors.textHeadline) },
      text = {
        val current = sleepHours ?: 7.5f
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(
            text = String.format(Locale.US, "%.1f hours", current),
            style = typography.headlineMedium,
            color = colors.primaryAction
          )
          Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { sleepHours = ((sleepHours ?: 7.5f) - 0.5f).coerceAtLeast(0.5f) }) {
              Text("− 0.5h")
            }
            OutlinedButton(onClick = { sleepHours = ((sleepHours ?: 7.5f) + 0.5f).coerceAtMost(16f) }) {
              Text("+ 0.5h")
            }
          }
          TextButton(onClick = {
            sleepHours = null
            showSleepDialog = false
          }) {
            Text("Clear sleep", color = colors.textMuted)
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (sleepHours == null) sleepHours = 7.5f
            showSleepDialog = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent, contentColor = Color.White)
        ) { Text("Done") }
      }
    )
  }

  if (showAddSymptomDialog || showAddMoodDialog) {
    val isSymptom = showAddSymptomDialog
    AlertDialog(
      onDismissRequest = {
        showAddSymptomDialog = false
        showAddMoodDialog = false
      },
      containerColor = colors.surfaceCard,
      title = {
        Text(
          text = if (isSymptom) "Add Custom Symptom" else "Add Custom Mood",
          style = typography.headlineSmall,
          color = colors.textHeadline
        )
      },
      text = {
        BloomTextField(
          value = customInputText,
          onValueChange = { customInputText = it },
          placeholder = if (isSymptom) "e.g., Joint stiffness" else "e.g., Peaceful"
        )
      },
      confirmButton = {
        Button(
          onClick = {
            val clean = customInputText.trim()
            if (clean.isNotEmpty()) {
              if (isSymptom) {
                onAddCustomOption(CustomOptionType.SYMPTOM, clean)
                selectedSymptoms = selectedSymptoms + clean
              } else {
                onAddCustomOption(CustomOptionType.MOOD, clean)
                selectedMoods = selectedMoods + clean
              }
            }
            showAddSymptomDialog = false
            showAddMoodDialog = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent, contentColor = Color.White)
        ) { Text("Add") }
      },
      dismissButton = {
        TextButton(onClick = {
          showAddSymptomDialog = false
          showAddMoodDialog = false
        }) { Text("Cancel") }
      }
    )
  }
}

@Composable
private fun SymptomGridTile(
  label: String,
  icon: ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val colors = BloomTheme.colors
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(14.dp),
    color = if (selected) colors.primaryAccent else colors.surfaceCardTint,
    border = BorderStroke(1.dp, if (selected) colors.primaryAction else colors.borderSubtle),
    modifier = modifier.defaultMinSize(minHeight = 68.dp)
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (selected) Color.White else colors.primaryAction,
        modifier = Modifier.size(18.dp)
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = label,
        style = BloomTheme.typography.labelSmall,
        color = if (selected) Color.White else colors.textBody,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}
