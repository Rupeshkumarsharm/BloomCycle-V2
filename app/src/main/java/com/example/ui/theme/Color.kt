package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.domain.model.CyclePhase
import com.example.domain.model.FlowLevel

// ============================================================================
// Soft Sakura Wellness — Authoritative Palette (Colour DESIGN.md)
// ============================================================================

// Core Brand & Accent Roles
val SakuraPrimary = Color(0xFFD65A7F)           // Active states, selected cells, filled switches, CTA core
val SakuraPrimaryAction = Color(0xFFA23257)     // M3 primary (high-contrast rosewood-pink on light surfaces)
val SakuraOnPrimary = Color(0xFFFFFFFF)
val SakuraPrimaryContainer = Color(0xFFC24B6F)
val SakuraOnPrimaryContainer = Color(0xFFFFFBFF)
val SakuraInversePrimary = Color(0xFFFFB1C3)
val SakuraPrimaryGradientStart = Color(0xFFE0658B)
val SakuraPrimaryGradientEnd = Color(0xFFC94B73)
val SakuraPrimaryPressedStart = Color(0xFFD2567C)
val SakuraPrimaryPressedEnd = Color(0xFFBA3F66)

val SakuraSecondary = Color(0xFF763349)         // Deep plum-rosewood brand secondary & major icons
val SakuraSecondaryM3 = Color(0xFF8F485E)       // M3 secondary role
val SakuraOnSecondary = Color(0xFFFFFFFF)
val SakuraSecondaryContainer = Color(0xFFFBA2BB)
val SakuraOnSecondaryContainer = Color(0xFF78354B)

val SakuraTertiary = Color(0xFFF28C9F)          // Vibrant blossom highlight (progress, light pill fills)
val SakuraTertiaryM3 = Color(0xFF944053)        // M3 tertiary role
val SakuraOnTertiary = Color(0xFFFFFFFF)
val SakuraTertiaryContainer = Color(0xFFB2586B)
val SakuraOnTertiaryContainer = Color(0xFFFFFBFF)

// Fixed Tonal Roles (Colour DESIGN.md)
val SakuraPrimaryFixed = Color(0xFFFFD9E0)
val SakuraPrimaryFixedDim = Color(0xFFFFB1C3)
val SakuraOnPrimaryFixed = Color(0xFF3F0019)
val SakuraOnPrimaryFixedVariant = Color(0xFF861B42)

val SakuraSecondaryFixed = Color(0xFFFFD9E1)
val SakuraSecondaryFixedDim = Color(0xFFFFB1C6)
val SakuraOnSecondaryFixed = Color(0xFF3C041B)
val SakuraOnSecondaryFixedVariant = Color(0xFF733046)

val SakuraTertiaryFixed = Color(0xFFFFD9DE)
val SakuraTertiaryFixedDim = Color(0xFFFFB2BE)
val SakuraOnTertiaryFixed = Color(0xFF400015)
val SakuraOnTertiaryFixedVariant = Color(0xFF7A2C3E)

// Surface & Neutral Hierarchy (Light)
val SakuraRootBackground = Color(0xFFFFF5F7)    // Tier 0 ambient root blush background
val SakuraSurface = Color(0xFFFFF8F8)           // M3 surface & surface-bright
val SakuraSurfaceDim = Color(0xFFE1D8DA)
val SakuraSurfaceCard = Color(0xFFFFFFFF)       // Tier 1 pure white card (surface-container-lowest)
val SakuraSurfaceCardTint = Color(0xFFFFF0F4)   // Tier 1 tinted blush card
val SakuraSurfaceContainerLow = Color(0xFFFBF1F3)
val SakuraSurfaceContainer = Color(0xFFF5EBED)
val SakuraSurfaceContainerHigh = Color(0xFFEFE6E8)
val SakuraSurfaceContainerHighest = Color(0xFFEAE0E2)
val SakuraInverseSurface = Color(0xFF342F31)
val SakuraInverseOnSurface = Color(0xFFF8EEF0)
val SakuraSurfaceTint = Color(0xFFA5345A)

// Text, Outline & Elevation Tints (Light)
val SakuraTextHeadline = Color(0xFF5E1B33)      // Deep berry/rosewood headings
val SakuraTextBody = Color(0xFF451B27)          // Primary editorial & functional body
val SakuraTextMuted = Color(0xFF8A5F6E)         // Supporting hints, skip text, inactive labels
val SakuraOnSurface = Color(0xFF1F1A1C)
val SakuraOnSurfaceVariant = Color(0xFF564146)
val SakuraBorderSubtle = Color(0xFFF6D2DC)      // Hairline card/input/nav border
val SakuraBorderHover = Color(0xFFEAAEC0)       // Secondary outlined button border & hover stroke
val SakuraOutline = Color(0xFF897175)
val SakuraOutlineVariant = Color(0xFFDCBFC4)
val SakuraOverlayBackdrop = Color(0xD9FFF5F7)   // rgba(255, 245, 247, 0.85)
val SakuraShadowAmbient = Color(0x14D65A7F)     // rgba(214, 90, 127, 0.08)
val SakuraCtaGlow = Color(0x4DD65A7F)           // rgba(214, 90, 127, 0.30)
val SakuraNavPillLight = Color(0xFFFFE6EE)      // Active bottom-nav elongated rose pill

// Error Roles (Light)
val SakuraError = Color(0xFFBA1A1A)
val SakuraOnError = Color(0xFFFFFFFF)
val SakuraErrorContainer = Color(0xFFFFDAD6)
val SakuraOnErrorContainer = Color(0xFF93000A)

// Semantic Cycle Phase Palette (Light — exact hex values from Colour DESIGN.md)
val PhaseMenstrual = Color(0xFFE86988)
val PhaseMenstrualBg = Color(0xFFFFEBF0)
val PhaseMenstrualText = Color(0xFF7A1C37)

val PhaseFollicular = Color(0xFF8EB897)
val PhaseFollicularBg = Color(0xFFEFF8F1)
val PhaseFollicularText = Color(0xFF4D7A56)

val PhaseOvulation = Color(0xFFA384C6)
val PhaseOvulationBg = Color(0xFFF5EEFA)
val PhaseOvulationText = Color(0xFF5C3E82)

val PhaseLuteal = Color(0xFFF0A679)
val PhaseLutealBg = Color(0xFFFEF3EB)
val PhaseLutealText = Color(0xFF8C4B23)

// ============================================================================
// Harmonized Dark Soft Sakura Palette (Deep Plum-Rosewood)
// ============================================================================
val DarkSakuraBackground = Color(0xFF1A1115)
val DarkSakuraSurface = Color(0xFF23171C)
val DarkSakuraSurfaceCard = Color(0xFF2B1D23)
val DarkSakuraSurfaceCardTint = Color(0xFF332129)
val DarkSakuraSurfaceContainerLow = Color(0xFF271A20)
val DarkSakuraSurfaceContainer = Color(0xFF302027)
val DarkSakuraSurfaceContainerHigh = Color(0xFF3A2830)
val DarkSakuraSurfaceContainerHighest = Color(0xFF453039)

val DarkSakuraPrimary = Color(0xFFFFB1C3)
val DarkSakuraOnPrimary = Color(0xFF3F0019)
val DarkSakuraPrimaryContainer = Color(0xFF861B42)
val DarkSakuraOnPrimaryContainer = Color(0xFFFFD9E0)

val DarkSakuraSecondary = Color(0xFFE8B4C4)
val DarkSakuraOnSecondary = Color(0xFF3C041B)
val DarkSakuraSecondaryContainer = Color(0xFF5E2438)
val DarkSakuraOnSecondaryContainer = Color(0xFFFFD9E1)

val DarkSakuraTertiary = Color(0xFFFFB2BE)
val DarkSakuraOnTertiary = Color(0xFF400015)
val DarkSakuraTertiaryContainer = Color(0xFF7A2C3E)
val DarkSakuraOnTertiaryContainer = Color(0xFFFFD9DE)

val DarkSakuraTextHeadline = Color(0xFFFFE5EC)
val DarkSakuraTextBody = Color(0xFFF5DDE3)
val DarkSakuraTextMuted = Color(0xFFC7A5B0)
val DarkSakuraBorderSubtle = Color(0xFF4E3440)
val DarkSakuraBorderHover = Color(0xFF784E60)
val DarkSakuraOverlayBackdrop = Color(0xD91A1115)
val DarkSakuraNavPill = Color(0xFF4A2535)

val DarkPhaseMenstrualBg = Color(0xFF47202C)
val DarkPhaseMenstrualText = Color(0xFFFFB8CA)
val DarkPhaseFollicularBg = Color(0xFF203526)
val DarkPhaseFollicularText = Color(0xFFBCE0C3)
val DarkPhaseOvulationBg = Color(0xFF322544)
val DarkPhaseOvulationText = Color(0xFFD9C7EE)
val DarkPhaseLutealBg = Color(0xFF422A1B)
val DarkPhaseLutealText = Color(0xFFFCD0B2)

// ============================================================================
// Semantic Flow, Calendar & Phase Helpers (WCAG AA >= 4.5:1 verified)
// ============================================================================
val FlowLightColor = Color(0xFFF9C2D0)
val FlowMediumColor = PhaseMenstrual            // #E86988
val FlowHeavyColor = Color(0xFFB8385C)
val FlowVeryHeavyColor = Color(0xFF8A1F40)
val OnFlowLightColor = SakuraOnPrimaryFixed     // #3F0019 (contrast >= 5.5:1 on #E86988 & #F9C2D0)
val OnFlowDarkColor = Color.White               // contrast >= 5.4:1 on #B8385C & #8A1F40
val SpottingDotColor = PhaseLuteal              // #F0A679
val FertileAccentColor = PhaseFollicularText    // #4D7A56
val OvulationAccentColor = PhaseOvulation       // #A384C6
val MoodIndicatorColor = PhaseOvulation         // #A384C6

data class PhaseColorSpec(
  val accent: Color,
  val container: Color,
  val onContainer: Color,
  val border: Color
)

fun phaseColorsFor(phase: CyclePhase, isDarkTheme: Boolean): PhaseColorSpec = when (phase) {
  CyclePhase.MENSTRUAL -> if (isDarkTheme) {
    PhaseColorSpec(PhaseMenstrual, DarkPhaseMenstrualBg, DarkPhaseMenstrualText, PhaseMenstrual.copy(alpha = 0.45f))
  } else {
    PhaseColorSpec(PhaseMenstrual, PhaseMenstrualBg, PhaseMenstrualText, PhaseMenstrual.copy(alpha = 0.30f))
  }
  CyclePhase.FOLLICULAR -> if (isDarkTheme) {
    PhaseColorSpec(PhaseFollicular, DarkPhaseFollicularBg, DarkPhaseFollicularText, PhaseFollicular.copy(alpha = 0.45f))
  } else {
    PhaseColorSpec(PhaseFollicular, PhaseFollicularBg, PhaseFollicularText, PhaseFollicular.copy(alpha = 0.35f))
  }
  CyclePhase.FERTILE_WINDOW -> ovulationPhaseColors(isDarkTheme)
  CyclePhase.LUTEAL -> if (isDarkTheme) {
    PhaseColorSpec(PhaseLuteal, DarkPhaseLutealBg, DarkPhaseLutealText, PhaseLuteal.copy(alpha = 0.45f))
  } else {
    PhaseColorSpec(PhaseLuteal, PhaseLutealBg, PhaseLutealText, PhaseLuteal.copy(alpha = 0.35f))
  }
  CyclePhase.UNKNOWN -> if (isDarkTheme) {
    PhaseColorSpec(DarkSakuraPrimary, DarkSakuraSurfaceContainerHigh, DarkSakuraTextBody, DarkSakuraBorderSubtle)
  } else {
    PhaseColorSpec(SakuraPrimary, SakuraSurfaceCardTint, SakuraTextHeadline, SakuraBorderSubtle)
  }
}

fun ovulationPhaseColors(isDarkTheme: Boolean): PhaseColorSpec = if (isDarkTheme) {
  PhaseColorSpec(PhaseOvulation, DarkPhaseOvulationBg, DarkPhaseOvulationText, PhaseOvulation.copy(alpha = 0.45f))
} else {
  PhaseColorSpec(PhaseOvulation, PhaseOvulationBg, PhaseOvulationText, PhaseOvulation.copy(alpha = 0.35f))
}

// Dashboard Hero Banner Tokens (WCAG AA >= 4.5:1 in both Light and Dark themes)
val HeroLightStart = Color(0xFFA23257)          // SakuraPrimaryAction
val HeroLightMid = Color(0xFF96294E)
val HeroLightEnd = Color(0xFF7D2444)            // Deep rosewood stop
val HeroDarkOnPrimary = SakuraOnPrimaryFixed    // #3F0019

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
    gradientStops = listOf(DarkSakuraPrimary, Color(0xFFF6A1B6), Color(0xFFF4B998)),
    onHero = HeroDarkOnPrimary,
    badgeContainer = DarkSakuraSurface,
    onBadge = DarkSakuraTextHeadline,
    primaryButtonContainer = DarkSakuraSurface,
    primaryButtonContent = DarkSakuraTextHeadline,
    outlinedButtonBorder = HeroDarkOnPrimary.copy(alpha = 0.7f)
  )
} else {
  HeroBannerColors(
    gradientStops = listOf(HeroLightStart, HeroLightMid, HeroLightEnd),
    onHero = Color.White,
    badgeContainer = SakuraSecondary,
    onBadge = Color.White,
    primaryButtonContainer = SakuraSurfaceCard,
    primaryButtonContent = SakuraTextHeadline,
    outlinedButtonBorder = Color.White.copy(alpha = 0.85f)
  )
}

fun flowCellBackgroundColor(
  flowLevel: FlowLevel?,
  isPeriod: Boolean
): Color = when (flowLevel) {
  FlowLevel.VERY_HEAVY -> FlowVeryHeavyColor
  FlowLevel.HEAVY -> FlowHeavyColor
  FlowLevel.MEDIUM -> FlowMediumColor
  FlowLevel.LIGHT -> FlowLightColor
  else -> if (isPeriod) FlowMediumColor else Color.Transparent
}

fun flowCellForegroundColor(
  flowLevel: FlowLevel?,
  isPeriod: Boolean,
  defaultOnSurface: Color
): Color = when {
  !isPeriod -> defaultOnSurface
  flowLevel == FlowLevel.VERY_HEAVY || flowLevel == FlowLevel.HEAVY -> OnFlowDarkColor
  else -> OnFlowLightColor
}
