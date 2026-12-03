package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PastCycleRange
import com.example.domain.model.RelationshipStatus
import com.example.domain.model.UserProfile
import com.example.ui.components.BloomOnboardingDots
import com.example.ui.components.BloomPrimaryGradientButton
import com.example.ui.components.BloomSecondaryOutlinedButton
import com.example.ui.components.BloomSurfaceCard
import com.example.ui.components.BloomSurfaceTier
import com.example.ui.components.BloomTextActionButton
import com.example.ui.components.BloomTextField
import com.example.ui.components.BotanicalDecorativeLayer
import com.example.ui.components.BotanicalMotif
import com.example.ui.components.BotanicalPlacement
import com.example.ui.components.BotanicalPresets
import com.example.ui.components.CycleDatePickerDialog
import com.example.ui.theme.BloomTheme
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.util.CycleDate
import com.example.util.PinSecurity
import java.util.UUID

/**
 * Screens 01 through 05:
 *   Step 0 -> Screen 01: Splash / Welcome (with original unmodified uploaded BloomCycle emblem)
 *   Step 1 -> Screen 02: Onboarding Privacy Pledge
 *   Step 2 -> Screen 03: Profile Setup
 *   Step 3 -> Screen 04: Add Past Cycle History (Optional)
 *   Step 4 -> Screen 05: Set a Privacy PIN (Optional inline 4-digit keypad)
 */
@Composable
fun OnboardingScreen(
  onCompleteOnboarding: (UserProfile, List<PastCycleRange>, String?) -> Unit,
  onTriggerExcelRestore: () -> Unit,
  onStepChanged: (Int) -> Unit = {}
) {
  var step by remember { mutableIntStateOf(0) }
  LaunchedEffect(step) { onStepChanged(step) }

  var name by remember { mutableStateOf("") }
  var dob by remember { mutableStateOf(CycleDate(1999, 5, 15)) }
  var relationshipStatus by remember { mutableStateOf(RelationshipStatus.PREFER_NOT_TO_SAY) }
  var customRelationship by remember { mutableStateOf("") }
  var relationshipMenuExpanded by remember { mutableStateOf(false) }
  var defaultCycleLen by remember { mutableIntStateOf(28) }
  val pastCycles = remember { mutableStateListOf<PastCycleRange>() }

  // Step 4 (Screen 05) inline 2-step 4-digit PIN state
  var pinFirst by remember { mutableStateOf("") }
  var pinConfirm by remember { mutableStateOf("") }
  var pinEntryStage by remember { mutableIntStateOf(1) } // 1 = enter, 2 = confirm
  var pinInlineError by remember { mutableStateOf<String?>(null) }

  var showDobPicker by remember { mutableStateOf(false) }
  var editingCycleStart by remember { mutableStateOf(false) }
  var editingCycleEnd by remember { mutableStateOf(false) }
  var draftCycleStart by remember { mutableStateOf(CycleDate.today().minusDays(28)) }
  var draftCycleEnd by remember { mutableStateOf(CycleDate.today().minusDays(24)) }
  var pastCycleError by remember { mutableStateOf<String?>(null) }

  val today = CycleDate.today()
  val calculatedAge = dob.ageOn(today)
  val colors = BloomTheme.colors

  fun finishOnboarding(optionalPin: String?) {
    val finalProfile = UserProfile(
      id = UUID.randomUUID().toString(),
      name = name.trim().ifEmpty { "Bloom User" },
      dob = dob,
      relationshipStatus = relationshipStatus,
      customRelationshipLabel = customRelationship.trim(),
      defaultCycleLength = defaultCycleLen
    )
    onCompleteOnboarding(finalProfile, pastCycles.toList(), optionalPin)
  }

  val botanicalPlacements = when (step) {
    0 -> listOf(
      BotanicalPlacement(
        motif = BotanicalMotif.TOP_RIGHT_BRANCH,
        alignment = Alignment.TopEnd,
        width = 164.dp,
        height = 186.dp,
        offsetX = 10.dp,
        offsetY = (-6).dp,
        alpha = 0.94f
      ),
      BotanicalPlacement(
        motif = BotanicalMotif.FLOATING_PETAL,
        alignment = Alignment.TopStart,
        width = 30.dp,
        height = 28.dp,
        offsetX = 48.dp,
        offsetY = 74.dp,
        alpha = 0.80f,
        rotationDegrees = -14f
      ),
      BotanicalPlacement(
        motif = BotanicalMotif.FLOATING_PETAL,
        alignment = Alignment.TopEnd,
        width = 24.dp,
        height = 24.dp,
        offsetX = (-38).dp,
        offsetY = 232.dp,
        alpha = 0.72f,
        rotationDegrees = 24f
      ),
      BotanicalPlacement(
        motif = BotanicalMotif.BOTTOM_LEFT_SPRAY,
        alignment = Alignment.BottomStart,
        width = 154.dp,
        height = 144.dp,
        offsetX = (-12).dp,
        offsetY = 6.dp,
        alpha = 0.92f
      )
    )
    1 -> BotanicalPresets.OnboardingPledgeCorners
    2 -> listOf(
      BotanicalPlacement(
        motif = BotanicalMotif.TOP_RIGHT_BRANCH,
        alignment = Alignment.TopEnd,
        width = 142.dp,
        height = 160.dp,
        offsetX = 14.dp,
        offsetY = (-8).dp,
        alpha = 0.90f
      ),
      BotanicalPlacement(
        motif = BotanicalMotif.BOTTOM_LEFT_SPRAY,
        alignment = Alignment.BottomStart,
        width = 148.dp,
        height = 136.dp,
        offsetX = (-10).dp,
        offsetY = 4.dp,
        alpha = 0.88f
      )
    )
    3 -> listOf(
      BotanicalPlacement(
        motif = BotanicalMotif.TOP_LEFT_BRANCH,
        alignment = Alignment.TopStart,
        width = 138.dp,
        height = 148.dp,
        offsetX = (-12).dp,
        offsetY = (-6).dp,
        alpha = 0.88f
      ),
      BotanicalPlacement(
        motif = BotanicalMotif.BOTTOM_RIGHT_CLUSTER,
        alignment = Alignment.BottomEnd,
        width = 146.dp,
        height = 110.dp,
        offsetX = 12.dp,
        offsetY = 4.dp,
        alpha = 0.90f
      )
    )
    else -> BotanicalPresets.PinLockCorners
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(colors.rootBackground)
      .testTag("onboarding_screen_step_$step")
  ) {
    BotanicalDecorativeLayer(
      placements = botanicalPlacements,
      includeBottomWave = true,
      bottomWaveHeight = if (step == 0) 96.dp else 76.dp
    )

    Box(
      modifier = Modifier
        .fillMaxSize()
        .systemBarsPadding(),
      contentAlignment = Alignment.TopCenter
    ) {
      Column(
        modifier = Modifier
          .widthIn(max = 560.dp)
          .fillMaxSize()
          .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        if (step > 0) {
          OnboardingTopBar(
            step = step,
            onBack = {
              pinInlineError = null
              step--
            },
            onSkip = if (step == 1) {
              { step = 2 }
            } else null
          )
        } else {
          Spacer(modifier = Modifier.height(12.dp))
        }

        AnimatedContent(
          targetState = step,
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
          label = "onboarding_flow_step"
        ) { currentStep ->
          when (currentStep) {
            0 -> Screen01WelcomeSplash(
              onGetStarted = { step = 1 },
              onTriggerExcelRestore = onTriggerExcelRestore
            )

            1 -> Screen02PrivacyPledge(
              onNext = { step = 2 },
              onTriggerExcelRestore = onTriggerExcelRestore
            )

            2 -> Screen03ProfileSetup(
              name = name,
              onNameChange = { name = it },
              dob = dob,
              calculatedAge = calculatedAge,
              onOpenDobPicker = { showDobPicker = true },
              relationshipStatus = relationshipStatus,
              customRelationship = customRelationship,
              onCustomRelationshipChange = { customRelationship = it },
              relationshipMenuExpanded = relationshipMenuExpanded,
              onRelationshipMenuExpandedChange = { relationshipMenuExpanded = it },
              onSelectRelationship = {
                relationshipStatus = it
                relationshipMenuExpanded = false
              },
              defaultCycleLen = defaultCycleLen,
              onDecreaseCycleLen = { if (defaultCycleLen > 20) defaultCycleLen-- },
              onIncreaseCycleLen = { if (defaultCycleLen < 45) defaultCycleLen++ },
              onNext = { step = 3 }
            )

            3 -> Screen04PastCycleHistory(
              draftCycleStart = draftCycleStart,
              draftCycleEnd = draftCycleEnd,
              pastCycleError = pastCycleError,
              pastCycles = pastCycles,
              onPickStart = { editingCycleStart = true },
              onPickEnd = { editingCycleEnd = true },
              onAddPeriod = {
                val error = PastCycleRange.validate(draftCycleStart, draftCycleEnd)
                if (error != null) {
                  pastCycleError = error
                } else {
                  pastCycleError = null
                  pastCycles.add(PastCycleRange(draftCycleStart, draftCycleEnd))
                  draftCycleStart = draftCycleStart.minusDays(defaultCycleLen)
                  draftCycleEnd = draftCycleStart.plusDays(4)
                }
              },
              onRemoveCycleAt = { idx ->
                if (idx in pastCycles.indices) pastCycles.removeAt(idx)
              },
              onSkip = { step = 4 },
              onNext = { step = 4 }
            )

            else -> Screen05PrivacyPinSetup(
              pinEntryStage = pinEntryStage,
              activePin = if (pinEntryStage == 1) pinFirst else pinConfirm,
              pinError = pinInlineError,
              canConfirm = pinEntryStage == 2 && pinConfirm.length == 4,
              onDigitPress = { digit ->
                pinInlineError = null
                if (pinEntryStage == 1 && pinFirst.length < 4) {
                  pinFirst += digit
                  if (pinFirst.length == 4) {
                    pinEntryStage = 2
                  }
                } else if (pinEntryStage == 2 && pinConfirm.length < 4) {
                  pinConfirm += digit
                }
              },
              onBackspace = {
                pinInlineError = null
                if (pinEntryStage == 1) {
                  if (pinFirst.isNotEmpty()) pinFirst = pinFirst.dropLast(1)
                } else {
                  if (pinConfirm.isNotEmpty()) {
                    pinConfirm = pinConfirm.dropLast(1)
                  } else {
                    // Sec-5: Backspace on empty confirmation resets back to Step 1 cleanly
                    pinConfirm = ""
                    pinFirst = ""
                    pinEntryStage = 1
                  }
                }
              },
              onSkip = { finishOnboarding(optionalPin = null) },
              onConfirmPin = {
                when {
                  pinFirst.isEmpty() && pinConfirm.isEmpty() -> {
                    finishOnboarding(optionalPin = null)
                  }
                  pinEntryStage == 1 -> {
                    pinInlineError = "Enter all 4 digits or tap Skip to continue without a PIN."
                  }
                  PinSecurity.isValidPinFormat(pinFirst) && pinConfirm == pinFirst -> {
                    finishOnboarding(optionalPin = pinFirst)
                  }
                  else -> {
                    pinInlineError = "PINs did not match. Please enter your 4-digit PIN again."
                    pinFirst = ""
                    pinConfirm = ""
                    pinEntryStage = 1
                  }
                }
              }
            )
          }
        }
      }
    }
  }

  if (showDobPicker) {
    CycleDatePickerDialog(
      title = "Date of Birth",
      initialDate = dob,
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

  if (editingCycleStart) {
    CycleDatePickerDialog(
      title = "Period Start Date",
      initialDate = draftCycleStart,
      minYear = today.year - 5,
      maxYear = today.year,
      maxDate = today,
      onDismiss = { editingCycleStart = false },
      onDateSelected = {
        draftCycleStart = it
        if (draftCycleEnd < it) draftCycleEnd = minOf(today, it.plusDays(4))
        pastCycleError = PastCycleRange.validate(draftCycleStart, draftCycleEnd)
        editingCycleStart = false
      }
    )
  }

  if (editingCycleEnd) {
    CycleDatePickerDialog(
      title = "Period End Date",
      initialDate = draftCycleEnd,
      minYear = today.year - 5,
      maxYear = today.year,
      maxDate = today,
      onDismiss = { editingCycleEnd = false },
      onDateSelected = {
        draftCycleEnd = it
        pastCycleError = PastCycleRange.validate(draftCycleStart, it)
        editingCycleEnd = false
      }
    )
  }
}

@Composable
private fun OnboardingTopBar(
  step: Int,
  onBack: () -> Unit,
  onSkip: (() -> Unit)?
) {
  val colors = BloomTheme.colors
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 2.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    IconButton(
      onClick = onBack,
      modifier = Modifier
        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        .testTag("onboarding_back_btn")
    ) {
      Surface(
        shape = CircleShape,
        color = colors.surfaceCard.copy(alpha = 0.84f),
        border = BorderStroke(1.dp, colors.borderSubtle.copy(alpha = 0.72f)),
        modifier = Modifier.size(38.dp)
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = colors.secondaryBrand,
            modifier = Modifier.size(20.dp)
          )
        }
      }
    }

    if (onSkip != null) {
      BloomTextActionButton(
        text = "Skip",
        onClick = onSkip,
        modifier = Modifier.testTag("onboarding_skip_btn")
      )
    } else {
      Surface(
        shape = BloomTheme.shapes.pill,
        color = colors.surfaceCardTint,
        border = BorderStroke(1.dp, colors.borderSubtle)
      ) {
        Text(
          text = "$step of 4",
          style = BloomTheme.typography.labelMedium,
          color = colors.secondaryBrand,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
        )
      }
    }
  }
}

@Composable
private fun Screen01WelcomeSplash(
  onGetStarted: () -> Unit,
  onTriggerExcelRestore: () -> Unit
) {
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(vertical = 20.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween
  ) {
    Spacer(modifier = Modifier.height(24.dp))

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      // Original unmodified uploaded BloomCycle circular emblem (strictly 1:1 ContentScale.Fit)
      Surface(
        modifier = Modifier
          .size(124.dp)
          .shadow(
            elevation = 10.dp,
            shape = CircleShape,
            ambientColor = colors.shadowAmbient,
            spotColor = colors.shadowAmbient
          ),
        shape = CircleShape,
        color = Color(0xFFFCF0E7),
        border = BorderStroke(1.5.dp, colors.borderSubtle)
      ) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
          contentAlignment = Alignment.Center
        ) {
          Image(
            painter = painterResource(id = R.drawable.bloomcycle_emblem_trimmed),
            contentDescription = "BloomCycle Emblem",
            contentScale = ContentScale.Fit,
            modifier = Modifier
              .fillMaxSize()
              .testTag("splash_uploaded_emblem")
          )
        }
      }

      Spacer(modifier = Modifier.height(4.dp))

      Text(
        text = "BloomCycle",
        style = typography.display.copy(
          fontFamily = PlayfairDisplayFontFamily,
          fontSize = 38.sp,
          lineHeight = 44.sp
        ),
        color = colors.textHeadline,
        textAlign = TextAlign.Center
      )

      Text(
        text = "Your Private Cycle Companion",
        style = typography.titleMedium.copy(fontWeight = FontWeight.Medium),
        color = colors.secondaryBrand,
        textAlign = TextAlign.Center
      )

      Row(
        modifier = Modifier
          .fillMaxWidth(0.68f)
          .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Box(
          modifier = Modifier
            .weight(1f)
            .height(1.dp)
            .background(colors.borderHover)
        )
        Icon(
          imageVector = Icons.Filled.Favorite,
          contentDescription = null,
          tint = colors.primaryAccent,
          modifier = Modifier.size(14.dp)
        )
        Box(
          modifier = Modifier
            .weight(1f)
            .height(1.dp)
            .background(colors.borderHover)
        )
      }

      Text(
        text = "Track  •  Understand  •  Discover",
        style = typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
        color = colors.textBody,
        textAlign = TextAlign.Center
      )

      Text(
        text = "All on your device",
        style = typography.bodyMedium,
        color = colors.textMuted,
        textAlign = TextAlign.Center
      )
    }

    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 28.dp, bottom = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      BloomPrimaryGradientButton(
        text = "Get Started",
        trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
        onClick = onGetStarted,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("onboarding_next_btn")
      )

      BloomTextActionButton(
        text = "Restore from Excel (.xlsx) backup",
        onClick = onTriggerExcelRestore,
        color = colors.secondaryBrand,
        modifier = Modifier.testTag("onboarding_restore_excel")
      )
    }
  }
}

@Composable
private fun Screen02PrivacyPledge(
  onNext: () -> Unit,
  onTriggerExcelRestore: () -> Unit
) {
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(bottom = 14.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    Image(
      painter = painterResource(id = R.drawable.medallion_privacy_shield),
      contentDescription = "Local privacy shield illustration",
      contentScale = ContentScale.Fit,
      modifier = Modifier
        .size(148.dp)
        .testTag("privacy_shield_medallion")
    )

    Text(
      text = "Your data stays\non your device",
      style = typography.headlineLarge.copy(fontFamily = PlayfairDisplayFontFamily),
      color = colors.textHeadline,
      textAlign = TextAlign.Center
    )

    Text(
      text = "BloomCycle works 100% offline. No accounts, no cloud sync, no third-party sharing.",
      style = typography.bodyMedium,
      color = colors.textMuted,
      textAlign = TextAlign.Center,
      modifier = Modifier.padding(horizontal = 12.dp)
    )

    Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      PrivacyPledgePillRow(
        icon = Icons.Filled.CloudOff,
        title = "100% Offline",
        subtitle = "No internet permission or external servers"
      )
      PrivacyPledgePillRow(
        icon = Icons.Filled.Lock,
        title = "Your Records are Private",
        subtitle = "Protected locally with optional PIN & screen shield"
      )
      PrivacyPledgePillRow(
        icon = Icons.Filled.Shield,
        title = "You Control Your Data",
        subtitle = "Export or restore local Excel (.xlsx) backups anytime",
        trailingActionText = "Restore",
        onTrailingAction = onTriggerExcelRestore
      )
    }

    Spacer(modifier = Modifier.height(6.dp))
    BloomOnboardingDots(totalSteps = 4, currentStepIndex = 0)
    Spacer(modifier = Modifier.height(2.dp))

    BloomPrimaryGradientButton(
      text = "Next",
      trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
      onClick = onNext,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("onboarding_next_btn")
    )
  }
}

@Composable
private fun PrivacyPledgePillRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  trailingActionText: String? = null,
  onTrailingAction: (() -> Unit)? = null
) {
  val colors = BloomTheme.colors
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    color = colors.surfaceCardTint,
    border = BorderStroke(1.dp, colors.borderSubtle)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Box(
        modifier = Modifier
          .size(38.dp)
          .clip(CircleShape)
          .background(colors.surfaceCard),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = colors.primaryAction,
          modifier = Modifier.size(20.dp)
        )
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = BloomTheme.typography.titleMedium,
          color = colors.textHeadline
        )
        Text(
          text = subtitle,
          style = BloomTheme.typography.bodySmall,
          color = colors.textMuted
        )
      }
      if (trailingActionText != null && onTrailingAction != null) {
        Surface(
          onClick = onTrailingAction,
          shape = BloomTheme.shapes.pill,
          color = colors.surfaceCard,
          border = BorderStroke(1.dp, colors.borderHover),
          modifier = Modifier.testTag("pledge_restore_excel_btn")
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            Icon(
              imageVector = Icons.Filled.FileUpload,
              contentDescription = null,
              tint = colors.primaryAction,
              modifier = Modifier.size(14.dp)
            )
            Text(
              text = trailingActionText,
              style = BloomTheme.typography.labelMedium,
              color = colors.secondaryBrand
            )
          }
        }
      }
    }
  }
}

@Composable
private fun Screen03ProfileSetup(
  name: String,
  onNameChange: (String) -> Unit,
  dob: CycleDate,
  calculatedAge: Int,
  onOpenDobPicker: () -> Unit,
  relationshipStatus: RelationshipStatus,
  customRelationship: String,
  onCustomRelationshipChange: (String) -> Unit,
  relationshipMenuExpanded: Boolean,
  onRelationshipMenuExpandedChange: (Boolean) -> Unit,
  onSelectRelationship: (RelationshipStatus) -> Unit,
  defaultCycleLen: Int,
  onDecreaseCycleLen: () -> Unit,
  onIncreaseCycleLen: () -> Unit,
  onNext: () -> Unit
) {
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(bottom = 14.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    Image(
      painter = painterResource(id = R.drawable.medallion_profile_setup),
      contentDescription = "Profile setup illustration",
      contentScale = ContentScale.Fit,
      modifier = Modifier
        .size(134.dp)
        .testTag("profile_setup_medallion")
    )

    Text(
      text = "Let's set up your profile",
      style = typography.headlineLarge.copy(fontFamily = PlayfairDisplayFontFamily),
      color = colors.textHeadline,
      textAlign = TextAlign.Center
    )

    Text(
      text = "Used only on your device for personalized greetings and age-aware cycle trends.",
      style = typography.bodyMedium,
      color = colors.textMuted,
      textAlign = TextAlign.Center
    )

    BloomSurfaceCard(tier = BloomSurfaceTier.WHITE) {
      Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        BloomTextField(
          value = name,
          onValueChange = onNameChange,
          label = "Your Name",
          placeholder = "e.g., Maya",
          leadingIcon = {
            Icon(
              imageVector = Icons.Filled.PersonOutline,
              contentDescription = null,
              tint = colors.primaryAction
            )
          },
          modifier = Modifier.testTag("onboarding_name_input")
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "Date of Birth",
            style = typography.labelLarge,
            color = colors.textBody
          )
          Surface(
            onClick = onOpenDobPicker,
            shape = BloomTheme.shapes.input,
            color = colors.surfaceCard,
            border = BorderStroke(1.dp, colors.borderSubtle),
            modifier = Modifier
              .fillMaxWidth()
              .defaultMinSize(minHeight = 52.dp)
              .testTag("onboarding_dob_btn")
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
                horizontalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                Icon(
                  imageVector = Icons.Filled.CalendarMonth,
                  contentDescription = null,
                  tint = colors.primaryAction,
                  modifier = Modifier.size(20.dp)
                )
                Text(
                  text = dob.mediumLabel(),
                  style = typography.bodyLarge,
                  color = colors.textBody
                )
              }
              Surface(
                shape = BloomTheme.shapes.pill,
                color = colors.surfaceCardTint,
                border = BorderStroke(1.dp, colors.borderSubtle)
              ) {
                Text(
                  text = "Age: $calculatedAge yrs",
                  style = typography.labelMedium,
                  color = colors.secondaryBrand,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
              }
            }
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "Relationship Status (Optional)",
            style = typography.labelLarge,
            color = colors.textBody
          )
          Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
              onClick = { onRelationshipMenuExpandedChange(true) },
              shape = BloomTheme.shapes.input,
              color = colors.surfaceCard,
              border = BorderStroke(1.dp, colors.borderSubtle),
              modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
                .testTag("onboarding_relationship_dropdown")
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = relationshipStatus.label,
                  style = typography.bodyLarge,
                  color = colors.textBody
                )
                Icon(
                  imageVector = Icons.Filled.KeyboardArrowDown,
                  contentDescription = "Select relationship status",
                  tint = colors.secondaryBrand
                )
              }
            }
            DropdownMenu(
              expanded = relationshipMenuExpanded,
              onDismissRequest = { onRelationshipMenuExpandedChange(false) },
              modifier = Modifier.background(colors.surfaceCard)
            ) {
              RelationshipStatus.entries.forEach { status ->
                DropdownMenuItem(
                  text = { Text(status.label, color = colors.textBody) },
                  onClick = { onSelectRelationship(status) }
                )
              }
            }
          }
          if (relationshipStatus == RelationshipStatus.CUSTOM) {
            BloomTextField(
              value = customRelationship,
              onValueChange = onCustomRelationshipChange,
              label = "Custom Status",
              placeholder = "Optional label"
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Typical Cycle Length",
              style = typography.labelLarge,
              color = colors.textBody
            )
            Text(
              text = "Used only until you log 2+ cycles",
              style = typography.bodySmall,
              color = colors.textMuted
            )
          }
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Surface(
              onClick = onDecreaseCycleLen,
              shape = CircleShape,
              color = colors.surfaceCardTint,
              border = BorderStroke(1.dp, colors.borderSubtle),
              modifier = Modifier.size(40.dp)
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text("−", style = typography.titleMedium, color = colors.secondaryBrand)
              }
            }
            Text(
              text = "${defaultCycleLen}d",
              style = typography.titleMedium,
              color = colors.textHeadline
            )
            Surface(
              onClick = onIncreaseCycleLen,
              shape = CircleShape,
              color = colors.surfaceCardTint,
              border = BorderStroke(1.dp, colors.borderSubtle),
              modifier = Modifier.size(40.dp)
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text("+", style = typography.titleMedium, color = colors.secondaryBrand)
              }
            }
          }
        }
      }
    }

    BloomOnboardingDots(totalSteps = 4, currentStepIndex = 1)

    BloomPrimaryGradientButton(
      text = "Next",
      trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
      onClick = onNext,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("onboarding_next_btn")
    )
  }
}

@Composable
private fun Screen04PastCycleHistory(
  draftCycleStart: CycleDate,
  draftCycleEnd: CycleDate,
  pastCycleError: String?,
  pastCycles: List<PastCycleRange>,
  onPickStart: () -> Unit,
  onPickEnd: () -> Unit,
  onAddPeriod: () -> Unit,
  onRemoveCycleAt: (Int) -> Unit,
  onSkip: () -> Unit,
  onNext: () -> Unit
) {
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography
  val liveValidationError = PastCycleRange.validate(draftCycleStart, draftCycleEnd)
  val displayedError = pastCycleError ?: liveValidationError

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(bottom = 14.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    Image(
      painter = painterResource(id = R.drawable.medallion_past_cycles),
      contentDescription = "Past cycle history illustration",
      contentScale = ContentScale.Fit,
      modifier = Modifier
        .size(130.dp)
        .testTag("past_cycles_medallion")
    )

    Text(
      text = "Add past cycle history?",
      style = typography.headlineLarge.copy(fontFamily = PlayfairDisplayFontFamily),
      color = colors.textHeadline,
      textAlign = TextAlign.Center
    )

    Surface(
      shape = BloomTheme.shapes.pill,
      color = colors.surfaceCardTint,
      border = BorderStroke(1.dp, colors.borderSubtle)
    ) {
      Text(
        text = "Optional",
        style = typography.labelMedium,
        color = colors.primaryAction,
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
      )
    }

    Text(
      text = "Add recent period dates for better cycle insights right away, or skip and start fresh today.",
      style = typography.bodyMedium,
      color = colors.textMuted,
      textAlign = TextAlign.Center
    )

    BloomSurfaceCard(tier = BloomSurfaceTier.WHITE) {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "Select a Past Period",
          style = typography.titleMedium,
          color = colors.textHeadline
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Surface(
            onClick = onPickStart,
            shape = BloomTheme.shapes.input,
            color = colors.surfaceCardTint,
            border = BorderStroke(1.dp, colors.borderSubtle),
            modifier = Modifier
              .weight(1f)
              .defaultMinSize(minHeight = 48.dp)
              .testTag("past_cycle_start_btn")
          ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
              Text("Start", style = typography.bodySmall, color = colors.textMuted)
              Text(
                text = draftCycleStart.shortLabel(),
                style = typography.titleSmall,
                color = colors.textHeadline
              )
            }
          }

          Surface(
            onClick = onPickEnd,
            shape = BloomTheme.shapes.input,
            color = colors.surfaceCardTint,
            border = BorderStroke(1.dp, colors.borderSubtle),
            modifier = Modifier
              .weight(1f)
              .defaultMinSize(minHeight = 48.dp)
              .testTag("past_cycle_end_btn")
          ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
              Text("End", style = typography.bodySmall, color = colors.textMuted)
              Text(
                text = draftCycleEnd.shortLabel(),
                style = typography.titleSmall,
                color = colors.textHeadline
              )
            }
          }
        }

        if (displayedError != null) {
          Text(
            text = displayedError,
            style = typography.bodySmall,
            color = colors.error,
            modifier = Modifier.testTag("past_cycle_validation_error")
          )
        }

        Surface(
          onClick = onAddPeriod,
          shape = BloomTheme.shapes.pill,
          color = colors.surfaceCardTint,
          border = BorderStroke(1.dp, colors.borderHover),
          modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .testTag("add_past_cycle_btn")
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Filled.Add,
              contentDescription = null,
              tint = colors.primaryAction,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Add another period",
              style = typography.labelLarge,
              color = colors.secondaryBrand
            )
          }
        }
      }
    }

    if (pastCycles.isNotEmpty()) {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Text(
          text = "Added history (${pastCycles.size})",
          style = typography.labelLarge,
          color = colors.secondaryBrand
        )
        pastCycles.forEachIndexed { idx, range ->
          val dur = range.inclusiveDays
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = colors.surfaceCard,
            border = BorderStroke(1.dp, colors.borderSubtle),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                Icon(
                  imageVector = Icons.Filled.CalendarMonth,
                  contentDescription = null,
                  tint = colors.primaryAction,
                  modifier = Modifier.size(18.dp)
                )
                Column {
                  Text(
                    text = "${range.startDate.shortLabel()} – ${range.endDate.shortLabel()}",
                    style = typography.titleSmall,
                    color = colors.textHeadline
                  )
                  Text(
                    text = "$dur day(s)",
                    style = typography.bodySmall,
                    color = colors.textMuted
                  )
                }
              }
              IconButton(
                onClick = { onRemoveCycleAt(idx) },
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
              ) {
                Icon(
                  imageVector = Icons.Filled.Close,
                  contentDescription = "Remove period",
                  tint = colors.textMuted,
                  modifier = Modifier.size(18.dp)
                )
              }
            }
          }
        }
      }
    }

    Text(
      text = "You can always add or edit this in Settings.",
      style = typography.bodySmall,
      color = colors.textMuted,
      textAlign = TextAlign.Center
    )

    BloomOnboardingDots(totalSteps = 4, currentStepIndex = 2)

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      BloomSecondaryOutlinedButton(
        text = "Skip",
        onClick = onSkip,
        modifier = Modifier.weight(1f)
      )
      BloomPrimaryGradientButton(
        text = "Next",
        trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
        onClick = onNext,
        modifier = Modifier
          .weight(1f)
          .testTag("onboarding_next_btn")
      )
    }
  }
}

@Composable
private fun Screen05PrivacyPinSetup(
  pinEntryStage: Int,
  activePin: String,
  pinError: String?,
  canConfirm: Boolean,
  onDigitPress: (String) -> Unit,
  onBackspace: () -> Unit,
  onSkip: () -> Unit,
  onConfirmPin: () -> Unit
) {
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(bottom = 12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    Image(
      painter = painterResource(id = R.drawable.medallion_privacy_pin),
      contentDescription = "Privacy PIN illustration",
      contentScale = ContentScale.Fit,
      modifier = Modifier
        .size(116.dp)
        .testTag("privacy_pin_medallion")
    )

    Text(
      text = if (pinEntryStage == 1) "Set a Privacy PIN" else "Confirm Your PIN",
      style = typography.headlineLarge.copy(fontFamily = PlayfairDisplayFontFamily),
      color = colors.textHeadline,
      textAlign = TextAlign.Center
    )

    Surface(
      shape = BloomTheme.shapes.pill,
      color = colors.surfaceCardTint,
      border = BorderStroke(1.dp, colors.borderSubtle)
    ) {
      Text(
        text = "Optional",
        style = typography.labelMedium,
        color = colors.primaryAction,
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
      )
    }

    Text(
      text = if (pinEntryStage == 1) {
        "Create a 4-digit PIN to keep your cycle data private on this device."
      } else {
        "Re-enter the same 4 digits to confirm, or press backspace when empty to re-enter."
      },
      style = typography.bodyMedium,
      color = colors.textMuted,
      textAlign = TextAlign.Center
    )

    // Blush 4-dot PIN tray
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = colors.surfaceCardTint,
      border = BorderStroke(1.dp, colors.borderSubtle)
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        for (i in 0 until 4) {
          val filled = i < activePin.length
          Box(
            modifier = Modifier
              .size(16.dp)
              .clip(CircleShape)
              .background(if (filled) colors.primaryAccent else colors.surfaceCard)
              .border(
                width = 1.5.dp,
                color = if (filled) colors.primaryAccent else colors.borderHover,
                shape = CircleShape
              )
              .semantics {
                contentDescription = if (filled) "Digit ${i + 1} entered" else "Digit ${i + 1} empty"
              }
          )
        }
      }
    }

    if (pinError != null) {
      Text(
        text = pinError,
        style = typography.bodySmall,
        color = colors.error,
        textAlign = TextAlign.Center
      )
    }

    // Soft Sakura 3x4 oval-pill numeric keypad
    val rows = listOf(
      listOf("1", "2", "3"),
      listOf("4", "5", "6"),
      listOf("7", "8", "9"),
      listOf("", "0", "DEL")
    )
    Column(
      verticalArrangement = Arrangement.spacedBy(10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.fillMaxWidth()
    ) {
      rows.forEach { row ->
        Row(
          horizontalArrangement = Arrangement.spacedBy(14.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          row.forEach { key ->
            when (key) {
              "" -> Spacer(modifier = Modifier.size(width = 86.dp, height = 52.dp))
              "DEL" -> {
                Surface(
                  onClick = onBackspace,
                  shape = BloomTheme.shapes.pill,
                  color = colors.surfaceCardTint,
                  border = BorderStroke(1.dp, colors.borderSubtle),
                  modifier = Modifier
                    .size(width = 86.dp, height = 52.dp)
                    .testTag("onboarding_pin_backspace")
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(
                      imageVector = Icons.AutoMirrored.Filled.Backspace,
                      contentDescription = "Delete digit",
                      tint = colors.secondaryBrand,
                      modifier = Modifier.size(20.dp)
                    )
                  }
                }
              }
              else -> {
                Surface(
                  onClick = { onDigitPress(key) },
                  shape = BloomTheme.shapes.pill,
                  color = colors.surfaceCard,
                  border = BorderStroke(1.dp, colors.borderSubtle),
                  modifier = Modifier
                    .size(width = 86.dp, height = 52.dp)
                    .testTag("onboarding_pin_key_$key")
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text(
                      text = key,
                      style = typography.headlineSmall,
                      color = colors.textHeadline
                    )
                  }
                }
              }
            }
          }
        }
      }
    }

    Text(
      text = "You can enable or change your PIN anytime in Settings.",
      style = typography.bodySmall,
      color = colors.textMuted,
      textAlign = TextAlign.Center
    )

    BloomOnboardingDots(totalSteps = 4, currentStepIndex = 3)

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      BloomSecondaryOutlinedButton(
        text = "Skip",
        onClick = onSkip,
        modifier = Modifier
          .weight(1f)
          .testTag("onboarding_pin_skip_btn")
      )
      BloomPrimaryGradientButton(
        text = if (canConfirm) "Set PIN" else "Start",
        trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
        onClick = onConfirmPin,
        modifier = Modifier
          .weight(1f)
          .testTag("onboarding_next_btn")
      )
    }
  }
}
