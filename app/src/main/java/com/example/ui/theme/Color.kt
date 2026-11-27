package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Warm Terracotta Rose & Soft Cream Palette (Light)
val CreamBackground = Color(0xFFFFF9F5)
val CreamSurface = Color(0xFFFFFBF8)
val PetalCard = Color(0xFFFFF1EB)
val PetalCardHigh = Color(0xFFFBE6DF)
val SoftClayOutline = Color(0xFFEAD7D1)

val TerracottaRose = Color(0xFFC85A53)
val DeepTerracotta = Color(0xFF9E3B36)
val SoftBlushContainer = Color(0xFFFBDAD5)
val OnBlushContainer = Color(0xFF471513)

val BotanicalSage = Color(0xFF6B8772)
val SoftSageContainer = Color(0xFFE2ECE4)
val OnSageContainer = Color(0xFF1F3525)

val WarmAmber = Color(0xFFC98A4B)
val SoftAmberContainer = Color(0xFFF9EAD9)
val OnAmberContainer = Color(0xFF43290E)

val PlumEspresso = Color(0xFF2D1E22)
val MutedTaupe = Color(0xFF756166)

// Complementary Dark Wellness Palette (Deep Cocoa-Plum & Coral-Rose)
val DarkCocoaBackground = Color(0xFF1A1214)
val DarkEspressoSurface = Color(0xFF251A1D)
val DarkEspressoCard = Color(0xFF302226)
val DarkClayOutline = Color(0xFF4B373C)

val SoftCoralRose = Color(0xFFE88C84)
val DarkTerracottaContainer = Color(0xFF662925)
val DarkOnRoseContainer = Color(0xFFFFDAD6)

val DarkMutedSage = Color(0xFF94B59C)
val DarkSageContainer = Color(0xFF263A2B)
val DarkOnSageContainer = Color(0xFFCBE3D0)

val DarkWarmAmber = Color(0xFFE5AC72)
val DarkAmberContainer = Color(0xFF4D3319)
val DarkOnAmberContainer = Color(0xFFFADBB8)

val WarmIvory = Color(0xFFF7ECE9)
val SoftRoseGray = Color(0xFFCBB6BA)

// Semantic Cycle & Flow Indicators
val FlowLightColor = Color(0xFFEBA59E)
val FlowMediumColor = Color(0xFFD9726A)
val FlowHeavyColor = Color(0xFFBC4B44)
val FlowVeryHeavyColor = Color(0xFF9E3B36)
val OnFlowLightColor = PlumEspresso
val OnFlowDarkColor = Color.White
val SpottingDotColor = Color(0xFFC98A4B)
val FertileAccentColor = Color(0xFF6B8772)
val MoodIndicatorColor = Color(0xFF9E7B9B)

// Dashboard Hero Banner Tokens (WCAG AA >= 4.5:1 in both Light and Dark themes)
val HeroLightStart = Color(0xFFB0443E)
val HeroLightMid = Color(0xFFA63E38)
val HeroLightEnd = Color(0xFF9A552A)
val HeroDarkOnPrimary = Color(0xFF3E100E)

data class HeroBannerColors(
  val gradientStops: List<Color>,
  val onHero: Color,
  val badgeContainer: Color,
  val onBadge: Color,
  val primaryButtonContainer: Color,
  val primaryButtonContent: Color,
  val outlinedButtonBorder: Color
)

fun heroBannerColors(isDarkTheme: Boolean): HeroBannerColors = if (isDarkTheme) {
  HeroBannerColors(
    gradientStops = listOf(SoftCoralRose, SoftCoralRose, DarkWarmAmber),
    onHero = HeroDarkOnPrimary,
    badgeContainer = DarkEspressoSurface,
    onBadge = WarmIvory,
    primaryButtonContainer = DarkEspressoSurface,
    primaryButtonContent = WarmIvory,
    outlinedButtonBorder = HeroDarkOnPrimary.copy(alpha = 0.7f)
  )
} else {
  HeroBannerColors(
    gradientStops = listOf(HeroLightStart, HeroLightMid, HeroLightEnd),
    onHero = Color.White,
    badgeContainer = DeepTerracotta,
    onBadge = Color.White,
    primaryButtonContainer = CreamSurface,
    primaryButtonContent = DeepTerracotta,
    outlinedButtonBorder = Color.White.copy(alpha = 0.8f)
  )
}

fun flowCellBackgroundColor(
  flowLevel: com.example.domain.model.FlowLevel?,
  isPeriod: Boolean
): Color = when (flowLevel) {
  com.example.domain.model.FlowLevel.VERY_HEAVY -> FlowVeryHeavyColor
  com.example.domain.model.FlowLevel.HEAVY -> FlowHeavyColor
  com.example.domain.model.FlowLevel.MEDIUM -> FlowMediumColor
  com.example.domain.model.FlowLevel.LIGHT -> FlowLightColor
  else -> if (isPeriod) FlowMediumColor else Color.Transparent
}

fun flowCellForegroundColor(
  flowLevel: com.example.domain.model.FlowLevel?,
  isPeriod: Boolean,
  defaultOnSurface: Color
): Color = when {
  !isPeriod -> defaultOnSurface
  flowLevel == com.example.domain.model.FlowLevel.VERY_HEAVY ||
    flowLevel == com.example.domain.model.FlowLevel.HEAVY -> OnFlowDarkColor
  else -> OnFlowLightColor
}
