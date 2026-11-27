package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.Serializable

// ============================================================================
// BloomCycle Type-Safe Navigation Graph (UI/UX Phase 1 Architecture)
//
// Main 5-destination bottom navigation matching Master design.md:
//   1. Home      (HomeRoute)
//   2. Calendar  (CalendarRoute)
//   3. Insights  (InsightsRoute)
//   4. History   (HistoryRoute)
//   5. Settings  (SettingsRoute)
//
// Secondary / focused destinations (NOT extra bottom-nav tabs):
//   - OnboardingRoute
//   - DailyLogRoute (accessed via Home quick actions & Calendar day editing)
//   - CycleDetailsRoute (accessed via History cycle records; keeps History active)
//   - ProfileRoute (accessed via Settings -> My Profile; keeps Settings active)
//   - RemindersRoute (accessed via Settings -> Reminders; keeps Settings active)
// ============================================================================

@Serializable
object OnboardingRoute

@Serializable
object HomeRoute

@Serializable
object CalendarRoute

@Serializable
object InsightsRoute

@Serializable
object HistoryRoute

@Serializable
object SettingsRoute

@Serializable
data class DailyLogRoute(
  val dateIso: String? = null,
  val openMoreDetails: Boolean = false
)

@Serializable
data class CycleDetailsRoute(
  val cycleIndex: Int
)

@Serializable
object ProfileRoute

@Serializable
object RemindersRoute

enum class BottomNavDestination(
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String
) {
  HOME(
    label = "Home",
    selectedIcon = Icons.Filled.Home,
    unselectedIcon = Icons.Outlined.Home,
    testTag = "nav_home"
  ),
  CALENDAR(
    label = "Calendar",
    selectedIcon = Icons.Filled.CalendarMonth,
    unselectedIcon = Icons.Outlined.CalendarMonth,
    testTag = "nav_calendar"
  ),
  INSIGHTS(
    label = "Insights",
    selectedIcon = Icons.Filled.BarChart,
    unselectedIcon = Icons.Outlined.BarChart,
    testTag = "nav_insights"
  ),
  HISTORY(
    label = "History",
    selectedIcon = Icons.Filled.History,
    unselectedIcon = Icons.Outlined.History,
    testTag = "nav_history"
  ),
  SETTINGS(
    label = "Settings",
    selectedIcon = Icons.Filled.Settings,
    unselectedIcon = Icons.Outlined.Settings,
    testTag = "nav_settings"
  )
}
