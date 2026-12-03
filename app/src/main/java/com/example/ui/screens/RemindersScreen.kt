package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppPreferences
import com.example.notifications.BloomReminderScheduler
import com.example.ui.components.BloomBrandHeader
import com.example.ui.components.BloomChevronRow
import com.example.ui.components.BloomListDivider
import com.example.ui.components.BloomSurfaceCard
import com.example.ui.components.BloomSurfaceTier
import com.example.ui.components.BloomToggleRow
import com.example.ui.components.BotanicalDecorativeLayer
import com.example.ui.components.BotanicalPresets
import com.example.ui.theme.BloomTheme
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.viewmodel.BloomUiState

/**
 * Screen 16: Reminders & Notifications.
 * Matches `16_BloomCycle_Reminder_Settings.webp` and `Master design.md` Section 16,
 * wired to real offline Android AlarmManager + NotificationChannel scheduling,
 * Android 13+ runtime POST_NOTIFICATIONS permission, and immediate Master Switch cancellation.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RemindersScreen(
  uiState: BloomUiState,
  onBack: () -> Unit,
  onUpdateReminders: ((AppPreferences) -> AppPreferences) -> Unit
) {
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography
  val context = LocalContext.current
  val prefs = uiState.preferences

  var hasPermission by remember {
    mutableStateOf(BloomReminderScheduler.hasNotificationPermission(context))
  }
  var permissionDeniedOnce by remember { mutableStateOf(false) }
  var showMedicationDialog by remember { mutableStateOf(false) }
  var showSoundDialog by remember { mutableStateOf(false) }

  val permissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { granted ->
    hasPermission = granted
    if (granted) {
      permissionDeniedOnce = false
      onUpdateReminders { it.copy(masterNotificationsEnabled = true) }
    } else {
      permissionDeniedOnce = true
      onUpdateReminders { it.copy(masterNotificationsEnabled = false) }
    }
  }

  val masterOn = prefs.masterNotificationsEnabled

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(colors.rootBackground)
      .testTag("screen_reminders")
  ) {
    BotanicalDecorativeLayer(placements = BotanicalPresets.HeaderAndFooterSubtle)

    LazyColumn(
      modifier = Modifier
        .align(Alignment.TopCenter)
        .widthIn(max = 680.dp)
        .fillMaxSize(),
      contentPadding = PaddingValues(
        start = BloomTheme.spacing.screenMargin,
        end = BloomTheme.spacing.screenMargin,
        top = 4.dp,
        bottom = 28.dp
      ),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      item {
        BloomBrandHeader(onBackClick = onBack)
      }

      item {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = "Reminders & Notifications",
            style = typography.headlineLarge.copy(fontFamily = PlayfairDisplayFontFamily),
            color = colors.textHeadline
          )
          Text(
            text = "Stay on track with personalized local reminders",
            style = typography.bodyMedium,
            color = colors.textMuted
          )
        }
      }

      if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        (permissionDeniedOnce || masterOn)
      ) {
        item {
          Surface(
            shape = BloomTheme.shapes.card,
            color = colors.surfaceCardTint,
            border = BorderStroke(1.dp, colors.borderHover),
            modifier = Modifier.testTag("reminders_permission_banner")
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = null,
                tint = colors.primaryAction
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Notification permission required",
                  style = typography.titleSmall,
                  color = colors.textHeadline
                )
                Text(
                  text = "Allow Android notifications so BloomCycle can alert you offline.",
                  style = typography.bodySmall,
                  color = colors.textMuted
                )
              }
              TextButton(
                onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                modifier = Modifier.testTag("reminders_grant_permission_btn")
              ) {
                Text("Allow", color = colors.primaryAction)
              }
            }
          }
        }
      }

      // Master Notifications Card
      item {
        BloomSurfaceCard(
          tier = BloomSurfaceTier.WHITE,
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
        ) {
          BloomToggleRow(
            title = "Master Notifications",
            subtitle = if (masterOn) {
              "Active • Local alarms scheduled on this device"
            } else {
              "Turn all BloomCycle notifications on or off"
            },
            icon = Icons.Filled.NotificationsActive,
            checked = masterOn,
            onCheckedChange = { enable ->
              if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !BloomReminderScheduler.hasNotificationPermission(context)
              ) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
              } else {
                onUpdateReminders { it.copy(masterNotificationsEnabled = enable) }
              }
            },
            testTag = "reminders_master_switch"
          )
        }
      }

      // Cycle Reminders Section
      item {
        ReminderSectionHeading(icon = Icons.Filled.CalendarMonth, title = "Cycle Reminders")
      }
      item {
        BloomSurfaceCard(
          tier = BloomSurfaceTier.WHITE,
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
        ) {
          ReminderRowWithTiming(
            icon = Icons.Filled.WaterDrop,
            title = "Period Reminder",
            subtitle = "Get notified before your period starts",
            selectedOption = prefs.periodReminderTiming,
            options = listOf("1 day before", "2 days before", "3 days before", "On the day"),
            checked = prefs.periodReminderEnabled,
            enabled = masterOn,
            switchTestTag = "rem_period_switch",
            onOptionSelected = { opt -> onUpdateReminders { it.copy(periodReminderTiming = opt) } },
            onCheckedChange = { v -> onUpdateReminders { it.copy(periodReminderEnabled = v) } }
          )
          BloomListDivider()
          ReminderRowWithTiming(
            icon = Icons.Filled.LocalFlorist,
            title = "Ovulation Reminder",
            subtitle = "Know your likely ovulation day",
            selectedOption = prefs.ovulationReminderTiming,
            options = listOf("On the day", "1 day before", "2 days before"),
            checked = prefs.ovulationReminderEnabled,
            enabled = masterOn,
            switchTestTag = "rem_ovulation_switch",
            onOptionSelected = { opt -> onUpdateReminders { it.copy(ovulationReminderTiming = opt) } },
            onCheckedChange = { v -> onUpdateReminders { it.copy(ovulationReminderEnabled = v) } }
          )
          BloomListDivider()
          ReminderRowWithTiming(
            icon = Icons.Filled.Spa,
            title = "Fertile Window Reminder",
            subtitle = "Get alerts for your fertile window",
            selectedOption = prefs.fertileWindowReminderTiming,
            options = listOf("1 day before", "2 days before", "On the day"),
            checked = prefs.fertileWindowReminderEnabled,
            enabled = masterOn,
            switchTestTag = "rem_fertile_switch",
            onOptionSelected = { opt -> onUpdateReminders { it.copy(fertileWindowReminderTiming = opt) } },
            onCheckedChange = { v -> onUpdateReminders { it.copy(fertileWindowReminderEnabled = v) } }
          )
          BloomListDivider()
          ReminderRowWithTiming(
            icon = Icons.Filled.Refresh,
            title = "Cycle End Reminder",
            subtitle = "A reminder when your current period ends",
            selectedOption = prefs.cycleEndReminderTiming,
            options = listOf("On the day", "1 day before"),
            checked = prefs.cycleEndReminderEnabled,
            enabled = masterOn,
            switchTestTag = "rem_cycle_end_switch",
            onOptionSelected = { opt -> onUpdateReminders { it.copy(cycleEndReminderTiming = opt) } },
            onCheckedChange = { v -> onUpdateReminders { it.copy(cycleEndReminderEnabled = v) } }
          )
        }
      }

      // Daily & Wellness Reminders Section
      item {
        ReminderSectionHeading(icon = Icons.Filled.FavoriteBorder, title = "Daily & Wellness Reminders")
      }
      item {
        BloomSurfaceCard(
          tier = BloomSurfaceTier.WHITE,
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
        ) {
          ReminderRowWithTiming(
            icon = Icons.Filled.Edit,
            title = "Daily Log Reminder",
            subtitle = "A gentle nudge to log your mood, symptoms and flow",
            selectedOption = prefs.dailyLogReminderTime,
            options = listOf("9:00 AM", "7:00 PM", "8:00 PM", "9:00 PM", "10:00 PM"),
            checked = prefs.dailyLogReminderEnabled,
            enabled = masterOn,
            switchTestTag = "rem_daily_log_switch",
            onOptionSelected = { opt -> onUpdateReminders { it.copy(dailyLogReminderTime = opt) } },
            onCheckedChange = { v -> onUpdateReminders { it.copy(dailyLogReminderEnabled = v) } }
          )
          BloomListDivider()
          // Medication Reminder row with custom label/time dialog + toggle
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .defaultMinSize(minHeight = 58.dp)
              .clickable(enabled = masterOn) { showMedicationDialog = true }
              .padding(horizontal = 4.dp, vertical = 6.dp)
              .testTag("rem_medication_row"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            ReminderIconCircle(Icons.Filled.Medication, enabled = masterOn)
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Medication Reminder",
                style = typography.titleSmall,
                color = if (masterOn) colors.textHeadline else colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = if (prefs.medicationReminderNote.isNotBlank()) {
                  "${prefs.medicationReminderNote} • ${prefs.medicationReminderTime}"
                } else {
                  "Remind yourself to take medicines (e.g., for cramps)"
                },
                style = typography.bodySmall,
                color = colors.textMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
              )
            }
            Text(
              text = if (prefs.medicationReminderNote.isNotBlank()) prefs.medicationReminderTime else "Add",
              style = typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
              color = if (masterOn) colors.primaryAction else colors.textMuted
            )
            Switch(
              checked = prefs.medicationReminderEnabled,
              onCheckedChange = { v ->
                if (v && prefs.medicationReminderNote.isBlank()) {
                  showMedicationDialog = true
                }
                onUpdateReminders { it.copy(medicationReminderEnabled = v) }
              },
              enabled = masterOn,
              colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = colors.primaryAccent,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = colors.borderHover.copy(alpha = 0.65f),
                uncheckedBorderColor = colors.borderSubtle
              ),
              modifier = Modifier.testTag("rem_medication_switch")
            )
          }
          BloomListDivider()
          ReminderRowWithTiming(
            icon = Icons.Filled.WaterDrop,
            title = "Hydration Reminder",
            subtitle = "Stay hydrated, especially during your period",
            selectedOption = prefs.hydrationReminderInterval,
            options = listOf("Every 2 hours", "Every 3 hours", "Every 4 hours"),
            checked = prefs.hydrationReminderEnabled,
            enabled = masterOn,
            switchTestTag = "rem_hydration_switch",
            onOptionSelected = { opt -> onUpdateReminders { it.copy(hydrationReminderInterval = opt) } },
            onCheckedChange = { v -> onUpdateReminders { it.copy(hydrationReminderEnabled = v) } }
          )
          BloomListDivider()
          ReminderRowWithTiming(
            icon = Icons.Filled.Spa,
            title = "Self-Care Reminder",
            subtitle = "Quick wellness tips, rest, and self-care nudges",
            selectedOption = prefs.selfCareReminderFrequency,
            options = listOf("Daily", "Every 2 days", "Weekly"),
            checked = prefs.selfCareReminderEnabled,
            enabled = masterOn,
            switchTestTag = "rem_self_care_switch",
            onOptionSelected = { opt -> onUpdateReminders { it.copy(selfCareReminderFrequency = opt) } },
            onCheckedChange = { v -> onUpdateReminders { it.copy(selfCareReminderEnabled = v) } }
          )
        }
      }

      // Notification Preferences Section
      item {
        ReminderSectionHeading(icon = Icons.Filled.Settings, title = "Notification Preferences")
      }
      item {
        BloomSurfaceCard(
          tier = BloomSurfaceTier.WHITE,
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
        ) {
          BloomChevronRow(
            title = "Notification Sound",
            trailingValue = prefs.notificationSound,
            icon = Icons.Filled.VolumeUp,
            onClick = { showSoundDialog = true },
            modifier = Modifier.testTag("rem_sound_row")
          )
          BloomListDivider()
          BloomToggleRow(
            title = "Vibration",
            icon = Icons.Filled.Vibration,
            checked = prefs.notificationVibration,
            onCheckedChange = { v -> onUpdateReminders { it.copy(notificationVibration = v) } },
            testTag = "rem_vibration_switch"
          )
          BloomListDivider()
          BloomToggleRow(
            title = "Show on Lock Screen",
            subtitle = "Show cycle reminders on your lock screen",
            icon = Icons.Filled.Lock,
            checked = prefs.showNotificationsOnLockScreen,
            onCheckedChange = { v -> onUpdateReminders { it.copy(showNotificationsOnLockScreen = v) } },
            testTag = "rem_lockscreen_switch"
          )
          BloomListDivider()
          BloomToggleRow(
            title = "Hide Sensitive Content",
            subtitle = "Keep period, ovulation and fertile details private in notifications",
            icon = Icons.Filled.VisibilityOff,
            checked = prefs.hideSensitiveNotificationContent,
            onCheckedChange = { v -> onUpdateReminders { it.copy(hideSensitiveNotificationContent = v) } },
            testTag = "rem_hide_sensitive_switch"
          )
        }
      }

      // Bottom informational note card
      item {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = colors.surfaceCardTint,
          border = BorderStroke(1.dp, colors.borderSubtle),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Icon(
              imageVector = Icons.Filled.Info,
              contentDescription = null,
              tint = colors.primaryAction,
              modifier = Modifier.size(18.dp)
            )
            Text(
              text = "Note: Reminders are scheduled locally from your cycle data and automatically recalculate after restarts, timezone changes, or new period logs.",
              style = typography.bodySmall,
              color = colors.textBody
            )
          }
        }
      }
    }
  }

  if (showMedicationDialog) {
    var medName by remember(prefs.medicationReminderNote) { mutableStateOf(prefs.medicationReminderNote) }
    var medTime by remember(prefs.medicationReminderTime) { mutableStateOf(prefs.medicationReminderTime) }
    val times = listOf("8:00 AM", "9:00 AM", "12:00 PM", "6:00 PM", "9:00 PM")

    AlertDialog(
      onDismissRequest = { showMedicationDialog = false },
      title = { Text("Medication Reminder") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = medName,
            onValueChange = { medName = it.take(60) },
            label = { Text("Medication or supplement name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
          Text("Reminder time", style = typography.labelLarge)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            times.forEach { t ->
              FilterChip(
                selected = medTime == t,
                onClick = { medTime = t },
                label = { Text(t) }
              )
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onUpdateReminders {
              it.copy(
                medicationReminderEnabled = true,
                medicationReminderNote = medName.trim().ifEmpty { "Scheduled Medication" },
                medicationReminderTime = medTime
              )
            }
            showMedicationDialog = false
          }
        ) { Text("Save") }
      },
      dismissButton = {
        OutlinedButton(onClick = { showMedicationDialog = false }) { Text("Cancel") }
      }
    )
  }

  if (showSoundDialog) {
    val sounds = listOf("BloomCycle Chime", "Soft Petal", "System Default", "Silent")
    AlertDialog(
      onDismissRequest = { showSoundDialog = false },
      title = { Text("Notification Sound") },
      text = {
        Column {
          sounds.forEach { sound ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  onUpdateReminders { it.copy(notificationSound = sound) }
                  showSoundDialog = false
                }
                .padding(vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              RadioButton(
                selected = prefs.notificationSound == sound,
                onClick = {
                  onUpdateReminders { it.copy(notificationSound = sound) }
                  showSoundDialog = false
                }
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(sound, style = typography.bodyMedium)
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showSoundDialog = false }) { Text("Close") }
      }
    )
  }
}

@Composable
private fun ReminderSectionHeading(icon: ImageVector, title: String) {
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = 4.dp, start = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = colors.primaryAction,
      modifier = Modifier.size(18.dp)
    )
    Text(
      text = title,
      style = typography.titleMedium.copy(
        fontFamily = PlayfairDisplayFontFamily,
        fontWeight = FontWeight.Bold
      ),
      color = colors.textHeadline
    )
  }
}

@Composable
private fun ReminderIconCircle(icon: ImageVector, enabled: Boolean) {
  val colors = BloomTheme.colors
  Box(
    modifier = Modifier
      .size(34.dp)
      .clip(CircleShape)
      .background(colors.surfaceCardTint),
    contentAlignment = Alignment.Center
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = if (enabled) colors.primaryAction else colors.textMuted,
      modifier = Modifier.size(18.dp)
    )
  }
}

@Composable
private fun ReminderRowWithTiming(
  icon: ImageVector,
  title: String,
  subtitle: String,
  selectedOption: String,
  options: List<String>,
  checked: Boolean,
  enabled: Boolean,
  switchTestTag: String,
  onOptionSelected: (String) -> Unit,
  onCheckedChange: (Boolean) -> Unit
) {
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography
  var menuExpanded by remember { mutableStateOf(false) }

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .defaultMinSize(minHeight = 60.dp)
      .padding(horizontal = 4.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    ReminderIconCircle(icon, enabled = enabled)
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
      Text(
        text = title,
        style = typography.titleSmall,
        color = if (enabled) colors.textHeadline else colors.textMuted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      Text(
        text = subtitle,
        style = typography.bodySmall,
        color = colors.textMuted,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
      )
      Box {
        Surface(
          shape = BloomTheme.shapes.pill,
          color = colors.surfaceCardTint,
          border = BorderStroke(1.dp, colors.borderSubtle),
          modifier = Modifier
            .clip(BloomTheme.shapes.pill)
            .clickable(enabled = enabled) { menuExpanded = true }
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
          ) {
            Text(
              text = selectedOption,
              style = typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = if (enabled) colors.secondaryBrand else colors.textMuted
            )
            Icon(
              imageVector = Icons.Filled.KeyboardArrowDown,
              contentDescription = "Choose timing for $title",
              tint = if (enabled) colors.secondaryBrand else colors.textMuted,
              modifier = Modifier.size(14.dp)
            )
          }
        }
        DropdownMenu(
          expanded = menuExpanded,
          onDismissRequest = { menuExpanded = false }
        ) {
          options.forEach { option ->
            DropdownMenuItem(
              text = { Text(option) },
              onClick = {
                menuExpanded = false
                onOptionSelected(option)
              }
            )
          }
        }
      }
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      enabled = enabled,
      colors = SwitchDefaults.colors(
        checkedThumbColor = Color.White,
        checkedTrackColor = colors.primaryAccent,
        uncheckedThumbColor = Color.White,
        uncheckedTrackColor = colors.borderHover.copy(alpha = 0.65f),
        uncheckedBorderColor = colors.borderSubtle
      ),
      modifier = Modifier.testTag(switchTestTag)
    )
  }
}
