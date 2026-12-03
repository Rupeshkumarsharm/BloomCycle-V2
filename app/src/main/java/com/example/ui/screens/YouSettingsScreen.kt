package com.example.ui.screens

import android.Manifest
import android.graphics.Bitmap
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.CustomOptionType
import com.example.domain.model.RelationshipStatus
import com.example.domain.model.UserProfile
import com.example.notifications.BloomReminderScheduler
import com.example.ui.components.BloomBrandHeader
import com.example.ui.components.BloomChevronRow
import com.example.ui.components.BloomListDivider
import com.example.ui.components.BloomSurfaceCard
import com.example.ui.components.BloomSurfaceTier
import com.example.ui.components.BloomToggleRow
import com.example.ui.components.BotanicalDecorativeLayer
import com.example.ui.components.BotanicalMotif
import com.example.ui.components.BotanicalPlacement
import com.example.ui.components.CycleDatePickerDialog
import com.example.ui.components.PinSetupDialog
import com.example.ui.theme.BloomTheme
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.viewmodel.BloomUiState
import com.example.util.CycleDate
import com.example.util.ProfileAvatarStorage
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Screen 14: BloomCycle Settings & Preferences.
 * Matches `14_BloomCycle_Settings___Preferences.webp` and `Master design.md` Section 14,
 * while strictly keeping all data 100% offline (local Excel .xlsx backup/restore, local PIN,
 * distinct Hide Sensitive Information vs permanent OS FLAG_SECURE).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun YouSettingsScreen(
  uiState: BloomUiState,
  onSaveProfile: (UserProfile) -> Unit,
  onToggleFertileWindow: (Boolean) -> Unit,
  onSelectThemeMode: (String) -> Unit,
  onSetPin: (String) -> Unit,
  onDisablePin: () -> Unit,
  onLockNow: () -> Unit,
  onExportExcel: () -> Unit,
  onImportExcel: () -> Unit,
  onAddCustomOption: (CustomOptionType, String) -> Unit,
  onDeleteCustomOption: (Long) -> Unit,
  onClearAllData: () -> Unit,
  onOpenProfile: () -> Unit = {},
  onOpenReminders: () -> Unit = {},
  onToggleMasterNotifications: (Boolean) -> Unit = {},
  onToggleHideSensitiveInfo: (Boolean) -> Unit = {},
  onSelectLanguage: (String) -> Unit = {},
  onSelectUnitSystem: (String) -> Unit = {},
  onUpdateHealthGoal: (String) -> Unit = {},
  onOpenMenu: () -> Unit = {}
) {
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography
  val context = LocalContext.current
  val profile = uiState.profile
  val prefs = uiState.preferences

  var editProfileDialog by remember { mutableStateOf(false) }
  var showPinDialog by remember { mutableStateOf(false) }
  var showResetDialog by remember { mutableStateOf(false) }
  var showCyclePrefsDialog by remember { mutableStateOf(false) }
  var showGoalsDialog by remember { mutableStateOf(false) }
  var showLanguageDialog by remember { mutableStateOf(false) }
  var showUnitsDialog by remember { mutableStateOf(false) }
  var showAboutDialog by remember { mutableStateOf(false) }
  var showRateDialog by remember { mutableStateOf(false) }
  var showHelpDialog by remember { mutableStateOf(false) }
  var addCustomType by remember { mutableStateOf<CustomOptionType?>(null) }

  var avatarBitmap by remember(prefs.profileAvatarPath, prefs.profileAvatarUri) {
    mutableStateOf<Bitmap?>(null)
  }
  LaunchedEffect(prefs.profileAvatarPath, prefs.profileAvatarUri) {
    avatarBitmap = withContext(Dispatchers.IO) {
      ProfileAvatarStorage.loadAvatarBitmap(
        context = context,
        localPath = prefs.profileAvatarPath,
        persistedUri = prefs.profileAvatarUri
      )
    }
  }

  val notificationPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { granted ->
    if (granted) {
      onToggleMasterNotifications(true)
    } else {
      onOpenReminders()
    }
  }

  val screenPlacements = remember {
    listOf(
      BotanicalPlacement(
        motif = BotanicalMotif.TOP_RIGHT_BRANCH,
        alignment = Alignment.TopEnd,
        width = 132.dp,
        height = 148.dp,
        offsetX = 14.dp,
        offsetY = (-6).dp,
        alpha = 0.88f
      ),
      BotanicalPlacement(
        motif = BotanicalMotif.BOTTOM_LEFT_SPRAY,
        alignment = Alignment.BottomStart,
        width = 104.dp,
        height = 96.dp,
        offsetX = (-14).dp,
        offsetY = 12.dp,
        alpha = 0.72f
      ),
      BotanicalPlacement(
        motif = BotanicalMotif.BOTTOM_RIGHT_CLUSTER,
        alignment = Alignment.BottomEnd,
        width = 108.dp,
        height = 84.dp,
        offsetX = 12.dp,
        offsetY = 10.dp,
        alpha = 0.74f
      )
    )
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(colors.rootBackground)
      .testTag("screen_settings")
  ) {
    BotanicalDecorativeLayer(placements = screenPlacements)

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
        BloomBrandHeader(
          onMenuClick = onOpenMenu,
          onNotificationClick = onOpenReminders,
          showNotificationDot = prefs.masterNotificationsEnabled
        )
      }

      item {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = "Settings & Preferences",
            style = typography.headlineLarge.copy(fontFamily = PlayfairDisplayFontFamily),
            color = colors.textHeadline
          )
          Text(
            text = "Manage your local profile, privacy and app experience",
            style = typography.bodyMedium,
            color = colors.textMuted
          )
        }
      }

      if (!uiState.backupMessage.isNullOrBlank()) {
        item {
          Surface(
            shape = BloomTheme.shapes.card,
            color = colors.surfaceCardTint,
            border = BorderStroke(1.dp, colors.borderHover)
          ) {
            Text(
              text = uiState.backupMessage,
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              style = typography.bodyMedium,
              color = colors.textHeadline
            )
          }
        }
      }

      if (!uiState.backupError.isNullOrBlank()) {
        item {
          Surface(
            shape = BloomTheme.shapes.card,
            color = MaterialTheme.colorScheme.errorContainer
          ) {
            Text(
              text = uiState.backupError,
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              style = typography.bodyMedium,
              color = MaterialTheme.colorScheme.onErrorContainer
            )
          }
        }
      }

      // Hero My Profile card
      item {
        BloomSurfaceCard(
          tier = BloomSurfaceTier.WHITE,
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
          modifier = Modifier
            .clickable(onClick = onOpenProfile)
            .testTag("settings_my_profile_card")
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
          ) {
            val bmp = avatarBitmap
            Box(
              modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .border(2.dp, colors.borderHover, CircleShape)
                .background(colors.surfaceCardTint),
              contentAlignment = Alignment.Center
            ) {
              if (bmp != null) {
                Image(
                  bitmap = bmp.asImageBitmap(),
                  contentDescription = "Profile photo",
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize()
                )
              } else {
                Image(
                  painter = painterResource(id = R.drawable.avatar_default_bloom),
                  contentDescription = "Default profile avatar",
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize()
                )
              }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = "My Profile",
                style = typography.titleLarge.copy(fontFamily = PlayfairDisplayFontFamily),
                color = colors.textHeadline
              )
              val ageLabel = profile?.ageOn(uiState.currentDate)?.let { "Age $it" }
              val subtitleParts = buildList {
                profile?.name?.takeIf { it.isNotBlank() }?.let { add(it) }
                ageLabel?.let { add(it) }
                add("${uiState.analytics.totalCyclesCount} cycles")
              }
              Text(
                text = subtitleParts.joinToString(" • "),
                style = typography.bodySmall,
                color = colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }

            Icon(
              imageVector = Icons.Filled.ChevronRight,
              contentDescription = "Open My Profile",
              tint = colors.primaryAction,
              modifier = Modifier.size(22.dp)
            )
          }
        }
      }

      // Section 1: App & Tracking
      item {
        SettingsGroupHeader(
          icon = Icons.Filled.Timeline,
          title = "App & Tracking"
        )
      }
      item {
        BloomSurfaceCard(
          tier = BloomSurfaceTier.WHITE,
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
        ) {
          BloomToggleRow(
            title = "Reminders & Notifications",
            subtitle = "Period, fertile window, ovulation & daily log alerts",
            icon = Icons.Filled.NotificationsNone,
            checked = prefs.masterNotificationsEnabled,
            onCheckedChange = { enable ->
              if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !BloomReminderScheduler.hasNotificationPermission(context)
              ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
              } else {
                onToggleMasterNotifications(enable)
              }
            },
            onRowClick = onOpenReminders,
            testTag = "settings_reminders_switch",
            modifier = Modifier.testTag("settings_reminders_row")
          )
          BloomListDivider()
          BloomChevronRow(
            title = "Cycle & Tracking Preferences",
            subtitle = "Cycle length (${profile?.defaultCycleLength ?: 28}d), fertile window & custom items",
            icon = Icons.Filled.CalendarMonth,
            onClick = { showCyclePrefsDialog = true },
            modifier = Modifier.testTag("settings_cycle_prefs_row")
          )
          BloomListDivider()
          BloomChevronRow(
            title = "Health & Wellness Goals",
            subtitle = prefs.healthGoal.ifBlank { "Track sleep, mood, energy and daily wellness" },
            icon = Icons.Filled.Layers,
            onClick = { showGoalsDialog = true },
            modifier = Modifier.testTag("settings_goals_row")
          )
        }
      }

      // Section 2: Privacy & Security
      item {
        SettingsGroupHeader(
          icon = Icons.Filled.Security,
          title = "Privacy & Security"
        )
      }
      item {
        BloomSurfaceCard(
          tier = BloomSurfaceTier.WHITE,
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
        ) {
          BloomToggleRow(
            title = "App Lock (PIN / Biometrics)",
            subtitle = if (prefs.pinEnabled) {
              "Enabled • Offline PIN with device-lock recovery"
            } else {
              "Keep your local cycle journal private and secure"
            },
            icon = Icons.Filled.Lock,
            checked = prefs.pinEnabled,
            onCheckedChange = { enabled ->
              if (enabled) showPinDialog = true else onDisablePin()
            },
            testTag = "pin_toggle_switch"
          )

          if (prefs.pinEnabled) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(start = 48.dp, bottom = 8.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              OutlinedButton(
                onClick = onLockNow,
                shape = BloomTheme.shapes.pill,
                border = BorderStroke(1.dp, colors.borderHover),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                modifier = Modifier
                  .defaultMinSize(minHeight = 36.dp)
                  .testTag("lock_now_btn")
              ) {
                Text(
                  text = "Lock Now",
                  style = typography.labelMedium,
                  color = colors.primaryAction
                )
              }
            }
          }

          BloomListDivider()
          BloomToggleRow(
            title = "Hide Sensitive Information",
            subtitle = "Use discreet wording on-screen & in alerts (screen capture stays blocked)",
            icon = Icons.Filled.VisibilityOff,
            checked = prefs.hideSensitiveInfo,
            onCheckedChange = onToggleHideSensitiveInfo,
            testTag = "hide_sensitive_info_switch"
          )
          BloomListDivider()
          BloomChevronRow(
            title = "Change PIN",
            subtitle = if (prefs.pinEnabled) "Update your 4-digit BloomCycle PIN" else "Set up a 4-digit BloomCycle PIN",
            icon = Icons.Filled.Key,
            onClick = { showPinDialog = true },
            modifier = Modifier.testTag("settings_change_pin_row")
          )
        }
      }

      // Section 3: Data & Backup (100% Offline Excel .xlsx)
      item {
        SettingsGroupHeader(
          icon = Icons.Filled.Storage,
          title = "Data & Backup"
        )
      }
      item {
        BloomSurfaceCard(
          tier = BloomSurfaceTier.WHITE,
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
        ) {
          BloomChevronRow(
            title = "Offline Backup & Restore",
            subtitle = "Restore from a local Excel (.xlsx) workbook on your device",
            icon = Icons.Filled.FileUpload,
            onClick = onImportExcel,
            modifier = Modifier.testTag("import_excel_btn")
          )
          BloomListDivider()
          BloomChevronRow(
            title = "Export Data",
            subtitle = "Save your complete cycle and wellness logs as Excel (.xlsx)",
            icon = Icons.Filled.FileDownload,
            onClick = onExportExcel,
            modifier = Modifier.testTag("export_excel_btn")
          )
          BloomListDivider()
          BloomChevronRow(
            title = "Delete Data",
            subtitle = "Remove all local entries, profile, avatar & PIN permanently",
            icon = Icons.Filled.DeleteOutline,
            iconTint = MaterialTheme.colorScheme.error,
            titleColor = MaterialTheme.colorScheme.error,
            onClick = { showResetDialog = true },
            modifier = Modifier.testTag("clear_all_data_btn")
          )
        }
      }

      // Section 4: App Preferences
      item {
        SettingsGroupHeader(
          icon = Icons.Filled.Settings,
          title = "App Preferences"
        )
      }
      item {
        BloomSurfaceCard(
          tier = BloomSurfaceTier.WHITE,
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Box(
              modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(colors.surfaceCardTint),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Filled.Palette,
                contentDescription = null,
                tint = colors.primaryAction,
                modifier = Modifier.size(19.dp)
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Appearance",
                style = typography.titleSmall,
                color = colors.textHeadline
              )
              Text(
                text = "Light, Dark or System",
                style = typography.bodySmall,
                color = colors.textMuted
              )
            }
            AppearanceSegmentedPills(
              selectedMode = prefs.darkThemePreference,
              onSelect = onSelectThemeMode
            )
          }
          BloomListDivider()
          BloomChevronRow(
            title = "Language",
            subtitle = prefs.languageLabel,
            icon = Icons.Filled.Language,
            onClick = { showLanguageDialog = true },
            modifier = Modifier.testTag("settings_language_row")
          )
          BloomListDivider()
          BloomChevronRow(
            title = "Units",
            subtitle = if (prefs.unitSystem == "Imperial") {
              "Weight (lb), Height (ft/in)"
            } else {
              "Weight (kg), Height (cm)"
            },
            trailingValue = prefs.unitSystem,
            icon = Icons.Filled.Straighten,
            onClick = { showUnitsDialog = true },
            modifier = Modifier.testTag("settings_units_row")
          )
        }
      }

      // Section 5: About
      item {
        SettingsGroupHeader(
          icon = Icons.Filled.Info,
          title = "About"
        )
      }
      item {
        BloomSurfaceCard(
          tier = BloomSurfaceTier.WHITE,
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
        ) {
          BloomChevronRow(
            title = "About BloomCycle",
            trailingValue = "Version 1.0",
            icon = Icons.Filled.Info,
            onClick = { showAboutDialog = true },
            modifier = Modifier.testTag("settings_about_row")
          )
          BloomListDivider()
          BloomChevronRow(
            title = "Rate & Review",
            subtitle = "Help us improve BloomCycle",
            icon = Icons.Filled.StarOutline,
            onClick = { showRateDialog = true },
            modifier = Modifier.testTag("settings_rate_row")
          )
          BloomListDivider()
          BloomChevronRow(
            title = "Help & Support",
            subtitle = "Offline FAQ, PIN recovery & Excel backups",
            icon = Icons.Filled.HelpOutline,
            onClick = { showHelpDialog = true },
            modifier = Modifier.testTag("settings_help_row")
          )
        }
      }
    }
  }

  // Dialogs
  if (editProfileDialog) {
    EditProfileDialog(
      initialProfile = profile,
      today = uiState.currentDate,
      onDismiss = { editProfileDialog = false },
      onSave = {
        onSaveProfile(it)
        editProfileDialog = false
      }
    )
  }

  if (showPinDialog) {
    PinSetupDialog(
      onDismiss = { showPinDialog = false },
      onPinConfirmed = {
        onSetPin(it)
        showPinDialog = false
      }
    )
  }

  if (showCyclePrefsDialog) {
    AlertDialog(
      onDismissRequest = { showCyclePrefsDialog = false },
      title = {
        Text(
          text = "Cycle & Tracking Preferences",
          style = typography.headlineSmall.copy(fontFamily = PlayfairDisplayFontFamily)
        )
      },
      text = {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Show estimated fertile window", style = typography.titleSmall)
              Text(
                text = "Displays estimated fertile days & ovulation marker on Calendar",
                style = typography.bodySmall,
                color = colors.textMuted
              )
            }
            Switch(
              checked = prefs.showFertileWindow,
              onCheckedChange = onToggleFertileWindow,
              modifier = Modifier.testTag("fertile_toggle_switch")
            )
          }

          BloomListDivider()

          Text("Custom Moods, Symptoms & Tags", style = typography.titleSmall)
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            OutlinedButton(onClick = { addCustomType = CustomOptionType.MOOD }) {
              Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Mood")
            }
            OutlinedButton(onClick = { addCustomType = CustomOptionType.SYMPTOM }) {
              Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Symptom")
            }
            OutlinedButton(onClick = { addCustomType = CustomOptionType.TAG }) {
              Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Tag")
            }
          }

          if (uiState.customOptions.isNotEmpty()) {
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              uiState.customOptions.forEach { opt ->
                InputChip(
                  selected = false,
                  onClick = { onDeleteCustomOption(opt.id) },
                  label = { Text("${opt.label} (${opt.type.name.lowercase()})") },
                  trailingIcon = {
                    Icon(
                      Icons.Filled.Close,
                      contentDescription = "Remove ${opt.label}",
                      modifier = Modifier.size(16.dp)
                    )
                  }
                )
              }
            }
          } else {
            Text(
              text = "No custom items added yet.",
              style = typography.bodySmall,
              color = colors.textMuted
            )
          }

          BloomListDivider()
          OutlinedButton(
            onClick = {
              showCyclePrefsDialog = false
              editProfileDialog = true
            },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("edit_profile_btn")
          ) {
            Text("Edit Default Cycle Length & Profile")
          }
        }
      },
      confirmButton = {
        Button(onClick = { showCyclePrefsDialog = false }) { Text("Done") }
      }
    )
  }

  val customDialogType = addCustomType
  if (customDialogType != null) {
    var label by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { addCustomType = null },
      title = { Text("Add custom ${customDialogType.name.lowercase()}") },
      text = {
        OutlinedTextField(
          value = label,
          onValueChange = { label = it },
          label = { Text("Label") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )
      },
      confirmButton = {
        Button(
          onClick = {
            if (label.trim().isNotEmpty()) onAddCustomOption(customDialogType, label.trim())
            addCustomType = null
          },
          enabled = label.trim().isNotEmpty()
        ) { Text("Add") }
      },
      dismissButton = {
        OutlinedButton(onClick = { addCustomType = null }) { Text("Cancel") }
      }
    )
  }

  if (showGoalsDialog) {
    var goalText by remember(prefs.healthGoal) { mutableStateOf(prefs.healthGoal) }
    AlertDialog(
      onDismissRequest = { showGoalsDialog = false },
      title = {
        Text(
          text = "Health & Wellness Goal",
          style = typography.headlineSmall.copy(fontFamily = PlayfairDisplayFontFamily)
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = goalText,
            onValueChange = { goalText = it.take(120) },
            label = { Text("Personal goal") },
            modifier = Modifier.fillMaxWidth()
          )
          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(
              "Stay Regular & Healthy",
              "Reduce Cramps & Stress",
              "Improve Sleep Consistency",
              "Track Energy & Fitness"
            ).forEach { suggestion ->
              FilterChip(
                selected = goalText == suggestion,
                onClick = { goalText = suggestion },
                label = { Text(suggestion) }
              )
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onUpdateHealthGoal(goalText.trim().ifEmpty { "Stay Regular & Healthy" })
            showGoalsDialog = false
          }
        ) { Text("Save") }
      },
      dismissButton = {
        OutlinedButton(onClick = { showGoalsDialog = false }) { Text("Cancel") }
      }
    )
  }

  if (showLanguageDialog) {
    val languages = listOf("English", "English (India)", "English (UK)")
    AlertDialog(
      onDismissRequest = { showLanguageDialog = false },
      title = { Text("Language") },
      text = {
        Column {
          languages.forEach { lang ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  onSelectLanguage(lang)
                  showLanguageDialog = false
                }
                .padding(vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              RadioButton(
                selected = prefs.languageLabel == lang,
                onClick = {
                  onSelectLanguage(lang)
                  showLanguageDialog = false
                }
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(lang, style = typography.bodyMedium)
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showLanguageDialog = false }) { Text("Close") }
      }
    )
  }

  if (showUnitsDialog) {
    val units = listOf(
      "Metric" to "Weight (kg), Height (cm)",
      "Imperial" to "Weight (lb), Height (ft/in)"
    )
    AlertDialog(
      onDismissRequest = { showUnitsDialog = false },
      title = { Text("Measurement Units") },
      text = {
        Column {
          units.forEach { (unitKey, desc) ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  onSelectUnitSystem(unitKey)
                  showUnitsDialog = false
                }
                .padding(vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              RadioButton(
                selected = prefs.unitSystem == unitKey,
                onClick = {
                  onSelectUnitSystem(unitKey)
                  showUnitsDialog = false
                }
              )
              Spacer(modifier = Modifier.width(8.dp))
              Column {
                Text(unitKey, style = typography.titleSmall)
                Text(desc, style = typography.bodySmall, color = colors.textMuted)
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showUnitsDialog = false }) { Text("Close") }
      }
    )
  }

  if (showAboutDialog) {
    AlertDialog(
      onDismissRequest = { showAboutDialog = false },
      title = {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Image(
            painter = painterResource(id = R.drawable.bloomcycle_emblem_trimmed),
            contentDescription = "BloomCycle Emblem",
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(72.dp)
          )
          Text(
            text = "BloomCycle",
            style = typography.headlineSmall.copy(fontFamily = PlayfairDisplayFontFamily)
          )
        }
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Version 1.0 • 100% Offline Menstrual Wellness Journal",
            style = typography.labelLarge,
            color = colors.primaryAction
          )
          Text(
            text = "BloomCycle operates strictly on your device with zero network permissions, zero cloud accounts, zero ads, and zero third-party analytics. Your cycle history, wellness logs, profile photo, and PIN never leave your phone.",
            style = typography.bodySmall,
            color = colors.textBody
          )
          Text(
            text = "Typography: Playfair Display & Plus Jakarta Sans (SIL Open Font License 1.1).",
            style = typography.bodySmall,
            color = colors.textMuted
          )
        }
      },
      confirmButton = {
        Button(onClick = { showAboutDialog = false }) { Text("Close") }
      }
    )
  }

  if (showRateDialog) {
    AlertDialog(
      onDismissRequest = { showRateDialog = false },
      title = { Text("Rate & Review BloomCycle") },
      text = {
        Text(
          text = "Because BloomCycle is 100% offline with zero network permissions, it never opens external trackers or prompts. You can share a review directly on Google Play whenever you are online.",
          style = typography.bodyMedium
        )
      },
      confirmButton = {
        Button(onClick = { showRateDialog = false }) { Text("Got it") }
      }
    )
  }

  if (showHelpDialog) {
    AlertDialog(
      onDismissRequest = { showHelpDialog = false },
      title = { Text("Offline Help & Support") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "• Forgot PIN? Tap 'Forgot PIN?' on the lock screen to verify using your phone's fingerprint, face, or screen-lock credentials and set a new PIN without losing any logged data.",
            style = typography.bodySmall
          )
          Text(
            text = "• Moving to a new phone? Export an Excel (.xlsx) backup from Data & Backup, copy it to your new device, and restore via Offline Backup & Restore.",
            style = typography.bodySmall
          )
          Text(
            text = "• Estimates are informational wellness projections based solely on your logged history and are not medical advice.",
            style = typography.bodySmall,
            color = colors.textMuted
          )
        }
      },
      confirmButton = {
        Button(onClick = { showHelpDialog = false }) { Text("Close") }
      }
    )
  }

  if (showResetDialog) {
    AlertDialog(
      onDismissRequest = { showResetDialog = false },
      title = { Text("Delete all local data?") },
      text = {
        Text("This permanently erases your profile, avatar, logged entries, custom tags, reminders, and PIN from this device. Export an Excel (.xlsx) backup first if you want to keep a copy.")
      },
      confirmButton = {
        Button(
          onClick = {
            showResetDialog = false
            onClearAllData()
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) {
          Text("Erase Everything")
        }
      },
      dismissButton = {
        OutlinedButton(onClick = { showResetDialog = false }) { Text("Cancel") }
      }
    )
  }
}

@Composable
private fun SettingsGroupHeader(
  icon: ImageVector,
  title: String
) {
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
private fun AppearanceSegmentedPills(
  selectedMode: String,
  onSelect: (String) -> Unit
) {
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography
  val options = listOf("LIGHT" to "Light", "DARK" to "Dark", "SYSTEM" to "System")

  Surface(
    shape = BloomTheme.shapes.pill,
    color = colors.surfaceCardTint,
    border = BorderStroke(1.dp, colors.borderSubtle)
  ) {
    Row(
      modifier = Modifier.padding(3.dp),
      horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
      options.forEach { (key, label) ->
        val active = selectedMode == key
        Surface(
          shape = BloomTheme.shapes.pill,
          color = if (active) colors.primaryAccent else Color.Transparent,
          modifier = Modifier
            .clip(BloomTheme.shapes.pill)
            .clickable { onSelect(key) }
            .testTag("theme_mode_${key.lowercase()}")
        ) {
          Text(
            text = label,
            style = typography.labelSmall.copy(
              fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (active) Color.White else colors.secondaryBrand,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun EditProfileDialog(
  initialProfile: UserProfile?,
  today: CycleDate,
  onDismiss: () -> Unit,
  onSave: (UserProfile) -> Unit,
  useDialogWrapper: Boolean = true
) {
  var name by remember { mutableStateOf(initialProfile?.name.orEmpty()) }
  var dob by remember { mutableStateOf(initialProfile?.dob) }
  var relStatus by remember { mutableStateOf(initialProfile?.relationshipStatus ?: RelationshipStatus.PREFER_NOT_TO_SAY) }
  var customRel by remember { mutableStateOf(initialProfile?.customRelationshipLabel.orEmpty()) }
  var cycleLen by remember { mutableIntStateOf(initialProfile?.defaultCycleLength ?: 28) }
  var showDobPicker by remember { mutableStateOf(false) }

  val titleContent: @Composable () -> Unit = { Text("Edit local profile") }
  val bodyContent: @Composable () -> Unit = {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .testTag("edit_profile_dialog_scroll"),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        label = { Text("Name") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          val selectedDob = dob
          Text(
            text = "DOB: ${selectedDob?.mediumLabel() ?: "Not set"}",
            style = MaterialTheme.typography.bodyMedium
          )
          Text(
            text = selectedDob?.let { "Age: ${it.ageOn(today)}" } ?: "Optional — used for age trends",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary
          )
        }
        TextButton(onClick = { showDobPicker = true }) {
          Icon(Icons.Filled.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text(if (dob == null) "Set" else "Change")
        }
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text("Default cycle: ${cycleLen}d", style = MaterialTheme.typography.bodyMedium)
        Row {
          OutlinedButton(onClick = { if (cycleLen > 20) cycleLen-- }) { Text("-") }
          Spacer(modifier = Modifier.width(6.dp))
          OutlinedButton(onClick = { if (cycleLen < 45) cycleLen++ }) { Text("+") }
        }
      }
      Text("Relationship status (optional)", style = MaterialTheme.typography.labelLarge)
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        RelationshipStatus.entries.forEach { status ->
          FilterChip(
            selected = relStatus == status,
            onClick = { relStatus = status },
            label = { Text(status.label) },
            modifier = Modifier.testTag("edit_profile_rel_${status.name.lowercase()}")
          )
        }
      }
      if (relStatus == RelationshipStatus.CUSTOM) {
        OutlinedTextField(
          value = customRel,
          onValueChange = { customRel = it },
          label = { Text("Custom status") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("edit_profile_custom_relationship_input")
        )
      }
    }
  }
  val confirmAction: @Composable () -> Unit = {
    Button(
      onClick = {
        onSave(
          UserProfile(
            id = initialProfile?.id ?: UUID.randomUUID().toString(),
            name = name.trim().ifEmpty { "Bloom User" },
            dob = dob,
            relationshipStatus = relStatus,
            customRelationshipLabel = customRel.trim(),
            defaultCycleLength = cycleLen,
            createdAtMillis = initialProfile?.createdAtMillis ?: System.currentTimeMillis()
          )
        )
      },
      modifier = Modifier.testTag("edit_profile_save_btn")
    ) { Text("Save") }
  }
  val dismissAction: @Composable () -> Unit = {
    OutlinedButton(
      onClick = onDismiss,
      modifier = Modifier.testTag("edit_profile_cancel_btn")
    ) { Text("Cancel") }
  }

  if (useDialogWrapper) {
    AlertDialog(
      onDismissRequest = onDismiss,
      title = titleContent,
      text = bodyContent,
      confirmButton = confirmAction,
      dismissButton = dismissAction
    )
  } else {
    Surface(
      modifier = Modifier
        .widthIn(min = 280.dp, max = 560.dp)
        .padding(16.dp),
      shape = RoundedCornerShape(28.dp),
      color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
      Column(
        modifier = Modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        titleContent()
        Box(modifier = Modifier.weight(1f, fill = false)) {
          bodyContent()
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
        ) {
          dismissAction()
          confirmAction()
        }
      }
    }
  }

  if (showDobPicker) {
    CycleDatePickerDialog(
      title = "Date of Birth",
      initialDate = dob ?: CycleDate(1998, 1, 1),
      minYear = 1945,
      maxYear = today.year - 10,
      maxDate = today.minusDays(365 * 10),
      onDismiss = { showDobPicker = false },
      onDateSelected = {
        dob = it
        showDobPicker = false
      }
    )
  }
}
