package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.model.CyclePhase
import com.example.ui.theme.BloomTheme
import com.example.ui.theme.phaseColorsFor

enum class BloomSurfaceTier {
  WHITE,
  BLUSH_TINT,
  HERO_ROSE,
  SUBTLE
}

/**
 * Editorial Playfair Display section heading with optional leading icon, subtitle, and trailing slot.
 */
@Composable
fun BloomSectionHeading(
  title: String,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
  icon: ImageVector? = null,
  iconTint: Color = BloomTheme.colors.primaryAction,
  trailingContent: (@Composable () -> Unit)? = null
) {
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography

  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Row(
      modifier = Modifier.weight(1f),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = iconTint,
          modifier = Modifier.size(20.dp)
        )
      }
      Column {
        Text(
          text = title,
          style = typography.headlineSmall,
          color = colors.textHeadline
        )
        if (!subtitle.isNullOrBlank()) {
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = subtitle,
            style = typography.bodyMedium,
            color = colors.textMuted
          )
        }
      }
    }
    if (trailingContent != null) {
      Spacer(modifier = Modifier.width(8.dp))
      trailingContent()
    }
  }
}

/**
 * Soft Sakura rounded surface card with hairline pink border, subtle ambient rose elevation,
 * optional click behavior, and optional card-scoped botanical decoration.
 */
@Composable
fun BloomSurfaceCard(
  modifier: Modifier = Modifier,
  tier: BloomSurfaceTier = BloomSurfaceTier.WHITE,
  shape: Shape = BloomTheme.shapes.card,
  contentPadding: PaddingValues = PaddingValues(BloomTheme.spacing.cardPadding),
  botanicalPlacements: List<BotanicalPlacement> = BotanicalPresets.None,
  onClick: (() -> Unit)? = null,
  content: @Composable ColumnScope.() -> Unit
) {
  val colors = BloomTheme.colors
  val elevation = BloomTheme.elevation

  val containerColor = when (tier) {
    BloomSurfaceTier.WHITE -> colors.surfaceCard
    BloomSurfaceTier.BLUSH_TINT -> colors.surfaceCardTint
    BloomSurfaceTier.HERO_ROSE -> colors.surfaceCardTint
    BloomSurfaceTier.SUBTLE -> MaterialTheme.colorScheme.surfaceContainerLow
  }

  val borderColor = colors.borderSubtle
  val cardShadow = if (tier == BloomSurfaceTier.SUBTLE) 0.dp else elevation.tier1Card

  val baseModifier = modifier
    .shadow(
      elevation = cardShadow,
      shape = shape,
      ambientColor = colors.shadowAmbient,
      spotColor = colors.shadowAmbient
    )
    .clip(shape)
    .then(
      if (tier == BloomSurfaceTier.HERO_ROSE) {
        Modifier.background(
          Brush.linearGradient(
            listOf(
              colors.surfaceCardTint,
              if (colors.isDark) Color(0xFF432533) else Color(0xFFFFDCE8)
            )
          )
        )
      } else {
        Modifier.background(containerColor)
      }
    )
    .border(BorderStroke(elevation.borderHairline, borderColor), shape)
    .then(
      if (onClick != null) {
        Modifier.clickable(onClick = onClick)
      } else {
        Modifier
      }
    )

  Box(modifier = baseModifier) {
    if (botanicalPlacements.isNotEmpty()) {
      BotanicalDecorativeLayer(
        placements = botanicalPlacements,
        modifier = Modifier.matchParentSize()
      )
    }
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(contentPadding),
      content = content
    )
  }
}

/**
 * Compact metric summary card (e.g., Total Cycles, Avg. Cycle Length, Average Sleep, Top Mood).
 */
@Composable
fun BloomMetricCard(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
  sublabel: String? = null,
  icon: ImageVector? = null,
  iconContainerColor: Color = BloomTheme.colors.surfaceCardTint,
  iconTint: Color = BloomTheme.colors.primaryAction,
  centered: Boolean = false,
  onClick: (() -> Unit)? = null
) {
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography

  BloomSurfaceCard(
    modifier = modifier,
    tier = BloomSurfaceTier.WHITE,
    shape = BloomTheme.shapes.default,
    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
    onClick = onClick
  ) {
    if (centered) {
      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        if (icon != null) {
          Box(
            modifier = Modifier
              .size(32.dp)
              .clip(CircleShape)
              .background(iconContainerColor),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = icon,
              contentDescription = null,
              tint = iconTint,
              modifier = Modifier.size(18.dp)
            )
          }
        }
        Text(
          text = label,
          style = typography.bodySmall,
          color = colors.textMuted,
          textAlign = TextAlign.Center,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = value,
          style = typography.headlineSmall,
          color = colors.textHeadline,
          textAlign = TextAlign.Center,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        if (!sublabel.isNullOrBlank()) {
          Text(
            text = sublabel,
            style = typography.bodySmall,
            color = colors.primaryAction,
            textAlign = TextAlign.Center,
            maxLines = 1
          )
        }
      }
    } else {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        if (icon != null) {
          Box(
            modifier = Modifier
              .size(38.dp)
              .clip(CircleShape)
              .background(iconContainerColor),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = icon,
              contentDescription = null,
              tint = iconTint,
              modifier = Modifier.size(20.dp)
            )
          }
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = label,
            style = typography.bodySmall,
            color = colors.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Text(
            text = value,
            style = typography.headlineSmall,
            color = colors.textHeadline,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          if (!sublabel.isNullOrBlank()) {
            Text(
              text = sublabel,
              style = typography.bodySmall,
              color = colors.primaryAction,
              maxLines = 1
            )
          }
        }
      }
    }
  }
}

/**
 * Primary Sakura gradient pill CTA button (`height = 52dp`, `#E0658B -> #C94B73`).
 */
@Composable
fun BloomPrimaryGradientButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  leadingIcon: ImageVector? = null,
  trailingIcon: ImageVector? = null
) {
  val colors = BloomTheme.colors
  val elevation = BloomTheme.elevation
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()

  val gradient = when {
    !enabled -> listOf(
      colors.borderHover.copy(alpha = 0.65f),
      colors.borderHover.copy(alpha = 0.65f)
    )
    isPressed -> listOf(colors.primaryPressedStart, colors.primaryPressedEnd)
    else -> listOf(colors.primaryGradientStart, colors.primaryGradientEnd)
  }

  Box(
    modifier = modifier
      .defaultMinSize(minWidth = 48.dp, minHeight = elevation.buttonHeight)
      .shadow(
        elevation = if (enabled && !isPressed) elevation.ctaGlow else 2.dp,
        shape = BloomTheme.shapes.pill,
        ambientColor = colors.ctaGlow,
        spotColor = colors.ctaGlow
      )
      .clip(BloomTheme.shapes.pill)
      .background(Brush.horizontalGradient(gradient))
      .clickable(
        enabled = enabled,
        interactionSource = interactionSource,
        indication = ripple(bounded = true, color = Color.White),
        role = Role.Button,
        onClick = onClick
      )
      .padding(horizontal = 24.dp, vertical = 12.dp),
    contentAlignment = Alignment.Center
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      if (leadingIcon != null) {
        Icon(
          imageVector = leadingIcon,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(18.dp)
        )
      }
      Text(
        text = text,
        style = BloomTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
        color = Color.White,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      if (trailingIcon != null) {
        Icon(
          imageVector = trailingIcon,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(18.dp)
        )
      }
    }
  }
}

/**
 * Secondary outlined pill button (`height = 52dp`, `1.5dp` `#EAAEC0` border, `#763349` label).
 */
@Composable
fun BloomSecondaryOutlinedButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  leadingIcon: ImageVector? = null
) {
  val colors = BloomTheme.colors
  val elevation = BloomTheme.elevation

  OutlinedButton(
    onClick = onClick,
    enabled = enabled,
    shape = BloomTheme.shapes.pill,
    border = BorderStroke(
      width = elevation.borderOutlinedButton,
      color = if (enabled) colors.borderHover else colors.borderSubtle
    ),
    colors = ButtonDefaults.outlinedButtonColors(
      containerColor = colors.surfaceCard.copy(alpha = 0.85f),
      contentColor = colors.secondaryBrand,
      disabledContentColor = colors.textMuted
    ),
    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    modifier = modifier.defaultMinSize(minWidth = 48.dp, minHeight = elevation.buttonHeight)
  ) {
    if (leadingIcon != null) {
      Icon(
        imageVector = leadingIcon,
        contentDescription = null,
        modifier = Modifier.size(18.dp)
      )
      Spacer(modifier = Modifier.width(8.dp))
    }
    Text(
      text = text,
      style = BloomTheme.typography.labelLarge,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis
    )
  }
}

/**
 * Unbordered subtle action/skip text button (`#8A5F6E`, >= 48dp accessible touch target).
 */
@Composable
fun BloomTextActionButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  color: Color = BloomTheme.colors.textMuted
) {
  TextButton(
    onClick = onClick,
    modifier = modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
  ) {
    Text(
      text = text,
      style = BloomTheme.typography.labelLarge,
      color = color
    )
  }
}

/**
 * Selectable Soft Sakura chip / symptom tile.
 * Unselected: white/blush fill + `#F6D2DC` border.
 * Selected: `#D65A7F` fill, white text/icon, and optional miniature checkmark indicator.
 */
@Composable
fun BloomSelectableChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
  showCheckBadge: Boolean = true,
  shape: Shape = BloomTheme.shapes.input
) {
  val colors = BloomTheme.colors
  val containerColor = if (selected) colors.primaryAccent else colors.surfaceCard
  val contentColor = if (selected) Color.White else colors.textBody
  val borderColor = if (selected) colors.primaryAccent else colors.borderSubtle

  Surface(
    onClick = onClick,
    modifier = modifier
      .defaultMinSize(minHeight = 48.dp)
      .semantics { this.selected = selected },
    shape = shape,
    color = containerColor,
    border = BorderStroke(BloomTheme.elevation.borderHairline, borderColor)
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = if (selected) Color.White else colors.primaryAction,
          modifier = Modifier.size(16.dp)
        )
      }
      Text(
        text = label,
        style = BloomTheme.typography.labelMedium,
        color = contentColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      if (selected && showCheckBadge) {
        Box(
          modifier = Modifier
            .size(16.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.25f)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Filled.Check,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(11.dp)
          )
        }
      }
    }
  }
}

/**
 * Horizontal pill segmented selector (e.g., "All Cycles | Last 6 | Last 12",
 * "This Cycle | 3 Cycles | 6 Cycles | 12 Cycles").
 */
@Composable
fun <T> BloomSegmentedControl(
  options: List<T>,
  selectedOption: T,
  labelFor: (T) -> String,
  onSelect: (T) -> Unit,
  modifier: Modifier = Modifier,
  testTagPrefix: String? = null
) {
  val colors = BloomTheme.colors

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = BloomTheme.shapes.pill,
    color = colors.surfaceCard,
    border = BorderStroke(BloomTheme.elevation.borderHairline, colors.borderSubtle)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(4.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      options.forEachIndexed { idx, option ->
        val isSelected = option == selectedOption
        val pillBrush = Brush.horizontalGradient(
          listOf(colors.primaryGradientStart, colors.primaryGradientEnd)
        )
        Box(
          modifier = Modifier
            .weight(1f)
            .defaultMinSize(minHeight = 48.dp)
            .clip(BloomTheme.shapes.pill)
            .then(
              if (isSelected) Modifier.background(pillBrush) else Modifier.background(Color.Transparent)
            )
            .then(
              if (testTagPrefix != null) Modifier.testTag("${testTagPrefix}_$idx")
              else Modifier
            )
            .semantics { selected = isSelected }
            .clickable(role = Role.Tab) { onSelect(option) }
            .padding(horizontal = 8.dp, vertical = 8.dp),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = labelFor(option),
            style = BloomTheme.typography.labelMedium,
            color = if (isSelected) Color.White else colors.textBody,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
      }
    }
  }
}

/**
 * Softly rounded input field (`14dp` radius, `#FFFFFF` fill, `#F6D2DC` hairline border).
 */
@Composable
fun BloomTextField(
  value: String,
  onValueChange: (String) -> Unit,
  modifier: Modifier = Modifier,
  label: String? = null,
  placeholder: String? = null,
  leadingIcon: (@Composable () -> Unit)? = null,
  trailingIcon: (@Composable () -> Unit)? = null,
  supportingText: (@Composable () -> Unit)? = null,
  isError: Boolean = false,
  readOnly: Boolean = false,
  singleLine: Boolean = true,
  minLines: Int = 1,
  maxLines: Int = if (singleLine) 1 else 5,
  keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
  keyboardActions: KeyboardActions = KeyboardActions.Default
) {
  val colors = BloomTheme.colors

  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    modifier = modifier.fillMaxWidth(),
    label = label?.let { { Text(it) } },
    placeholder = placeholder?.let { { Text(it, color = colors.textMuted) } },
    leadingIcon = leadingIcon,
    trailingIcon = trailingIcon,
    supportingText = supportingText,
    isError = isError,
    readOnly = readOnly,
    singleLine = singleLine,
    minLines = minLines,
    maxLines = maxLines,
    shape = BloomTheme.shapes.input,
    keyboardOptions = keyboardOptions,
    keyboardActions = keyboardActions,
    colors = OutlinedTextFieldDefaults.colors(
      focusedContainerColor = colors.surfaceCard,
      unfocusedContainerColor = colors.surfaceCard,
      disabledContainerColor = colors.surfaceCardTint,
      focusedBorderColor = colors.primaryAccent,
      unfocusedBorderColor = colors.borderSubtle,
      focusedTextColor = colors.textBody,
      unfocusedTextColor = colors.textBody,
      focusedLabelColor = colors.primaryAction,
      unfocusedLabelColor = colors.textMuted,
      cursorColor = colors.primaryAccent
    )
  )
}

/**
 * Semantic Cycle Phase pill badge using the exact Colour DESIGN.md phase colors and icons.
 */
@Composable
fun BloomPhaseBadge(
  phase: CyclePhase,
  modifier: Modifier = Modifier,
  labelOverride: String? = null
) {
  val spec = phaseColorsFor(phase, BloomTheme.colors.isDark)
  val icon = when (phase) {
    CyclePhase.MENSTRUAL -> Icons.Filled.WaterDrop
    CyclePhase.FOLLICULAR -> Icons.Filled.Eco
    CyclePhase.FERTILE_WINDOW -> Icons.Filled.LocalFlorist
    CyclePhase.LUTEAL -> Icons.Filled.NightlightRound
    CyclePhase.UNKNOWN -> Icons.Filled.LocalFlorist
  }

  Surface(
    modifier = modifier,
    shape = BloomTheme.shapes.pill,
    color = spec.container,
    border = BorderStroke(1.dp, spec.border)
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = spec.onContainer,
        modifier = Modifier.size(14.dp)
      )
      Text(
        text = labelOverride ?: phase.label,
        style = BloomTheme.typography.labelMedium,
        color = spec.onContainer,
        maxLines = 1
      )
    }
  }
}

/**
 * Soft pill linear progress indicator (e.g., "This Cycle" progress bar and symptom frequency bars).
 */
@Composable
fun BloomProgressBar(
  progress: Float,
  modifier: Modifier = Modifier,
  height: Dp = 10.dp,
  trackColor: Color = BloomTheme.colors.borderSubtle.copy(alpha = 0.7f),
  fillStartColor: Color = BloomTheme.colors.tertiaryAccent,
  fillEndColor: Color = BloomTheme.colors.primaryAccent
) {
  val clamped = progress.coerceIn(0f, 1f)
  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(height)
      .clip(BloomTheme.shapes.pill)
      .background(trackColor)
  ) {
    if (clamped > 0f) {
      Box(
        modifier = Modifier
          .fillMaxWidth(clamped)
          .height(height)
          .clip(BloomTheme.shapes.pill)
          .background(Brush.horizontalGradient(listOf(fillStartColor, fillEndColor)))
      )
    }
  }
}

/**
 * Onboarding step indicator dots (e.g., 4 steps on Privacy Pledge / Past Cycles).
 */
@Composable
fun BloomOnboardingDots(
  totalSteps: Int,
  currentStepIndex: Int,
  modifier: Modifier = Modifier
) {
  val colors = BloomTheme.colors
  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    for (idx in 0 until totalSteps) {
      val active = idx == currentStepIndex
      Box(
        modifier = Modifier
          .size(if (active) 9.dp else 7.dp)
          .clip(CircleShape)
          .background(if (active) colors.primaryAccent else colors.borderHover.copy(alpha = 0.55f))
      )
    }
  }
}

/**
 * Circular Soft Sakura cycle progress ring (used on Daily Log – More Details and Cycle Details).
 */
@Composable
fun BloomCycleRingProgress(
  progress: Float,
  modifier: Modifier = Modifier,
  size: Dp = 84.dp,
  strokeWidth: Dp = 6.dp,
  centerContent: @Composable BoxScope.() -> Unit
) {
  val clamped = progress.coerceIn(0f, 1f)
  val colors = BloomTheme.colors
  val trackColor = colors.borderSubtle
  val sweepStart = colors.tertiaryAccent
  val sweepEnd = colors.primaryAccent

  Box(
    modifier = modifier.size(size),
    contentAlignment = Alignment.Center
  ) {
    Canvas(modifier = Modifier.matchParentSize()) {
      val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
      drawArc(
        color = trackColor,
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        style = stroke
      )
      if (clamped > 0f) {
        drawArc(
          brush = Brush.sweepGradient(listOf(sweepStart, sweepEnd, sweepStart)),
          startAngle = -90f,
          sweepAngle = 360f * clamped,
          useCenter = false,
          style = stroke
        )
      }
    }
    centerContent()
  }
}
