package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.ActivityLevel
import com.example.domain.model.CustomOptionType
import com.example.domain.model.DailyEntry
import com.example.domain.model.FlowLevel
import com.example.ui.components.BloomBrandHeader
import com.example.ui.components.BloomCycleRingProgress
import com.example.ui.components.BloomPhaseBadge
import com.example.ui.components.BloomPrimaryGradientButton
import com.example.ui.components.BloomSectionHeading
import com.example.ui.components.BloomSelectableChip
import com.example.ui.components.BloomSurfaceCard
import com.example.ui.components.BloomSurfaceTier
import com.example.ui.components.BloomTextField
import com.example.ui.components.BloomToggleRow
import com.example.ui.components.BotanicalDecorativeLayer
import com.example.ui.components.BotanicalPresets
import com.example.ui.components.DiscreetCopy
import com.example.ui.theme.BloomTheme
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.viewmodel.BloomUiState
import java.util.Locale

private val MoreDetailsSymptoms = listOf(
  "Bloating",
  "Headache",
  "Fatigue",
  "Breast tenderness",
  "Acne",
  "Food cravings",
  "Nausea",
  "Back pain"
)

/**
 * Screen 10: Daily Log – More Details.
 * Matches `10_BloomCycle_Daily_Wellness_Log.webp` and `Master design.md` Section 10:
 * Ring progress header, Flow Intensity, Energy & Stress 1–5 meters, Cramps 0–5,
 * Sleep stepper, Physical Activity, Other Wellness grid, Hydration/Medication/Custom Tags, and 0/300 Notes.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyLogMoreDetailsScreen(
  uiState: BloomUiState,
  onSaveEntry: (DailyEntry) -> Unit,
  onAddCustomOption: (CustomOptionType, String) -> Unit,
  onBack: () -> Unit
) {
  val date = uiState.selectedDate
  val existing = uiState.entriesByDate[date]
  val hideSensitive = uiState.preferences.hideSensitiveInfo
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography

  val expectedLen = uiState.analytics.prediction?.estimatedCycleLength ?: uiState.profile?.defaultCycleLength ?: 28
  val cycleForDay = uiState.analytics.cycles.lastOrNull { it.startDate <= date }
  val cycleDay = cycleForDay?.let { (it.startDate.daysUntil(date) + 1).coerceAtLeast(1) }
    ?: uiState.analytics.currentCycleDay ?: 1

  var flowLevel by remember(date, existing?.updatedAtMillis) { mutableStateOf(existing?.flowLevel ?: FlowLevel.NONE) }
  var spotting by remember(date, existing?.updatedAtMillis) { mutableStateOf(existing?.spotting ?: false) }
  var energyLevel by remember(date, existing?.updatedAtMillis) { mutableStateOf(existing?.energyLevel) }
  var stressLevel by remember(date, existing?.updatedAtMillis) { mutableStateOf(existing?.stressLevel) }
  var crampScore by remember(date, existing?.updatedAtMillis) { mutableIntStateOf(existing?.crampScore ?: 0) }
  var sleepHours by remember(date, existing?.updatedAtMillis) { mutableStateOf(existing?.sleepDurationHours) }
  var activityLevel by remember(date, existing?.updatedAtMillis) { mutableStateOf(existing?.activityLevel ?: ActivityLevel.NONE) }
  var exerciseMinutesText by remember(date, existing?.updatedAtMillis) {
    mutableStateOf(existing?.exerciseMinutes?.toString().orEmpty())
  }
  var selectedSymptoms by remember(date, existing?.updatedAtMillis) {
    mutableStateOf(existing?.symptoms.orEmpty().toSet())
  }
  var waterCups by remember(date, existing?.updatedAtMillis) { mutableStateOf(existing?.waterCups) }
  var caffeineCups by remember(date, existing?.updatedAtMillis) { mutableStateOf(existing?.caffeineCups) }
  var medicationTaken by remember(date, existing?.updatedAtMillis) { mutableStateOf(existing?.medicationTaken ?: false) }
  var medicationNote by remember(date, existing?.updatedAtMillis) { mutableStateOf(existing?.medicationNote.orEmpty()) }
  var customTags by remember(date, existing?.updatedAtMillis) { mutableStateOf(existing?.customTags.orEmpty().toSet()) }
  var notes by remember(date, existing?.updatedAtMillis) { mutableStateOf(existing?.notes.orEmpty()) }

  var showExtraWellness by remember { mutableStateOf(false) }
  var showAddTagDialog by remember { mutableStateOf(false) }
  var newTagText by remember { mutableStateOf("") }

  LaunchedEffect(date) {
    val e = uiState.entriesByDate[date]
    flowLevel = e?.flowLevel ?: FlowLevel.NONE
    spotting = e?.spotting ?: false
    energyLevel = e?.energyLevel
    stressLevel = e?.stressLevel
    crampScore = e?.crampScore ?: 0
    sleepHours = e?.sleepDurationHours
    activityLevel = e?.activityLevel ?: ActivityLevel.NONE
    exerciseMinutesText = e?.exerciseMinutes?.toString().orEmpty()
    selectedSymptoms = e?.symptoms.orEmpty().toSet()
    waterCups = e?.waterCups
    caffeineCups = e?.caffeineCups
    medicationTaken = e?.medicationTaken ?: false
    medicationNote = e?.medicationNote.orEmpty()
    customTags = e?.customTags.orEmpty().toSet()
    notes = e?.notes.orEmpty()
  }

  val availableTags = uiState.customOptions.filter { it.type == CustomOptionType.TAG }

  fun commitSave() {
    val base = existing ?: DailyEntry(date = date)
    val parsedEx = exerciseMinutesText.trim().toIntOrNull()?.takeIf { it in 0..1440 }
    val isPeriod = flowLevel != FlowLevel.NONE || (base.isPeriod && !spotting)
    val updated = base.copy(
      date = date,
      isPeriod = isPeriod,
      flowLevel = if (isPeriod) flowLevel else FlowLevel.NONE,
      spotting = spotting,
      crampScore = crampScore,
      energyLevel = energyLevel,
      stressLevel = stressLevel,
      sleepDurationHours = sleepHours,
      activityLevel = activityLevel,
      exerciseMinutes = parsedEx,
      symptoms = selectedSymptoms.toList(),
      waterCups = waterCups,
      caffeineCups = caffeineCups,
      medicationTaken = medicationTaken,
      medicationNote = medicationNote.trim(),
      customTags = customTags.toList(),
      notes = notes.trim()
    )
    onSaveEntry(updated)
    onBack()
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(colors.rootBackground)
      .testTag("screen_daily_log_more_details"),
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
        showSubtitleRules = true
      )

      BloomSectionHeading(
        title = "Daily Log – More Details",
        subtitle = date.mediumLabel()
      )

      // Top Cycle Ring Progress Card
      BloomSurfaceCard(
        tier = BloomSurfaceTier.HERO_ROSE,
        botanicalPlacements = BotanicalPresets.HeroCardRightBlossom
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(14.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          BloomCycleRingProgress(
            progress = (cycleDay.toFloat() / expectedLen.coerceAtLeast(1)).coerceIn(0.05f, 1f),
            size = 82.dp,
            strokeWidth = 7.dp
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = "Day $cycleDay",
                style = typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.textHeadline
              )
              Text(
                text = "of $expectedLen",
                style = typography.bodySmall,
                color = colors.textMuted
              )
            }
          }
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            BloomPhaseBadge(
              phase = uiState.analytics.currentPhase,
              labelOverride = DiscreetCopy.phaseLabel(uiState.analytics.currentPhase, hideSensitive)
            )
            val pred = uiState.analytics.prediction
            Text(
              text = pred?.let {
                if (it.isOverdue) "${it.daysOverdue}d past estimate"
                else "${DiscreetCopy.nextEventTitle(hideSensitive)}: ${it.daysUntilNextPeriod}d"
              } ?: "Detailed local wellness check-in",
              style = typography.bodySmall,
              color = colors.secondaryBrand
            )
          }
        }
      }

      // Flow Intensity Card
      BloomSurfaceCard(tier = BloomSurfaceTier.WHITE) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Filled.WaterDrop, contentDescription = null, tint = colors.primaryAction, modifier = Modifier.size(18.dp))
          Text(
            text = if (hideSensitive) "Intensity Level" else "Flow Intensity",
            style = typography.titleMedium.copy(fontFamily = PlayfairDisplayFontFamily),
            color = colors.textHeadline
          )
        }
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          listOf(FlowLevel.LIGHT, FlowLevel.MEDIUM, FlowLevel.HEAVY, FlowLevel.VERY_HEAVY).forEach { level ->
            BloomSelectableChip(
              label = level.label,
              selected = flowLevel == level,
              onClick = { flowLevel = if (flowLevel == level) FlowLevel.NONE else level }
            )
          }
          BloomSelectableChip(
            label = "Spotting",
            selected = spotting,
            onClick = { spotting = !spotting }
          )
        }
      }

      // Side-by-side Energy Level & Stress Level interactive 1-5 pill bars
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        LevelPillMeterCard(
          title = "Energy Level",
          level = energyLevel,
          onSelectLevel = { energyLevel = if (energyLevel == it) null else it },
          modifier = Modifier.weight(1f)
        )
        LevelPillMeterCard(
          title = "Stress Level",
          level = stressLevel,
          onSelectLevel = { stressLevel = if (stressLevel == it) null else it },
          modifier = Modifier.weight(1f)
        )
      }

      // Cramps (Pain Level) 0-5 numbered circles
      BloomSurfaceCard(tier = BloomSurfaceTier.WHITE) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Cramps (Pain Level)",
            style = typography.titleMedium.copy(fontFamily = PlayfairDisplayFontFamily),
            color = colors.textHeadline
          )
          Text(
            text = when (crampScore) {
              0 -> "None"
              1 -> "Very Mild"
              2 -> "Mild"
              3 -> "Moderate"
              4 -> "Strong"
              else -> "Severe"
            },
            style = typography.labelMedium,
            color = colors.primaryAction
          )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          for (score in 0..5) {
            val sel = crampScore == score
            Box(
              modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(if (sel) colors.primaryAccent else colors.surfaceCardTint)
                .border(1.dp, if (sel) colors.primaryAction else colors.borderSubtle, CircleShape)
                .clickable { crampScore = score }
                .testTag("more_details_cramp_$score"),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = score.toString(),
                style = typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = if (sel) Color.White else colors.textHeadline
              )
            }
          }
        }
      }

      // Sleep Stepper + Physical Activity
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        BloomSurfaceCard(
          tier = BloomSurfaceTier.WHITE,
          modifier = Modifier
            .weight(0.95f)
            .fillMaxHeight()
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Filled.Bedtime, contentDescription = null, tint = colors.primaryAction, modifier = Modifier.size(18.dp))
            Text("Sleep", style = typography.titleSmall, color = colors.textHeadline)
          }
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = sleepHours?.let { String.format(Locale.US, "%.1f hrs", it) } ?: "Not set",
            style = typography.headlineSmall,
            color = colors.primaryAction
          )
          Spacer(modifier = Modifier.height(8.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
              onClick = { sleepHours = ((sleepHours ?: 7.5f) - 0.5f).coerceAtLeast(0.5f) },
              shape = CircleShape,
              color = colors.surfaceCardTint,
              border = BorderStroke(1.dp, colors.borderSubtle),
              modifier = Modifier.size(40.dp)
            ) {
              Box(contentAlignment = Alignment.Center) { Text("−", style = typography.titleMedium, color = colors.secondaryBrand) }
            }
            Surface(
              onClick = { sleepHours = ((sleepHours ?: 7.5f) + 0.5f).coerceAtMost(16f) },
              shape = CircleShape,
              color = colors.surfaceCardTint,
              border = BorderStroke(1.dp, colors.borderSubtle),
              modifier = Modifier.size(40.dp)
            ) {
              Box(contentAlignment = Alignment.Center) { Text("+", style = typography.titleMedium, color = colors.secondaryBrand) }
            }
          }
        }

        BloomSurfaceCard(
          tier = BloomSurfaceTier.WHITE,
          modifier = Modifier
            .weight(1.2f)
            .fillMaxHeight()
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Filled.DirectionsRun, contentDescription = null, tint = colors.primaryAction, modifier = Modifier.size(18.dp))
            Text("Physical Activity", style = typography.titleSmall, color = colors.textHeadline)
          }
          Spacer(modifier = Modifier.height(8.dp))
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            listOf(
              ActivityLevel.REST to "None",
              ActivityLevel.LIGHT to "Light",
              ActivityLevel.MODERATE to "Moderate",
              ActivityLevel.HIGH to "Intense"
            ).forEach { (lvl, lbl) ->
              BloomSelectableChip(
                label = lbl,
                selected = activityLevel == lvl,
                showCheckBadge = false,
                onClick = { activityLevel = if (activityLevel == lvl) ActivityLevel.NONE else lvl }
              )
            }
          }
        }
      }

      // Other Wellness Symptoms Grid
      BloomSurfaceCard(tier = BloomSurfaceTier.WHITE) {
        Text(
          text = "Other Wellness",
          style = typography.titleMedium.copy(fontFamily = PlayfairDisplayFontFamily),
          color = colors.textHeadline
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          MoreDetailsSymptoms.forEach { sym ->
            val sel = sym in selectedSymptoms
            BloomSelectableChip(
              label = sym,
              selected = sel,
              onClick = { selectedSymptoms = if (sel) selectedSymptoms - sym else selectedSymptoms + sym }
            )
          }
        }
      }

      // Expandable Hydration, Medication, Exercise Minutes & Custom Tags (preserves 100% of DailyEntry fields)
      BloomSurfaceCard(tier = BloomSurfaceTier.WHITE) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { showExtraWellness = !showExtraWellness }
            .padding(vertical = 2.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.Medication, contentDescription = null, tint = colors.primaryAction, modifier = Modifier.size(18.dp))
            Text("Hydration, Medication & Tags", style = typography.titleSmall, color = colors.textHeadline)
          }
          Icon(
            imageVector = if (showExtraWellness) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
            contentDescription = "Toggle extra fields",
            tint = colors.secondaryBrand
          )
        }

        if (showExtraWellness) {
          Spacer(modifier = Modifier.height(10.dp))
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            BloomTextField(
              value = exerciseMinutesText,
              onValueChange = { input ->
                if (input.all { it.isDigit() } && input.length <= 4) exerciseMinutesText = input
              },
              label = "Exercise Minutes (0–1440)",
              placeholder = "e.g., 30",
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              MiniCounterTile(
                label = "Water Cups",
                value = waterCups ?: 0,
                onDec = { waterCups = ((waterCups ?: 0) - 1).coerceAtLeast(0).takeIf { it > 0 } },
                onInc = { waterCups = ((waterCups ?: 0) + 1).coerceAtMost(24) },
                modifier = Modifier.weight(1f)
              )
              MiniCounterTile(
                label = "Caffeine Cups",
                value = caffeineCups ?: 0,
                onDec = { caffeineCups = ((caffeineCups ?: 0) - 1).coerceAtLeast(0).takeIf { it > 0 } },
                onInc = { caffeineCups = ((caffeineCups ?: 0) + 1).coerceAtMost(12) },
                modifier = Modifier.weight(1f)
              )
            }

            BloomToggleRow(
              title = "Medication Taken",
              checked = medicationTaken,
              onCheckedChange = { medicationTaken = it }
            )
            if (medicationTaken) {
              BloomTextField(
                value = medicationNote,
                onValueChange = { medicationNote = it },
                label = "Medication Note",
                placeholder = "e.g., Ibuprofen 200mg"
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text("Personal Tags", style = typography.labelLarge, color = colors.textBody)
              TextButton(onClick = {
                newTagText = ""
                showAddTagDialog = true
              }) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Text("Add Tag")
              }
            }
            if (availableTags.isNotEmpty()) {
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                availableTags.forEach { tag ->
                  val sel = tag.label in customTags
                  BloomSelectableChip(
                    label = tag.label,
                    selected = sel,
                    onClick = { customTags = if (sel) customTags - tag.label else customTags + tag.label }
                  )
                }
              }
            }
          }
        }
      }

      // Notes with 0/300 counter
      BloomSurfaceCard(tier = BloomSurfaceTier.WHITE) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Notes (Optional)",
            style = typography.titleMedium.copy(fontFamily = PlayfairDisplayFontFamily),
            color = colors.textHeadline
          )
          Text(
            text = "${notes.length}/300",
            style = typography.bodySmall,
            color = colors.textMuted
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
        BloomTextField(
          value = notes,
          onValueChange = { if (it.length <= 300) notes = it },
          placeholder = "Add any symptoms, observations, or triggers...",
          singleLine = false,
          minLines = 3,
          maxLines = 5,
          modifier = Modifier.testTag("more_details_notes_input")
        )
      }

      BloomPrimaryGradientButton(
        text = "Save Log",
        onClick = ::commitSave,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("more_details_save_btn")
      )

      Spacer(modifier = Modifier.height(10.dp))
    }
  }

  if (showAddTagDialog) {
    AlertDialog(
      onDismissRequest = { showAddTagDialog = false },
      containerColor = colors.surfaceCard,
      title = { Text("Add Personal Tag", style = typography.headlineSmall, color = colors.textHeadline) },
      text = {
        BloomTextField(
          value = newTagText,
          onValueChange = { newTagText = it },
          placeholder = "e.g., Travel, Yoga"
        )
      },
      confirmButton = {
        Button(
          onClick = {
            val clean = newTagText.trim()
            if (clean.isNotEmpty()) {
              onAddCustomOption(CustomOptionType.TAG, clean)
              customTags = customTags + clean
            }
            showAddTagDialog = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent, contentColor = Color.White)
        ) { Text("Add") }
      },
      dismissButton = { TextButton(onClick = { showAddTagDialog = false }) { Text("Cancel") } }
    )
  }
}

@Composable
private fun LevelPillMeterCard(
  title: String,
  level: Int?,
  onSelectLevel: (Int) -> Unit,
  modifier: Modifier = Modifier
) {
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography
  val statusText = when (level) {
    null -> "Tap 1–5"
    1 -> "Very Low"
    2 -> "Low"
    3 -> "Moderate"
    4 -> "High"
    else -> "Very High"
  }

  BloomSurfaceCard(tier = BloomSurfaceTier.WHITE, modifier = modifier) {
    Text(title, style = typography.titleSmall, color = colors.textHeadline)
    Text(statusText, style = typography.bodySmall, color = colors.primaryAction)
    Spacer(modifier = Modifier.height(8.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      for (i in 1..5) {
        val active = (level ?: 0) >= i
        Box(
          modifier = Modifier
            .weight(1f)
            .height(28.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) colors.primaryAccent else colors.surfaceCardTint)
            .border(1.dp, if (active) colors.primaryAction else colors.borderSubtle, RoundedCornerShape(8.dp))
            .clickable { onSelectLevel(i) },
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = i.toString(),
            style = typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (active) Color.White else colors.textMuted
          )
        }
      }
    }
  }
}

@Composable
private fun MiniCounterTile(
  label: String,
  value: Int,
  onDec: () -> Unit,
  onInc: () -> Unit,
  modifier: Modifier = Modifier
) {
  val colors = BloomTheme.colors
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = colors.surfaceCardTint,
    border = BorderStroke(1.dp, colors.borderSubtle),
    modifier = modifier
  ) {
    Column(
      modifier = Modifier.padding(10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      Text(label, style = BloomTheme.typography.bodySmall, color = colors.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("−", modifier = Modifier.clickable { onDec() }.padding(horizontal = 6.dp), style = BloomTheme.typography.titleMedium, color = colors.secondaryBrand)
        Text(value.toString(), style = BloomTheme.typography.titleMedium, color = colors.textHeadline)
        Text("+", modifier = Modifier.clickable { onInc() }.padding(horizontal = 6.dp), style = BloomTheme.typography.titleMedium, color = colors.secondaryBrand)
      }
    }
  }
}
