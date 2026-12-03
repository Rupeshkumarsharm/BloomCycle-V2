package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Height
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.SentimentSatisfiedAlt
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.UserProfile
import com.example.ui.components.BloomBrandHeader
import com.example.ui.components.BloomChevronRow
import com.example.ui.components.BloomListDivider
import com.example.ui.components.BloomPrimaryGradientButton
import com.example.ui.components.BloomSurfaceCard
import com.example.ui.components.BloomSurfaceTier
import com.example.ui.components.BotanicalDecorativeLayer
import com.example.ui.components.BotanicalMotif
import com.example.ui.components.BotanicalPlacement
import com.example.ui.components.CycleDatePickerDialog
import com.example.ui.components.DiscreetCopy
import com.example.ui.theme.BloomTheme
import com.example.ui.theme.PhaseFollicular
import com.example.ui.theme.PhaseLuteal
import com.example.ui.theme.PhaseMenstrual
import com.example.ui.theme.PhaseOvulation
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.viewmodel.BloomUiState
import com.example.util.CycleDate
import com.example.util.ProfileAvatarStorage
import java.util.UUID
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private enum class ProfileFieldEditor {
  HEIGHT,
  WEIGHT,
  BODY_FAT,
  BLOOD_GROUP,
  LIFESTYLE,
  HEALTH_GOAL
}

/**
 * Screen 15: My Profile (Unified 15a personal/cycle chevron list + 15b Quick Stats pastel tiles).
 * Uses Android's zero-permission Photo Picker (`PickVisualMedia(ImageOnly)`) backed by
 * `ProfileAvatarStorage` so selected photos persist reliably across app restarts.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MyProfileScreen(
  uiState: BloomUiState,
  onBack: () -> Unit,
  onSaveProfile: (UserProfile) -> Unit,
  onUpdateExtendedProfile: (
    heightCm: Int?,
    clearHeight: Boolean,
    weightKg: Int?,
    clearWeight: Boolean,
    bodyFatEstimate: String?,
    bloodGroup: String?,
    lifestyle: String?,
    healthGoal: String?
  ) -> Unit,
  onPickAvatar: (Uri) -> Unit,
  onClearAvatar: () -> Unit,
  onOpenCalendar: () -> Unit = {}
) {
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography
  val context = LocalContext.current
  val profile = uiState.profile
  val prefs = uiState.preferences
  val analytics = uiState.analytics
  val hideSensitive = prefs.hideSensitiveInfo
  val isImperial = prefs.unitSystem.equals("Imperial", ignoreCase = true)

  var showEditProfileDialog by remember { mutableStateOf(false) }
  var showDobPicker by remember { mutableStateOf(false) }
  var activeEditor by remember { mutableStateOf<ProfileFieldEditor?>(null) }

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

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri ->
    if (uri != null) {
      onPickAvatar(uri)
    }
  }

  val regularityPercent = remember(analytics.cycleVariabilityDays, analytics.totalCyclesCount) {
    when {
      analytics.totalCyclesCount == 0 -> null
      analytics.cycleVariabilityDays == null -> 95
      else -> (100f - analytics.cycleVariabilityDays * 6.5f).roundToInt().coerceIn(55, 99)
    }
  }

  val earliestCycle = analytics.cycles.minByOrNull { it.startDate }
  val latestCycle = analytics.cycles.maxByOrNull { it.startDate }
  val avgCycleDisplay = analytics.averageCycleLength?.roundToInt()?.let { "$it days" }
    ?: "${profile?.defaultCycleLength ?: 28} days"
  val avgPeriodDisplay = analytics.averagePeriodDuration?.roundToInt()?.let { "$it days" } ?: "5 days"

  val heightDisplay = formatHeight(prefs.heightCm, isImperial)
  val weightDisplay = formatWeight(prefs.weightKg, isImperial)

  val placements = remember {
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
      .testTag("screen_my_profile")
  ) {
    BotanicalDecorativeLayer(placements = placements)

    LazyColumn(
      modifier = Modifier
        .align(Alignment.TopCenter)
        .widthIn(max = 680.dp)
        .fillMaxSize()
        .testTag("profile_list"),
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
            text = "My Profile",
            style = typography.headlineLarge.copy(fontFamily = PlayfairDisplayFontFamily),
            color = colors.textHeadline
          )
          Text(
            text = "Your personal information & cycle details",
            style = typography.bodyMedium,
            color = colors.textMuted
          )
        }
      }

      // Hero Profile Summary Card (15a layout)
      item {
        BloomSurfaceCard(
          tier = BloomSurfaceTier.WHITE,
          contentPadding = PaddingValues(14.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            // Avatar + Camera Badge
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Box(modifier = Modifier.size(84.dp)) {
                val bmp = avatarBitmap
                Box(
                  modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .border(2.5.dp, colors.borderHover, CircleShape)
                    .background(colors.surfaceCardTint)
                    .clickable {
                      photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                      )
                    }
                    .testTag("profile_avatar_pick_btn")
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
                      contentDescription = "Default profile photo",
                      contentScale = ContentScale.Crop,
                      modifier = Modifier.fillMaxSize()
                    )
                  }
                }

                Box(
                  modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(colors.primaryAccent)
                    .border(2.dp, colors.surfaceCard, CircleShape)
                    .clickable {
                      photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                      )
                    },
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Filled.PhotoCamera,
                    contentDescription = "Change profile photo",
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                  )
                }
              }

              if (prefs.profileAvatarPath.isNotBlank() || prefs.profileAvatarUri.isNotBlank()) {
                TextButton(
                  onClick = onClearAvatar,
                  contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                  modifier = Modifier
                    .height(28.dp)
                    .testTag("profile_avatar_clear_btn")
                ) {
                  Text(
                    text = "Reset",
                    style = typography.labelSmall,
                    color = colors.secondaryBrand
                  )
                }
              }
            }

            // Name & Core Specs
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                Text(
                  text = profile?.name?.ifBlank { "Bloom User" } ?: "Bloom User",
                  style = typography.titleLarge.copy(
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Bold
                  ),
                  color = colors.textHeadline,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f, fill = false)
                )
                IconButton(
                  onClick = { showEditProfileDialog = true },
                  modifier = Modifier
                    .size(28.dp)
                    .testTag("profile_name_edit_btn")
                ) {
                  Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "Edit name",
                    tint = colors.primaryAction,
                    modifier = Modifier.size(15.dp)
                  )
                }
              }

              val dob = profile?.dob
              val age = profile?.ageOn(uiState.currentDate)
              ProfileMiniSpec(
                icon = Icons.Filled.CalendarToday,
                text = if (dob != null && age != null) "${dob.mediumLabel()} (Age $age)" else "DOB not set"
              )
              ProfileMiniSpec(
                icon = Icons.Filled.Height,
                text = heightDisplay
              )
              ProfileMiniSpec(
                icon = Icons.Filled.MonitorWeight,
                text = weightDisplay
              )
            }

            // Cycle Since blush badge
            Surface(
              shape = RoundedCornerShape(18.dp),
              color = colors.surfaceCardTint,
              border = BorderStroke(1.dp, colors.borderSubtle),
              modifier = Modifier.widthIn(min = 96.dp)
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
              ) {
                Icon(
                  imageVector = Icons.Filled.FavoriteBorder,
                  contentDescription = null,
                  tint = colors.primaryAction,
                  modifier = Modifier.size(18.dp)
                )
                Text(
                  text = "Cycle Since",
                  style = typography.labelSmall,
                  color = colors.textMuted
                )
                Text(
                  text = earliestCycle?.startDate?.monthYearLabel() ?: uiState.currentDate.monthYearLabel(),
                  style = typography.titleSmall.copy(
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Bold
                  ),
                  color = colors.textHeadline,
                  textAlign = TextAlign.Center
                )
                Text(
                  text = "(${analytics.totalCyclesCount} Cycles)",
                  style = typography.labelSmall,
                  color = colors.secondaryBrand
                )
              }
            }
          }
        }
      }

      // Personal Information Card (15a)
      item {
        BloomSurfaceCard(
          tier = BloomSurfaceTier.WHITE,
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
        ) {
          ProfileSectionTitle(icon = Icons.Filled.Person, title = "Personal Information")
          Spacer(modifier = Modifier.height(4.dp))
          BloomChevronRow(
            title = "Date of Birth",
            trailingValue = profile?.dob?.mediumLabel() ?: "Not set",
            onClick = { showDobPicker = true },
            modifier = Modifier.testTag("profile_dob_row")
          )
          BloomListDivider()
          BloomChevronRow(
            title = "Height",
            trailingValue = heightDisplay,
            onClick = { activeEditor = ProfileFieldEditor.HEIGHT },
            modifier = Modifier.testTag("profile_height_row")
          )
          BloomListDivider()
          BloomChevronRow(
            title = "Weight",
            trailingValue = weightDisplay,
            onClick = { activeEditor = ProfileFieldEditor.WEIGHT },
            modifier = Modifier.testTag("profile_weight_row")
          )
          BloomListDivider()
          BloomChevronRow(
            title = "Body Fat (Estimated)",
            trailingValue = prefs.bodyFatEstimate.ifBlank { "Not set" },
            onClick = { activeEditor = ProfileFieldEditor.BODY_FAT }
          )
          BloomListDivider()
          BloomChevronRow(
            title = "Blood Group",
            trailingValue = prefs.bloodGroup.ifBlank { "Not set" },
            onClick = { activeEditor = ProfileFieldEditor.BLOOD_GROUP }
          )
          BloomListDivider()
          BloomChevronRow(
            title = "Lifestyle",
            trailingValue = prefs.lifestyle.ifBlank { "Not set" },
            onClick = { activeEditor = ProfileFieldEditor.LIFESTYLE }
          )
        }
      }

      // Cycle Information Card (15a)
      item {
        val lastPeriodText = latestCycle?.let { cycle ->
          val endDate = cycle.startDate.plusDays((cycle.periodDurationDays - 1).coerceAtLeast(0))
          "${cycle.startDate.shortLabel()} – ${endDate.shortLabel()}"
        } ?: "Not logged yet"
        val nextPeriodText = analytics.prediction?.nextPeriodStart?.mediumLabel() ?: "Building baseline"
        val regText = regularityPercent?.let { pct ->
          val label = if (pct >= 85) "Regular" else if (pct >= 70) "Moderate" else "Variable"
          "$pct% ($label)"
        } ?: "Needs 2+ cycles"

        BloomSurfaceCard(
          tier = BloomSurfaceTier.WHITE,
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
        ) {
          ProfileSectionTitle(
            icon = Icons.Filled.WaterDrop,
            title = if (hideSensitive) "Cycle Summary" else "Cycle Information"
          )
          Spacer(modifier = Modifier.height(4.dp))
          BloomChevronRow(
            title = "Average Cycle Length",
            trailingValue = avgCycleDisplay,
            onClick = { showEditProfileDialog = true }
          )
          BloomListDivider()
          BloomChevronRow(
            title = if (hideSensitive) "Average Active Days" else "Average Period Length",
            trailingValue = avgPeriodDisplay,
            onClick = onOpenCalendar
          )
          BloomListDivider()
          BloomChevronRow(
            title = "Cycle Regularity",
            trailingValue = regText,
            onClick = onOpenCalendar
          )
          BloomListDivider()
          BloomChevronRow(
            title = if (hideSensitive) "Last Active Window" else "Last Period",
            trailingValue = lastPeriodText,
            onClick = onOpenCalendar
          )
          BloomListDivider()
          BloomChevronRow(
            title = if (hideSensitive) "Next Checkpoint (Est.)" else "Next Period (Estimated)",
            trailingValue = nextPeriodText,
            onClick = onOpenCalendar
          )
        }
      }

      // Quick Stats Card (15b — 4 pastel tiles)
      item {
        BloomSurfaceCard(
          tier = BloomSurfaceTier.WHITE,
          contentPadding = PaddingValues(14.dp),
          modifier = Modifier.testTag("profile_quick_stats_card")
        ) {
          ProfileSectionTitle(icon = Icons.Filled.Timeline, title = "Quick Stats")
          Spacer(modifier = Modifier.height(10.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            QuickStatPastelTile(
              icon = Icons.Filled.WaterDrop,
              value = "${analytics.totalCyclesCount}",
              label = "Total Cycles",
              tint = PhaseMenstrual,
              containerColor = if (colors.isDark) Color(0xFF3E222E) else Color(0xFFFCE4EC),
              modifier = Modifier.weight(1f)
            )
            QuickStatPastelTile(
              icon = Icons.Filled.CalendarMonth,
              value = avgCycleDisplay.replace(" days", "d"),
              label = "Avg. Cycle",
              tint = PhaseFollicular,
              containerColor = if (colors.isDark) Color(0xFF223428) else Color(0xFFEAF5EC),
              modifier = Modifier.weight(1f)
            )
            QuickStatPastelTile(
              icon = Icons.Filled.Favorite,
              value = avgPeriodDisplay.replace(" days", "d"),
              label = if (hideSensitive) "Avg. Active" else "Avg. Period",
              tint = PhaseOvulation,
              containerColor = if (colors.isDark) Color(0xFF2F263D) else Color(0xFFF1EBF8),
              modifier = Modifier.weight(1f)
            )
            QuickStatPastelTile(
              icon = Icons.Filled.SentimentSatisfiedAlt,
              value = regularityPercent?.let { "$it%" } ?: "—",
              label = "Regularity",
              tint = PhaseLuteal,
              containerColor = if (colors.isDark) Color(0xFF3D2E22) else Color(0xFFFFF1E5),
              modifier = Modifier.weight(1f)
            )
          }
        }
      }

      // Health Goals Card (15a)
      item {
        BloomSurfaceCard(
          tier = BloomSurfaceTier.WHITE,
          contentPadding = PaddingValues(14.dp)
        ) {
          ProfileSectionTitle(icon = Icons.Filled.TrackChanges, title = "Health Goals")
          Spacer(modifier = Modifier.height(8.dp))
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = colors.surfaceCardTint,
            border = BorderStroke(1.dp, colors.borderSubtle),
            modifier = Modifier
              .fillMaxWidth()
              .clickable { activeEditor = ProfileFieldEditor.HEALTH_GOAL }
              .testTag("profile_goal_row")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              Icon(
                imageVector = Icons.Filled.TrackChanges,
                contentDescription = null,
                tint = colors.primaryAction,
                modifier = Modifier.size(28.dp)
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "My Goal",
                  style = typography.labelMedium,
                  color = colors.primaryAction
                )
                Text(
                  text = prefs.healthGoal.ifBlank { "Stay Regular & Healthy" },
                  style = typography.titleSmall,
                  color = colors.textHeadline
                )
              }
              Icon(
                imageVector = Icons.Filled.Edit,
                contentDescription = "Edit health goal",
                tint = colors.primaryAction,
                modifier = Modifier.size(18.dp)
              )
            }
          }
        }
      }

      // Edit Profile Primary Gradient CTA
      item {
        BloomPrimaryGradientButton(
          text = "Edit Profile",
          onClick = { showEditProfileDialog = true },
          modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_edit_cta_btn")
        )
      }
    }
  }

  if (showEditProfileDialog) {
    EditProfileDialog(
      initialProfile = profile,
      today = uiState.currentDate,
      onDismiss = { showEditProfileDialog = false },
      onSave = {
        onSaveProfile(it)
        showEditProfileDialog = false
      }
    )
  }

  if (showDobPicker) {
    CycleDatePickerDialog(
      title = "Date of Birth",
      initialDate = profile?.dob ?: CycleDate(1998, 1, 1),
      minYear = 1945,
      maxYear = uiState.currentDate.year - 10,
      maxDate = uiState.currentDate.minusDays(365 * 10),
      onDismiss = { showDobPicker = false },
      onDateSelected = { selectedDob ->
        val updated = UserProfile(
          id = profile?.id ?: UUID.randomUUID().toString(),
          name = profile?.name ?: "Bloom User",
          dob = selectedDob,
          relationshipStatus = profile?.relationshipStatus
            ?: com.example.domain.model.RelationshipStatus.PREFER_NOT_TO_SAY,
          customRelationshipLabel = profile?.customRelationshipLabel.orEmpty(),
          defaultCycleLength = profile?.defaultCycleLength ?: 28,
          createdAtMillis = profile?.createdAtMillis ?: System.currentTimeMillis()
        )
        onSaveProfile(updated)
        showDobPicker = false
      }
    )
  }

  val editor = activeEditor
  if (editor != null) {
    ProfileFieldEditorDialog(
      editor = editor,
      isImperial = isImperial,
      currentHeightCm = prefs.heightCm,
      currentWeightKg = prefs.weightKg,
      currentBodyFat = prefs.bodyFatEstimate,
      currentBloodGroup = prefs.bloodGroup,
      currentLifestyle = prefs.lifestyle,
      currentGoal = prefs.healthGoal,
      onDismiss = { activeEditor = null },
      onSave = { hCm, clearH, wKg, clearW, bf, bg, life, goal ->
        onUpdateExtendedProfile(hCm, clearH, wKg, clearW, bf, bg, life, goal)
        activeEditor = null
      }
    )
  }
}

@Composable
private fun ProfileMiniSpec(icon: ImageVector, text: String) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp)
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = BloomTheme.colors.primaryAction,
      modifier = Modifier.size(14.dp)
    )
    Text(
      text = text,
      style = BloomTheme.typography.bodySmall,
      color = BloomTheme.colors.textBody,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis
    )
  }
}

@Composable
private fun ProfileSectionTitle(icon: ImageVector, title: String) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = BloomTheme.colors.primaryAction,
      modifier = Modifier.size(19.dp)
    )
    Text(
      text = title,
      style = BloomTheme.typography.titleMedium.copy(
        fontFamily = PlayfairDisplayFontFamily,
        fontWeight = FontWeight.Bold
      ),
      color = BloomTheme.colors.textHeadline
    )
  }
}

@Composable
private fun QuickStatPastelTile(
  icon: ImageVector,
  value: String,
  label: String,
  tint: Color,
  containerColor: Color,
  modifier: Modifier = Modifier
) {
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = containerColor,
    modifier = modifier.defaultMinSize(minHeight = 86.dp)
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(18.dp)
      )
      Text(
        text = value,
        style = typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = colors.textHeadline,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      Text(
        text = label,
        style = typography.labelSmall,
        color = colors.textMuted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileFieldEditorDialog(
  editor: ProfileFieldEditor,
  isImperial: Boolean,
  currentHeightCm: Int?,
  currentWeightKg: Int?,
  currentBodyFat: String,
  currentBloodGroup: String,
  currentLifestyle: String,
  currentGoal: String,
  onDismiss: () -> Unit,
  onSave: (
    heightCm: Int?,
    clearHeight: Boolean,
    weightKg: Int?,
    clearWeight: Boolean,
    bodyFatEstimate: String?,
    bloodGroup: String?,
    lifestyle: String?,
    healthGoal: String?
  ) -> Unit
) {
  val initialText = when (editor) {
    ProfileFieldEditor.HEIGHT -> currentHeightCm?.toString().orEmpty()
    ProfileFieldEditor.WEIGHT -> if (isImperial) {
      currentWeightKg?.let { (it * 2.20462).roundToInt().toString() }.orEmpty()
    } else {
      currentWeightKg?.toString().orEmpty()
    }
    ProfileFieldEditor.BODY_FAT -> currentBodyFat
    ProfileFieldEditor.BLOOD_GROUP -> currentBloodGroup
    ProfileFieldEditor.LIFESTYLE -> currentLifestyle
    ProfileFieldEditor.HEALTH_GOAL -> currentGoal
  }
  var textValue by remember(editor) { mutableStateOf(initialText) }

  val title = when (editor) {
    ProfileFieldEditor.HEIGHT -> "Height (cm)"
    ProfileFieldEditor.WEIGHT -> if (isImperial) "Weight (lb)" else "Weight (kg)"
    ProfileFieldEditor.BODY_FAT -> "Body Fat (Estimated)"
    ProfileFieldEditor.BLOOD_GROUP -> "Blood Group"
    ProfileFieldEditor.LIFESTYLE -> "Lifestyle"
    ProfileFieldEditor.HEALTH_GOAL -> "Health Goal"
  }

  val presets = when (editor) {
    ProfileFieldEditor.BLOOD_GROUP -> listOf("A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-")
    ProfileFieldEditor.LIFESTYLE -> listOf("Sedentary", "Lightly Active", "Moderately Active", "Very Active")
    ProfileFieldEditor.BODY_FAT -> listOf("18–22%", "22–26%", "26–30%", "30–35%")
    ProfileFieldEditor.HEALTH_GOAL -> listOf(
      "Stay Regular & Healthy",
      "Reduce Cramps & Stress",
      "Improve Sleep Consistency",
      "Track Energy & Fitness"
    )
    else -> emptyList()
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(title) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = textValue,
          onValueChange = { textValue = it.take(80) },
          singleLine = true,
          keyboardOptions = if (editor == ProfileFieldEditor.HEIGHT || editor == ProfileFieldEditor.WEIGHT) {
            KeyboardOptions(keyboardType = KeyboardType.Number)
          } else KeyboardOptions.Default,
          label = { Text(title) },
          modifier = Modifier.fillMaxWidth()
        )
        if (presets.isNotEmpty()) {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            presets.forEach { preset ->
              FilterChip(
                selected = textValue.equals(preset, ignoreCase = true),
                onClick = { textValue = preset },
                label = { Text(preset) }
              )
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          when (editor) {
            ProfileFieldEditor.HEIGHT -> {
              val cm = textValue.trim().toIntOrNull()?.coerceIn(100, 240)
              onSave(cm, cm == null, null, false, null, null, null, null)
            }
            ProfileFieldEditor.WEIGHT -> {
              val num = textValue.trim().toIntOrNull()
              val kg = when {
                num == null -> null
                isImperial -> (num / 2.20462).roundToInt().coerceIn(25, 250)
                else -> num.coerceIn(25, 250)
              }
              onSave(null, false, kg, kg == null, null, null, null, null)
            }
            ProfileFieldEditor.BODY_FAT -> onSave(null, false, null, false, textValue.trim(), null, null, null)
            ProfileFieldEditor.BLOOD_GROUP -> onSave(null, false, null, false, null, textValue.trim(), null, null)
            ProfileFieldEditor.LIFESTYLE -> onSave(null, false, null, false, null, null, textValue.trim(), null)
            ProfileFieldEditor.HEALTH_GOAL -> onSave(null, false, null, false, null, null, null, textValue.trim())
          }
        }
      ) { Text("Save") }
    },
    dismissButton = {
      OutlinedButton(onClick = onDismiss) { Text("Cancel") }
    }
  )
}

private fun formatHeight(heightCm: Int?, isImperial: Boolean): String {
  if (heightCm == null) return "Not set"
  val totalInches = (heightCm / 2.54).roundToInt()
  val feet = totalInches / 12
  val inches = totalInches % 12
  return if (isImperial) "$feet'$inches\" ($heightCm cm)" else "$heightCm cm ($feet'$inches\")"
}

private fun formatWeight(weightKg: Int?, isImperial: Boolean): String {
  if (weightKg == null) return "Not set"
  return if (isImperial) {
    val lbs = (weightKg * 2.20462).roundToInt()
    "$lbs lb"
  } else {
    "$weightKg kg"
  }
}
