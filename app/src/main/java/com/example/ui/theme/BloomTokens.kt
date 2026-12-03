package com.example.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Extended semantic color tokens from Colour DESIGN.md that complement MaterialTheme.colorScheme.
 */
@Immutable
data class BloomExtendedColors(
  val isDark: Boolean,
  val primaryAccent: Color,           // #D65A7F (SakuraPrimary)
  val primaryAction: Color,           // #A23257 (High-contrast M3 primary)
  val primaryGradientStart: Color,    // #E0658B
  val primaryGradientEnd: Color,      // #C94B73
  val primaryPressedStart: Color,     // #D2567C
  val primaryPressedEnd: Color,       // #BA3F66
  val secondaryBrand: Color,          // #763349
  val tertiaryAccent: Color,          // #F28C9F
  val rootBackground: Color,          // #FFF5F7 (Tier 0)
  val surfaceCard: Color,             // #FFFFFF (Tier 1 white)
  val surfaceCardTint: Color,         // #FFF0F4 (Tier 1 blush tint)
  val textHeadline: Color,            // #5E1B33
  val textBody: Color,                // #451B27
  val textMuted: Color,               // #8A5F6E
  val borderSubtle: Color,            // #F6D2DC
  val borderHover: Color,             // #EAAEC0
  val overlayBackdrop: Color,         // rgba(255, 245, 247, 0.85)
  val shadowAmbient: Color,           // rgba(214, 90, 127, 0.08)
  val ctaGlow: Color,                 // rgba(214, 90, 127, 0.30)
  val navActivePill: Color,
  val phaseMenstrual: Color,
  val phaseMenstrualBg: Color,
  val phaseMenstrualText: Color,
  val phaseFollicular: Color,
  val phaseFollicularBg: Color,
  val phaseFollicularText: Color,
  val phaseOvulation: Color,
  val phaseOvulationBg: Color,
  val phaseOvulationText: Color,
  val phaseLuteal: Color,
  val phaseLutealBg: Color,
  val phaseLutealText: Color,
  val error: Color
)

val LightBloomExtendedColors = BloomExtendedColors(
  isDark = false,
  primaryAccent = SakuraPrimary,
  primaryAction = SakuraPrimaryAction,
  primaryGradientStart = SakuraPrimaryGradientStart,
  primaryGradientEnd = SakuraPrimaryGradientEnd,
  primaryPressedStart = SakuraPrimaryPressedStart,
  primaryPressedEnd = SakuraPrimaryPressedEnd,
  secondaryBrand = SakuraSecondary,
  tertiaryAccent = SakuraTertiary,
  rootBackground = SakuraRootBackground,
  surfaceCard = SakuraSurfaceCard,
  surfaceCardTint = SakuraSurfaceCardTint,
  textHeadline = SakuraTextHeadline,
  textBody = SakuraTextBody,
  textMuted = SakuraTextMuted,
  borderSubtle = SakuraBorderSubtle,
  borderHover = SakuraBorderHover,
  overlayBackdrop = SakuraOverlayBackdrop,
  shadowAmbient = SakuraShadowAmbient,
  ctaGlow = SakuraCtaGlow,
  navActivePill = SakuraNavPillLight,
  phaseMenstrual = PhaseMenstrual,
  phaseMenstrualBg = PhaseMenstrualBg,
  phaseMenstrualText = PhaseMenstrualText,
  phaseFollicular = PhaseFollicular,
  phaseFollicularBg = PhaseFollicularBg,
  phaseFollicularText = PhaseFollicularText,
  phaseOvulation = PhaseOvulation,
  phaseOvulationBg = PhaseOvulationBg,
  phaseOvulationText = PhaseOvulationText,
  phaseLuteal = PhaseLuteal,
  phaseLutealBg = PhaseLutealBg,
  phaseLutealText = PhaseLutealText,
  error = SakuraError
)

val DarkBloomExtendedColors = BloomExtendedColors(
  isDark = true,
  primaryAccent = SakuraPrimary,
  primaryAction = DarkSakuraPrimary,
  primaryGradientStart = Color(0xFFD85B81),
  primaryGradientEnd = Color(0xFFB73D64),
  primaryPressedStart = Color(0xFFC84D73),
  primaryPressedEnd = Color(0xFFA63258),
  secondaryBrand = DarkSakuraSecondary,
  tertiaryAccent = SakuraTertiary,
  rootBackground = DarkSakuraBackground,
  surfaceCard = DarkSakuraSurfaceCard,
  surfaceCardTint = DarkSakuraSurfaceCardTint,
  textHeadline = DarkSakuraTextHeadline,
  textBody = DarkSakuraTextBody,
  textMuted = DarkSakuraTextMuted,
  borderSubtle = DarkSakuraBorderSubtle,
  borderHover = DarkSakuraBorderHover,
  overlayBackdrop = DarkSakuraOverlayBackdrop,
  shadowAmbient = Color(0x24000000),
  ctaGlow = Color(0x38D65A7F),
  navActivePill = DarkSakuraNavPill,
  phaseMenstrual = PhaseMenstrual,
  phaseMenstrualBg = DarkPhaseMenstrualBg,
  phaseMenstrualText = DarkPhaseMenstrualText,
  phaseFollicular = PhaseFollicular,
  phaseFollicularBg = DarkPhaseFollicularBg,
  phaseFollicularText = DarkPhaseFollicularText,
  phaseOvulation = PhaseOvulation,
  phaseOvulationBg = DarkPhaseOvulationBg,
  phaseOvulationText = DarkPhaseOvulationText,
  phaseLuteal = PhaseLuteal,
  phaseLutealBg = DarkPhaseLutealBg,
  phaseLutealText = DarkPhaseLutealText,
  error = Color(0xFFFFB4AB)
)

/**
 * Reusable shape tokens aligned to Colour DESIGN.md (`rounded` and `Components`).
 */
@Immutable
data class BloomShapeTokens(
  val sm: Shape = RoundedCornerShape(8.dp),           // 0.5rem
  val input: Shape = RoundedCornerShape(14.dp),       // 0.875rem — inputs, symptom/mood tiles
  val default: Shape = RoundedCornerShape(16.dp),     // 1rem — metric cards, compact modules
  val card: Shape = RoundedCornerShape(20.dp),        // 1.25rem — standard section cards
  val md: Shape = RoundedCornerShape(24.dp),          // 1.5rem — hero cards, large containers, dialogs
  val heroCard: Shape = RoundedCornerShape(24.dp),    // 1.5rem — hero cards alias
  val lg: Shape = RoundedCornerShape(32.dp),          // 2rem — elevated sheets / shells
  val xl: Shape = RoundedCornerShape(48.dp),          // 3rem
  val pill: Shape = CircleShape                       // 9999px — primary CTAs, chips, keypad, indicators
)

/**
 * Standard spacing & screen gutter tokens aligned to Colour DESIGN.md (`spacing`).
 */
@Immutable
data class BloomSpacingTokens(
  val xs: Dp = 4.dp,                                  // 0.25rem — calendar cell gap, micro gaps
  val sm: Dp = 8.dp,                                  // 0.5rem — gutter-sm
  val gutter: Dp = 12.dp,                             // 0.75rem — default vertical card stack gap
  val md: Dp = 14.dp,                                 // 0.875rem
  val screenMargin: Dp = 16.dp,                       // 1rem — compact mobile outer screen margin
  val cardPadding: Dp = 16.dp,                        // 1rem — standard card internal padding
  val lg: Dp = 20.dp,                                 // 1.25rem — generous card internal padding
  val screenMarginExpanded: Dp = 24.dp,               // 1.5rem — tablet/expanded viewport margin
  val xl: Dp = 28.dp,                                 // 1.75rem
  val xxl: Dp = 40.dp                                 // 2.5rem
)

/**
 * Surface tier elevation & hairline border widths from Colour DESIGN.md (`Elevation & Depth`).
 */
@Immutable
data class BloomElevationTokens(
  val tier0Root: Dp = 0.dp,                           // Ambient blush root viewport
  val tier1Card: Dp = 1.dp,                           // Crisp hairline card depth
  val tier2Floating: Dp = 6.dp,                       // Floating pills, nav bar, modals
  val ctaGlow: Dp = 8.dp,                             // Primary gradient CTA soft elevation
  val borderHairline: Dp = 1.dp,                      // Card / input / nav subtle border
  val borderOutlinedButton: Dp = 1.5.dp,              // Secondary outlined CTA & Today ring
  val buttonHeight: Dp = 52.dp,                       // Primary & secondary CTA pill height
  val keypadKeySize: Dp = 68.dp                       // PIN keypad target size
)

val LocalBloomColors = staticCompositionLocalOf { LightBloomExtendedColors }
val LocalBloomTypography = staticCompositionLocalOf { DefaultBloomTypographyTokens }
val LocalBloomShapes = staticCompositionLocalOf { BloomShapeTokens() }
val LocalBloomSpacing = staticCompositionLocalOf { BloomSpacingTokens() }
val LocalBloomElevation = staticCompositionLocalOf { BloomElevationTokens() }
