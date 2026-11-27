package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.BloomTheme
import com.example.ui.theme.SakuraPrimaryFixed
import com.example.ui.theme.SakuraTertiary

/**
 * Reusable transparent watercolor sakura motifs extracted from the supplied BloomCycle
 * reference artwork. Never uses complete screenshots as backgrounds; each motif is placed,
 * sized, rotated, and faded independently per screen.
 */
enum class BotanicalMotif(@param:DrawableRes val drawableRes: Int) {
  TOP_RIGHT_BRANCH(R.drawable.botanical_sakura_top_right),
  TOP_LEFT_BRANCH(R.drawable.botanical_sakura_top_left),
  BOTTOM_LEFT_SPRAY(R.drawable.botanical_sakura_bottom_left),
  BOTTOM_RIGHT_CLUSTER(R.drawable.botanical_sakura_bottom_right),
  HERO_BLOSSOM(R.drawable.botanical_sakura_hero_blossom),
  FLOATING_PETAL(R.drawable.botanical_sakura_petal)
}

/**
 * Screen- or card-specific botanical placement descriptor. Allows distinct decorative density
 * and framing per screen without forcing identical layouts across the application.
 */
@Immutable
data class BotanicalPlacement(
  val motif: BotanicalMotif,
  val alignment: Alignment,
  val width: Dp,
  val height: Dp,
  val offsetX: Dp = 0.dp,
  val offsetY: Dp = 0.dp,
  val alpha: Float = 0.92f,
  val rotationDegrees: Float = 0f,
  val flipHorizontal: Boolean = false
)

/**
 * Curated per-screen botanical placement presets matching the supplied reference compositions.
 */
object BotanicalPresets {
  val None: List<BotanicalPlacement> = emptyList()

  val HeaderCornerAccent: List<BotanicalPlacement> = listOf(
    BotanicalPlacement(
      motif = BotanicalMotif.TOP_RIGHT_BRANCH,
      alignment = Alignment.TopEnd,
      width = 132.dp,
      height = 148.dp,
      offsetX = 14.dp,
      offsetY = (-6).dp,
      alpha = 0.88f
    )
  )

  val HeaderAndFooterSubtle: List<BotanicalPlacement> = listOf(
    BotanicalPlacement(
      motif = BotanicalMotif.TOP_RIGHT_BRANCH,
      alignment = Alignment.TopEnd,
      width = 132.dp,
      height = 148.dp,
      offsetX = 14.dp,
      offsetY = (-6).dp,
      alpha = 0.86f
    ),
    BotanicalPlacement(
      motif = BotanicalMotif.BOTTOM_RIGHT_CLUSTER,
      alignment = Alignment.BottomEnd,
      width = 128.dp,
      height = 96.dp,
      offsetX = 10.dp,
      offsetY = 6.dp,
      alpha = 0.84f
    )
  )

  val PinLockCorners: List<BotanicalPlacement> = listOf(
    BotanicalPlacement(
      motif = BotanicalMotif.TOP_RIGHT_BRANCH,
      alignment = Alignment.TopEnd,
      width = 152.dp,
      height = 172.dp,
      offsetX = 10.dp,
      offsetY = (-6).dp,
      alpha = 0.92f
    ),
    BotanicalPlacement(
      motif = BotanicalMotif.FLOATING_PETAL,
      alignment = Alignment.TopStart,
      width = 30.dp,
      height = 28.dp,
      offsetX = 56.dp,
      offsetY = 68.dp,
      alpha = 0.78f,
      rotationDegrees = -18f
    ),
    BotanicalPlacement(
      motif = BotanicalMotif.BOTTOM_LEFT_SPRAY,
      alignment = Alignment.BottomStart,
      width = 156.dp,
      height = 146.dp,
      offsetX = (-10).dp,
      offsetY = 8.dp,
      alpha = 0.92f
    )
  )

  val OnboardingPledgeCorners: List<BotanicalPlacement> = listOf(
    BotanicalPlacement(
      motif = BotanicalMotif.TOP_LEFT_BRANCH,
      alignment = Alignment.TopStart,
      width = 144.dp,
      height = 156.dp,
      offsetX = (-10).dp,
      offsetY = (-8).dp,
      alpha = 0.90f
    ),
    BotanicalPlacement(
      motif = BotanicalMotif.BOTTOM_RIGHT_CLUSTER,
      alignment = Alignment.BottomEnd,
      width = 136.dp,
      height = 104.dp,
      offsetX = 8.dp,
      offsetY = (-44).dp,
      alpha = 0.88f
    )
  )

  val HeroCardRightBlossom: List<BotanicalPlacement> = listOf(
    BotanicalPlacement(
      motif = BotanicalMotif.HERO_BLOSSOM,
      alignment = Alignment.BottomEnd,
      width = 138.dp,
      height = 166.dp,
      offsetX = 8.dp,
      offsetY = 10.dp,
      alpha = 0.94f
    )
  )

  val DualBottomCorners: List<BotanicalPlacement> = listOf(
    BotanicalPlacement(
      motif = BotanicalMotif.BOTTOM_LEFT_SPRAY,
      alignment = Alignment.BottomStart,
      width = 112.dp,
      height = 104.dp,
      offsetX = (-14).dp,
      offsetY = 12.dp,
      alpha = 0.80f
    ),
    BotanicalPlacement(
      motif = BotanicalMotif.BOTTOM_RIGHT_CLUSTER,
      alignment = Alignment.BottomEnd,
      width = 116.dp,
      height = 88.dp,
      offsetX = 12.dp,
      offsetY = 10.dp,
      alpha = 0.80f
    )
  )
}

/**
 * Non-interactive botanical overlay layer placed behind screen or card content.
 * Automatically lowers decorative opacity in dark mode and clears semantics for TalkBack.
 */
@Composable
fun BotanicalDecorativeLayer(
  placements: List<BotanicalPlacement>,
  modifier: Modifier = Modifier,
  includeBottomWave: Boolean = false,
  bottomWaveHeight: Dp = 84.dp
) {
  val isDark = BloomTheme.colors.isDark
  val darkOpacityFactor = if (isDark) 0.42f else 1f

  Box(
    modifier = modifier
      .fillMaxSize()
      .clipToBounds()
      .clearAndSetSemantics {}
  ) {
    if (includeBottomWave) {
      SakuraBottomWave(
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .fillMaxWidth()
          .height(bottomWaveHeight)
      )
    }

    placements.forEach { placement ->
      Image(
        painter = painterResource(id = placement.motif.drawableRes),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = Modifier
          .align(placement.alignment)
          .offset(x = placement.offsetX, y = placement.offsetY)
          .size(width = placement.width, height = placement.height)
          .graphicsLayer {
            rotationZ = placement.rotationDegrees
            scaleX = if (placement.flipHorizontal) -1f else 1f
          }
          .alpha((placement.alpha * darkOpacityFactor).coerceIn(0f, 1f))
      )
    }
  }
}

/**
 * Layered soft sakura blush wave anchored at the bottom edge of focused onboarding and PIN flows.
 */
@Composable
fun SakuraBottomWave(
  modifier: Modifier = Modifier
) {
  val isDark = BloomTheme.colors.isDark
  val backColor = if (isDark) Color(0xFF3E222E).copy(alpha = 0.48f) else SakuraPrimaryFixed.copy(alpha = 0.55f)
  val frontStart = if (isDark) Color(0xFF53283A).copy(alpha = 0.46f) else SakuraTertiary.copy(alpha = 0.28f)
  val frontEnd = if (isDark) Color(0xFF3A1E2A).copy(alpha = 0.35f) else SakuraPrimaryFixed.copy(alpha = 0.42f)

  Canvas(
    modifier = modifier.clearAndSetSemantics {}
  ) {
    val w = size.width
    val h = size.height

    val backWave = Path().apply {
      moveTo(0f, h * 0.48f)
      cubicTo(w * 0.25f, h * 0.16f, w * 0.52f, h * 0.72f, w, h * 0.24f)
      lineTo(w, h)
      lineTo(0f, h)
      close()
    }
    drawPath(path = backWave, color = backColor)

    val frontWave = Path().apply {
      moveTo(0f, h * 0.64f)
      cubicTo(w * 0.30f, h * 0.36f, w * 0.64f, h * 0.90f, w, h * 0.46f)
      lineTo(w, h)
      lineTo(0f, h)
      close()
    }
    drawPath(
      path = frontWave,
      brush = Brush.horizontalGradient(listOf(frontStart, frontEnd))
    )
  }
}
