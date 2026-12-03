package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.model.CyclePhase
import com.example.ui.theme.BloomTheme
import com.example.ui.theme.PhaseFollicular
import com.example.ui.theme.PhaseLuteal
import com.example.ui.theme.PhaseMenstrual
import com.example.ui.theme.PhaseOvulation
import kotlin.math.abs

/**
 * Discreet copy helper when the user enables "Hide Sensitive Information" in Screen 14 Settings.
 * Keeps OS FLAG_SECURE window protection independent while redacting explicit cycle terms on-screen.
 */
object DiscreetCopy {
  fun phaseLabel(phase: CyclePhase, hideSensitive: Boolean): String {
    if (!hideSensitive) return phase.label
    return when (phase) {
      CyclePhase.MENSTRUAL -> "Phase 1 (Active)"
      CyclePhase.FOLLICULAR -> "Phase 2 (Recovery)"
      CyclePhase.FERTILE_WINDOW -> "Phase 3 (Peak)"
      CyclePhase.LUTEAL -> "Phase 4 (Wind-down)"
      CyclePhase.UNKNOWN -> "Building Baseline"
    }
  }

  fun nextEventTitle(hideSensitive: Boolean): String =
    if (hideSensitive) "Next Estimated Checkpoint" else "Estimated Next Period"

  fun periodTerm(hideSensitive: Boolean): String =
    if (hideSensitive) "Active Days" else "Period"

  fun fertileTerm(hideSensitive: Boolean): String =
    if (hideSensitive) "Peak Window" else "Fertile Window"

  fun ovulationTerm(hideSensitive: Boolean): String =
    if (hideSensitive) "Mid-Cycle Peak" else "Ovulation"
}

/**
 * Reusable Soft Sakura row with icon badge, title, optional subtitle/value, and Material 3 Switch.
 */
@Composable
fun BloomToggleRow(
  title: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
  icon: ImageVector? = null,
  iconTint: Color = BloomTheme.colors.primaryAction,
  enabled: Boolean = true,
  testTag: String? = null,
  onRowClick: (() -> Unit)? = null
) {
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography

  Row(
    modifier = modifier
      .fillMaxWidth()
      .defaultMinSize(minHeight = 56.dp)
      .then(
        if (onRowClick != null) Modifier.clickable(enabled = enabled, onClick = onRowClick)
        else Modifier
      )
      .padding(horizontal = 4.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    if (icon != null) {
      Box(
        modifier = Modifier
          .size(36.dp)
          .clip(CircleShape)
          .background(colors.surfaceCardTint),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = if (enabled) iconTint else colors.textMuted,
          modifier = Modifier.size(19.dp)
        )
      }
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = typography.titleSmall,
        color = if (enabled) colors.textHeadline else colors.textMuted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      if (!subtitle.isNullOrBlank()) {
        Text(
          text = subtitle,
          style = typography.bodySmall,
          color = colors.textMuted,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )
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
      modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier
    )
  }
}

/**
 * Reusable Soft Sakura chevron navigation/editor row.
 */
@Composable
fun BloomChevronRow(
  title: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
  trailingValue: String? = null,
  icon: ImageVector? = null,
  iconTint: Color = BloomTheme.colors.primaryAction,
  titleColor: Color = BloomTheme.colors.textHeadline,
  showChevron: Boolean = true
) {
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography

  Row(
    modifier = modifier
      .fillMaxWidth()
      .defaultMinSize(minHeight = 52.dp)
      .clip(RoundedCornerShape(12.dp))
      .clickable(role = Role.Button, onClick = onClick)
      .padding(horizontal = 4.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    if (icon != null) {
      Box(
        modifier = Modifier
          .size(36.dp)
          .clip(CircleShape)
          .background(colors.surfaceCardTint),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = iconTint,
          modifier = Modifier.size(19.dp)
        )
      }
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = typography.titleSmall,
        color = titleColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      if (!subtitle.isNullOrBlank()) {
        Text(
          text = subtitle,
          style = typography.bodySmall,
          color = colors.textMuted,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )
      }
    }
    if (!trailingValue.isNullOrBlank()) {
      Text(
        text = trailingValue,
        style = typography.labelLarge,
        color = colors.secondaryBrand,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
    if (showChevron) {
      Icon(
        imageVector = Icons.Filled.ChevronRight,
        contentDescription = null,
        tint = colors.textMuted,
        modifier = Modifier.size(20.dp)
      )
    }
  }
}

@Composable
fun BloomListDivider() {
  HorizontalDivider(
    thickness = 1.dp,
    color = BloomTheme.colors.borderSubtle.copy(alpha = 0.65f),
    modifier = Modifier.padding(vertical = 2.dp)
  )
}

/**
 * Smooth Soft Sakura area-line chart (used on Screen 11 Cycle Trend and Screen 13a Mood Trend).
 */
@Composable
fun BloomSmoothAreaChart(
  labels: List<String>,
  values: List<Float>,
  unitSuffix: String,
  modifier: Modifier = Modifier,
  chartHeight: Dp = 148.dp,
  lineColor: Color = BloomTheme.colors.primaryAccent
) {
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography

  if (values.isEmpty()) {
    Text(
      text = "Log more cycles to view trend data.",
      style = typography.bodySmall,
      color = colors.textMuted
    )
    return
  }

  var selectedIdx by remember(values.size) { mutableIntStateOf(values.lastIndex) }
  val safeIdx = selectedIdx.coerceIn(0, values.lastIndex)
  val minVal = (values.minOrNull() ?: 0f) - 1f
  val maxVal = (values.maxOrNull() ?: 1f) + 1f
  val span = (maxVal - minVal).coerceAtLeast(1f)

  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = labels.getOrElse(safeIdx) { "Point ${safeIdx + 1}" },
        style = typography.labelMedium,
        color = colors.textMuted
      )
      Surface(
        shape = BloomTheme.shapes.pill,
        color = colors.surfaceCardTint,
        border = BorderStroke(1.dp, colors.borderSubtle)
      ) {
        Text(
          text = "${values[safeIdx].toInt()}$unitSuffix",
          style = typography.labelMedium.copy(fontWeight = FontWeight.Bold),
          color = colors.primaryAction,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
        )
      }
    }

    Canvas(
      modifier = Modifier
        .fillMaxWidth()
        .height(chartHeight)
        .pointerInput(values) {
          detectTapGestures { offset ->
            val padH = 18.dp.toPx()
            val usableW = (size.width - padH * 2f).coerceAtLeast(1f)
            val stepX = if (values.size > 1) usableW / (values.size - 1) else 0f
            var closest = 0
            var bestDist = Float.MAX_VALUE
            for (i in values.indices) {
              val px = if (values.size > 1) padH + i * stepX else size.width / 2f
              val d = abs(offset.x - px)
              if (d < bestDist) {
                bestDist = d
                closest = i
              }
            }
            selectedIdx = closest
          }
        }
    ) {
      val padH = 18.dp.toPx()
      val padTop = 14.dp.toPx()
      val padBottom = 18.dp.toPx()
      val usableW = (size.width - padH * 2f).coerceAtLeast(1f)
      val usableH = (size.height - padTop - padBottom).coerceAtLeast(1f)

      // Soft horizontal grid lines
      for (g in 0..3) {
        val y = padTop + usableH * (g / 3f)
        drawLine(
          color = colors.borderSubtle.copy(alpha = 0.7f),
          start = Offset(padH, y),
          end = Offset(size.width - padH, y),
          strokeWidth = 1.dp.toPx()
        )
      }

      val points = values.mapIndexed { idx, v ->
        val x = if (values.size > 1) padH + usableW * (idx.toFloat() / (values.size - 1)) else size.width / 2f
        val norm = ((v - minVal) / span).coerceIn(0f, 1f)
        val y = padTop + usableH * (1f - norm)
        Offset(x, y)
      }

      if (points.size >= 2) {
        val linePath = Path().apply {
          moveTo(points.first().x, points.first().y)
          for (i in 0 until points.lastIndex) {
            val p0 = points[i]
            val p1 = points[i + 1]
            val cx = (p0.x + p1.x) / 2f
            cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
          }
        }

        val fillPath = Path().apply {
          addPath(linePath)
          lineTo(points.last().x, padTop + usableH)
          lineTo(points.first().x, padTop + usableH)
          close()
        }

        drawPath(
          path = fillPath,
          brush = Brush.verticalGradient(
            colors = listOf(lineColor.copy(alpha = 0.28f), lineColor.copy(alpha = 0.02f)),
            startY = padTop,
            endY = padTop + usableH
          )
        )

        drawPath(
          path = linePath,
          color = lineColor,
          style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )
      }

      points.forEachIndexed { idx, pt ->
        val isSel = idx == safeIdx
        drawCircle(
          color = Color.White,
          radius = if (isSel) 7.dp.toPx() else 5.dp.toPx(),
          center = pt
        )
        drawCircle(
          color = lineColor,
          radius = if (isSel) 5.dp.toPx() else 3.5.dp.toPx(),
          center = pt
        )
      }
    }

    // Compact X-axis labels
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      val displayLabels = if (labels.size <= 6) labels else listOf(
        labels.first(),
        labels[labels.size / 2],
        labels.last()
      )
      displayLabels.forEach { lbl ->
        Text(
          text = lbl,
          style = typography.bodySmall,
          color = colors.textMuted,
          maxLines = 1
        )
      }
    }
  }
}

/**
 * Soft Sakura Donut chart (used on Screen 11 Mood Analysis).
 */
@Composable
fun BloomDonutChart(
  slices: List<Pair<String, Float>>,
  colorsList: List<Color>,
  modifier: Modifier = Modifier,
  size: Dp = 104.dp,
  strokeWidth: Dp = 18.dp
) {
  val total = slices.sumOf { it.second.toDouble() }.toFloat().coerceAtLeast(0.001f)
  val trackColor = BloomTheme.colors.borderSubtle

  Canvas(modifier = modifier.size(size)) {
    val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Butt)
    if (slices.isEmpty()) {
      drawArc(
        color = trackColor,
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        style = stroke
      )
      return@Canvas
    }

    var startAngle = -90f
    slices.forEachIndexed { idx, (_, value) ->
      val sweep = (value / total) * 360f
      val color = colorsList[idx % colorsList.size]
      drawArc(
        color = color,
        startAngle = startAngle,
        sweepAngle = (sweep - 2f).coerceAtLeast(1f),
        useCenter = false,
        style = stroke
      )
      startAngle += sweep
    }
  }
}

/**
 * Soft Sakura rounded bar comparison chart (used on Screen 12 Cycle Comparison).
 */
@Composable
fun BloomRoundedBarChart(
  labels: List<String>,
  values: List<Float>,
  modifier: Modifier = Modifier,
  chartHeight: Dp = 112.dp
) {
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography
  if (values.isEmpty()) {
    Text(
      text = "Add 2+ cycles to compare.",
      style = typography.bodySmall,
      color = colors.textMuted
    )
    return
  }

  val maxV = (values.maxOrNull() ?: 30f).coerceAtLeast(1f)
  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Canvas(
      modifier = Modifier
        .fillMaxWidth()
        .height(chartHeight)
    ) {
      val count = values.size
      val slotW = size.width / count.coerceAtLeast(1)
      val barW = (slotW * 0.48f).coerceIn(10.dp.toPx(), 26.dp.toPx())
      val padTop = 8.dp.toPx()
      val usableH = (size.height - padTop).coerceAtLeast(1f)

      values.forEachIndexed { idx, v ->
        val h = (v / maxV).coerceIn(0.12f, 1f) * usableH
        val left = idx * slotW + (slotW - barW) / 2f
        val top = size.height - h
        val isLatest = idx == values.lastIndex
        drawRoundRect(
          brush = Brush.verticalGradient(
            listOf(
              if (isLatest) colors.primaryAccent else colors.tertiaryAccent,
              if (isLatest) colors.primaryGradientEnd else colors.tertiaryAccent.copy(alpha = 0.72f)
            )
          ),
          topLeft = Offset(left, top),
          size = Size(barW, h),
          cornerRadius = CornerRadius(barW / 2f, barW / 2f)
        )
      }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
      labels.forEach { lbl ->
        Text(
          text = lbl,
          style = typography.bodySmall,
          color = colors.textMuted,
          maxLines = 1
        )
      }
    }
  }
}

/**
 * Color-coded 4-phase cycle dot timeline (Screen 13a & 13b Cycle Timeline).
 */
@Composable
fun BloomCycleTimelineDots(
  totalDays: Int,
  periodDays: Int,
  modifier: Modifier = Modifier
) {
  val clampedTotal = totalDays.coerceIn(14, 40)
  val clampedPeriod = periodDays.coerceIn(1, clampedTotal)
  val ovulationDay = (clampedTotal - 14).coerceIn(clampedPeriod + 1, clampedTotal - 1)
  val fertileStart = (ovulationDay - 3).coerceAtLeast(clampedPeriod + 1)
  val fertileEnd = (ovulationDay + 1).coerceAtMost(clampedTotal)

  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(2.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      for (day in 1..clampedTotal) {
        val dotColor = when {
          day <= clampedPeriod -> PhaseMenstrual
          day == ovulationDay -> PhaseOvulation
          day in fertileStart..fertileEnd -> PhaseFollicular
          day < fertileStart -> PhaseFollicular.copy(alpha = 0.55f)
          else -> PhaseLuteal
        }
        Box(
          modifier = Modifier
            .weight(1f)
            .height(if (day == ovulationDay) 10.dp else 7.dp)
            .clip(CircleShape)
            .background(dotColor)
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      TimelineMiniLegend("Period", PhaseMenstrual)
      TimelineMiniLegend("Follicular", PhaseFollicular)
      TimelineMiniLegend("Ovulation", PhaseOvulation)
      TimelineMiniLegend("Luteal", PhaseLuteal)
    }
  }
}

@Composable
private fun TimelineMiniLegend(label: String, color: Color) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp)
  ) {
    Box(
      modifier = Modifier
        .size(8.dp)
        .clip(CircleShape)
        .background(color)
    )
    Text(
      text = label,
      style = BloomTheme.typography.bodySmall,
      color = BloomTheme.colors.textMuted
    )
  }
}
