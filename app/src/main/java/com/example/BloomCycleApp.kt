package com.example

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.ImportMode
import com.example.ui.components.BloomBottomNavigationBar
import com.example.ui.components.BloomBrandHeader
import com.example.ui.components.BloomNavigationRail
import com.example.ui.components.BloomSectionHeading
import com.example.ui.components.BloomSurfaceCard
import com.example.ui.components.BloomSurfaceTier
import com.example.ui.components.PinLockOverlay
import com.example.ui.navigation.BottomNavDestination
import com.example.ui.navigation.CalendarRoute
import com.example.ui.navigation.CycleDetailsRoute
import com.example.ui.navigation.DailyLogRoute
import com.example.ui.navigation.HistoryRoute
import com.example.ui.navigation.HomeRoute
import com.example.ui.navigation.InsightsRoute
import com.example.ui.navigation.ProfileRoute
import com.example.ui.navigation.RemindersRoute
import com.example.ui.navigation.SettingsRoute
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.CycleDetailsShellScreen
import com.example.ui.screens.CycleHistoryShellScreen
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.LogScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.TodayDashboardScreen
import com.example.ui.screens.YouSettingsScreen
import com.example.ui.theme.BloomCycleTheme
import com.example.ui.theme.BloomTheme
import com.example.ui.viewmodel.BloomUiState
import com.example.ui.viewmodel.MainViewModel
import com.example.util.CycleDate
import com.example.util.DeviceAuthPlan
import com.example.util.DeviceAuthRecoveryHelper

private const val XLSX_MIME = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"

object ScreenSecurityPolicy {
  fun isSensitiveScreen(uiState: BloomUiState, onboardingStep: Int): Boolean {
    if (!uiState.isLoaded) return true
    if (uiState.onboardingCompleted) return true
    if (uiState.pendingImportPreview != null) return true
    return onboardingStep >= 1
  }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
  is Activity -> this
  is ContextWrapper -> baseContext.findActivity()
  else -> null
}

@Composable
fun BloomCycleApp(viewModel: MainViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  var onboardingStep by remember { mutableIntStateOf(0) }

  val isSensitive = ScreenSecurityPolicy.isSensitiveScreen(uiState, onboardingStep)
  SideEffect {
    val window = context.findActivity()?.window ?: return@SideEffect
    if (isSensitive) {
      window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
    } else {
      window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
    }
  }

  val exportLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument(XLSX_MIME)
  ) { uri ->
    if (uri != null) {
      viewModel.exportToExcelUri(context, uri)
    } else {
      viewModel.onSafPickerCancelled()
    }
  }

  val importLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument()
  ) { uri ->
    if (uri != null) {
      viewModel.previewExcelImportUri(context, uri)
    } else {
      viewModel.onSafPickerCancelled()
    }
  }

  val confirmDeviceCredentialLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.StartActivityForResult()
  ) { result ->
    if (result.resultCode == Activity.RESULT_OK) {
      viewModel.onDeviceAuthRecoverySucceeded()
    } else {
      viewModel.onDeviceAuthRecoveryCancelled()
    }
  }

  BloomCycleTheme(darkThemePreference = uiState.preferences.darkThemePreference) {
    if (!uiState.isLoaded) {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
      }
      return@BloomCycleTheme
    }

    if (uiState.isPinLocked && uiState.onboardingCompleted) {
      val grantToken = uiState.pinRecoveryGrantToken

      PinLockOverlay(
        userName = uiState.profile?.name,
        errorMessage = uiState.pinError,
        recoveryErrorMessage = uiState.pinRecoveryError,
        lockoutRemainingSeconds = uiState.pinLockoutRemainingSeconds,
        isVerifyingPin = uiState.isVerifyingPin,
        hasPendingBackupAction = uiState.hasPendingBackupActionAfterUnlock,
        resolveDeviceAuthPlan = { DeviceAuthRecoveryHelper.inspectAvailability(context) },
        isRecoverySetupOpen = grantToken != null,
        onPinSubmitted = viewModel::unlockWithPin,
        onClearError = viewModel::clearPinError,
        onStartPinRecovery = {
          val livePlan = DeviceAuthRecoveryHelper.inspectAvailability(context)
          when (livePlan) {
            is DeviceAuthPlan.UseBiometricPrompt -> {
              val fragmentActivity = context.findActivity() as? FragmentActivity
              if (fragmentActivity == null) {
                viewModel.onDeviceAuthRecoveryFailed("Unable to start device verification from this screen.")
              } else {
                viewModel.onLaunchingDeviceAuthRecovery()
                DeviceAuthRecoveryHelper.authenticateWithBiometricPrompt(
                  activity = fragmentActivity,
                  plan = livePlan,
                  onSucceeded = viewModel::onDeviceAuthRecoverySucceeded,
                  onCancelled = viewModel::onDeviceAuthRecoveryCancelled,
                  onError = viewModel::onDeviceAuthRecoveryFailed
                )
              }
            }
            DeviceAuthPlan.UseConfirmDeviceCredentialIntent -> {
              val intent = DeviceAuthRecoveryHelper.createConfirmDeviceCredentialIntent(context)
              if (intent == null) {
                viewModel.onDeviceAuthRecoveryFailed(
                  "Set up a phone PIN, pattern, or password in Android Settings to use offline PIN recovery."
                )
              } else {
                viewModel.onLaunchingDeviceAuthRecovery()
                confirmDeviceCredentialLauncher.launch(intent)
              }
            }
            is DeviceAuthPlan.Unavailable -> {
              viewModel.onDeviceAuthRecoveryFailed(
                "Offline PIN recovery requires a secure phone screen lock in Android Settings."
              )
            }
          }
        },
        onPinRecoveryConfirmed = { newPin ->
          val activeToken = uiState.pinRecoveryGrantToken
          if (activeToken != null) {
            viewModel.completePinRecovery(newPin, activeToken)
          }
        },
        onCancelPinRecovery = viewModel::cancelPinRecovery
      )
      return@BloomCycleTheme
    }

    if (!uiState.onboardingCompleted) {
      OnboardingScreen(
        onCompleteOnboarding = viewModel::completeOnboarding,
        onTriggerExcelRestore = {
          viewModel.onLaunchingSafPicker()
          importLauncher.launch(arrayOf(XLSX_MIME, "application/octet-stream"))
        },
        onStepChanged = { onboardingStep = it }
      )
    } else {
      MainAuthenticatedShell(
        uiState = uiState,
        viewModel = viewModel,
        onLaunchExport = {
          val filename = "BloomCycle_Backup_${uiState.currentDate.toIsoString()}.xlsx"
          viewModel.onLaunchingSafPicker()
          exportLauncher.launch(filename)
        },
        onLaunchImport = {
          viewModel.onLaunchingSafPicker()
          importLauncher.launch(arrayOf(XLSX_MIME, "application/octet-stream"))
        }
      )
    }

    // Excel Import Preview & Mode Selection Dialog (available both in Onboarding and Settings)
    val preview = uiState.pendingImportPreview
    if (preview != null) {
      AlertDialog(
        onDismissRequest = viewModel::dismissImportPreview,
        title = { Text("Restore Excel Backup") },
        text = {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = "Found ${preview.entries.size} daily log(s)" +
                (preview.earliestDate?.let { e ->
                  preview.latestDate?.let { l -> " (${e.shortLabel()} – ${l.shortLabel()})" }
                } ?: "") + ".",
              style = MaterialTheme.typography.bodyMedium
            )
            if (preview.profile != null) {
              Text(
                text = "Profile included: ${preview.profile.name}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
              )
            }
            if (preview.warnings.isNotEmpty()) {
              preview.warnings.forEach { warning ->
                Text(
                  text = "Note: $warning",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.error
                )
              }
            }
            Text(
              text = "Choose Merge to keep existing entries and update matching dates, or Replace to restore strictly from this file.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        },
        confirmButton = {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
              onClick = { viewModel.confirmImport(ImportMode.REPLACE) },
              modifier = Modifier.testTag("import_replace_btn")
            ) {
              Text("Replace")
            }
            Button(
              onClick = { viewModel.confirmImport(ImportMode.MERGE) },
              modifier = Modifier.testTag("import_merge_btn")
            ) {
              Text("Merge")
            }
          }
        },
        dismissButton = {
          TextButton(onClick = viewModel::dismissImportPreview) {
            Text("Cancel")
          }
        }
      )
    }
  }
}

@Composable
private fun MainAuthenticatedShell(
  uiState: BloomUiState,
  viewModel: MainViewModel,
  onLaunchExport: () -> Unit,
  onLaunchImport: () -> Unit
) {
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentDest = backStackEntry?.destination

  fun navigateTab(dest: BottomNavDestination) {
    val routeObj: Any = when (dest) {
      BottomNavDestination.HOME -> HomeRoute
      BottomNavDestination.CALENDAR -> CalendarRoute
      BottomNavDestination.INSIGHTS -> InsightsRoute
      BottomNavDestination.HISTORY -> HistoryRoute
      BottomNavDestination.SETTINGS -> SettingsRoute
    }
    navController.navigate(routeObj) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  fun openDailyLog(date: CycleDate? = null, openMoreDetails: Boolean = false) {
    if (date != null) {
      viewModel.selectDate(date)
    }
    navController.navigate(
      DailyLogRoute(
        dateIso = date?.toIsoString(),
        openMoreDetails = openMoreDetails
      )
    ) {
      launchSingleTop = true
    }
  }

  fun isSelected(dest: BottomNavDestination): Boolean = when (dest) {
    BottomNavDestination.HOME -> currentDest?.hasRoute<HomeRoute>() == true
    BottomNavDestination.CALENDAR -> currentDest?.hasRoute<CalendarRoute>() == true
    BottomNavDestination.INSIGHTS -> currentDest?.hasRoute<InsightsRoute>() == true
    BottomNavDestination.HISTORY ->
      currentDest?.hasRoute<HistoryRoute>() == true ||
        currentDest?.hasRoute<CycleDetailsRoute>() == true
    BottomNavDestination.SETTINGS ->
      currentDest?.hasRoute<SettingsRoute>() == true ||
        currentDest?.hasRoute<ProfileRoute>() == true ||
        currentDest?.hasRoute<RemindersRoute>() == true
  }

  val isFocusedDailyLog = currentDest?.hasRoute<DailyLogRoute>() == true

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 680.dp

    Scaffold(
      containerColor = BloomTheme.colors.rootBackground,
      contentWindowInsets = WindowInsets.safeDrawing,
      bottomBar = {
        if (!useRail && !isFocusedDailyLog) {
          BloomBottomNavigationBar(
            destinations = BottomNavDestination.entries,
            isSelected = ::isSelected,
            onSelect = ::navigateTab
          )
        }
      }
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
      ) {
        if (useRail) {
          BloomNavigationRail(
            destinations = BottomNavDestination.entries,
            isSelected = ::isSelected,
            onSelect = ::navigateTab
          )
        }

        NavHost(
          navController = navController,
          startDestination = HomeRoute,
          modifier = Modifier.weight(1f).fillMaxHeight()
        ) {
          composable<HomeRoute> {
            TodayDashboardScreen(
              uiState = uiState,
              onQuickTogglePeriodToday = viewModel::quickTogglePeriodToday,
              onOpenTodayLog = {
                viewModel.refreshCurrentDate()
                openDailyLog(date = uiState.currentDate)
              },
              onOpenCalendar = { navigateTab(BottomNavDestination.CALENDAR) },
              onOpenInsights = { navigateTab(BottomNavDestination.INSIGHTS) }
            )
          }
          composable<CalendarRoute> {
            CalendarScreen(
              uiState = uiState,
              onSelectDate = viewModel::selectDate,
              onEditSelectedDay = { date ->
                openDailyLog(date = date)
              }
            )
          }
          composable<InsightsRoute> {
            InsightsScreen(
              uiState = uiState,
              onSelectWindow = viewModel::setAnalyticsWindow
            )
          }
          composable<HistoryRoute> {
            CycleHistoryShellScreen(
              uiState = uiState,
              onOpenCycleDetails = { cycleIndex ->
                navController.navigate(CycleDetailsRoute(cycleIndex = cycleIndex)) {
                  launchSingleTop = true
                }
              },
              onOpenDailyLog = {
                viewModel.refreshCurrentDate()
                openDailyLog(date = uiState.currentDate)
              }
            )
          }
          composable<CycleDetailsRoute> { entry ->
            val args = entry.toRoute<CycleDetailsRoute>()
            CycleDetailsShellScreen(
              uiState = uiState,
              cycleIndex = args.cycleIndex,
              onBack = { navController.popBackStack() },
              onOpenCalendar = { navigateTab(BottomNavDestination.CALENDAR) }
            )
          }
          composable<DailyLogRoute> {
            LogScreen(
              uiState = uiState,
              onSelectDate = viewModel::selectDate,
              onSaveEntry = viewModel::saveDailyEntry,
              onAddCustomOption = viewModel::addCustomOption,
              onBack = { navController.popBackStack() }
            )
          }
          composable<SettingsRoute> {
            YouSettingsScreen(
              uiState = uiState,
              onSaveProfile = viewModel::updateProfile,
              onToggleFertileWindow = viewModel::setShowFertileWindow,
              onSelectThemeMode = viewModel::setDarkThemePreference,
              onSetPin = viewModel::setPin,
              onDisablePin = viewModel::disablePin,
              onLockNow = { viewModel.lockAppNow(fromLifecycleStop = false) },
              onExportExcel = onLaunchExport,
              onImportExcel = onLaunchImport,
              onAddCustomOption = viewModel::addCustomOption,
              onDeleteCustomOption = viewModel::deleteCustomOption,
              onClearAllData = viewModel::clearAllLocalData
            )
          }
          composable<ProfileRoute> {
            SettingsSubrouteShell(
              title = "My Profile",
              subtitle = "Personal information and cycle overview",
              onBack = { navController.popBackStack() }
            )
          }
          composable<RemindersRoute> {
            SettingsSubrouteShell(
              title = "Reminders & Notifications",
              subtitle = "Local cycle and wellness reminder preferences",
              onBack = { navController.popBackStack() }
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SettingsSubrouteShell(
  title: String,
  subtitle: String,
  onBack: () -> Unit
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = BloomTheme.spacing.screenMargin, vertical = BloomTheme.spacing.sm),
    verticalArrangement = Arrangement.spacedBy(BloomTheme.spacing.gutter)
  ) {
    BloomBrandHeader(onBackClick = onBack, showSubtitle = true)
    BloomSectionHeading(title = title, subtitle = subtitle)
    BloomSurfaceCard(tier = BloomSurfaceTier.WHITE) {
      Text(
        text = "Full screen layout will be implemented in the dedicated UI phase while preserving all local settings.",
        style = BloomTheme.typography.bodyMedium,
        color = BloomTheme.colors.textMuted
      )
    }
  }
}
