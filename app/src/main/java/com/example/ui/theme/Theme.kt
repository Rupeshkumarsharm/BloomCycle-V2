package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.unit.dp

private val SakuraLightColorScheme = lightColorScheme(
  primary = SakuraPrimaryAction,
  onPrimary = SakuraOnPrimary,
  primaryContainer = SakuraPrimaryFixed,
  onPrimaryContainer = SakuraOnPrimaryFixed,
  inversePrimary = SakuraInversePrimary,
  secondary = SakuraSecondaryM3,
  onSecondary = SakuraOnSecondary,
  secondaryContainer = SakuraSecondaryFixed,
  onSecondaryContainer = SakuraOnSecondaryContainer,
  tertiary = SakuraTertiaryM3,
  onTertiary = SakuraOnTertiary,
  tertiaryContainer = SakuraTertiaryFixed,
  onTertiaryContainer = SakuraOnTertiaryFixed,
  background = SakuraRootBackground,
  onBackground = SakuraTextBody,
  surface = SakuraSurface,
  onSurface = SakuraOnSurface,
  surfaceVariant = SakuraSurfaceContainerHighest,
  onSurfaceVariant = SakuraOnSurfaceVariant,
  surfaceTint = SakuraSurfaceTint,
  inverseSurface = SakuraInverseSurface,
  inverseOnSurface = SakuraInverseOnSurface,
  surfaceBright = SakuraSurface,
  surfaceDim = SakuraSurfaceDim,
  surfaceContainerLowest = SakuraSurfaceCard,
  surfaceContainerLow = SakuraSurfaceContainerLow,
  surfaceContainer = SakuraSurfaceCardTint,
  surfaceContainerHigh = SakuraSurfaceContainerHigh,
  surfaceContainerHighest = SakuraSurfaceContainerHighest,
  outline = SakuraOutline,
  outlineVariant = SakuraBorderSubtle,
  error = SakuraError,
  onError = SakuraOnError,
  errorContainer = SakuraErrorContainer,
  onErrorContainer = SakuraOnErrorContainer
)

private val ColorErrorDark = androidx.compose.ui.graphics.Color(0xFFFFB4AB)
private val ColorOnErrorDark = androidx.compose.ui.graphics.Color(0xFF690005)
private val ColorErrorContainerDark = androidx.compose.ui.graphics.Color(0xFF93000A)
private val ColorOnErrorContainerDark = androidx.compose.ui.graphics.Color(0xFFFFDAD6)

private val SakuraDarkColorScheme = darkColorScheme(
  primary = DarkSakuraPrimary,
  onPrimary = DarkSakuraOnPrimary,
  primaryContainer = DarkSakuraPrimaryContainer,
  onPrimaryContainer = DarkSakuraOnPrimaryContainer,
  inversePrimary = SakuraPrimaryAction,
  secondary = DarkSakuraSecondary,
  onSecondary = DarkSakuraOnSecondary,
  secondaryContainer = DarkSakuraSecondaryContainer,
  onSecondaryContainer = DarkSakuraOnSecondaryContainer,
  tertiary = DarkSakuraTertiary,
  onTertiary = DarkSakuraOnTertiary,
  tertiaryContainer = DarkSakuraTertiaryContainer,
  onTertiaryContainer = DarkSakuraOnTertiaryContainer,
  background = DarkSakuraBackground,
  onBackground = DarkSakuraTextBody,
  surface = DarkSakuraSurface,
  onSurface = DarkSakuraTextBody,
  surfaceVariant = DarkSakuraSurfaceContainerHighest,
  onSurfaceVariant = DarkSakuraTextMuted,
  surfaceTint = DarkSakuraPrimary,
  inverseSurface = SakuraSurface,
  inverseOnSurface = SakuraOnSurface,
  surfaceBright = DarkSakuraSurfaceContainerHigh,
  surfaceDim = DarkSakuraBackground,
  surfaceContainerLowest = DarkSakuraSurfaceCard,
  surfaceContainerLow = DarkSakuraSurfaceContainerLow,
  surfaceContainer = DarkSakuraSurfaceCardTint,
  surfaceContainerHigh = DarkSakuraSurfaceContainerHigh,
  surfaceContainerHighest = DarkSakuraSurfaceContainerHighest,
  outline = DarkSakuraBorderHover,
  outlineVariant = DarkSakuraBorderSubtle,
  error = ColorErrorDark,
  onError = ColorOnErrorDark,
  errorContainer = ColorErrorContainerDark,
  onErrorContainer = ColorOnErrorContainerDark
)

private val BloomM3Shapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(14.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(32.dp)
)

/**
 * Convenience accessor for BloomCycle Soft Sakura design tokens inside any Composable.
 */
object BloomTheme {
  val colors: BloomExtendedColors
    @Composable
    @ReadOnlyComposable
    get() = LocalBloomColors.current

  val typography: BloomTypographyTokens
    @Composable
    @ReadOnlyComposable
    get() = LocalBloomTypography.current

  val shapes: BloomShapeTokens
    @Composable
    @ReadOnlyComposable
    get() = LocalBloomShapes.current

  val spacing: BloomSpacingTokens
    @Composable
    @ReadOnlyComposable
    get() = LocalBloomSpacing.current

  val elevation: BloomElevationTokens
    @Composable
    @ReadOnlyComposable
    get() = LocalBloomElevation.current
}

@Composable
fun BloomCycleTheme(
  darkThemePreference: String = "SYSTEM",
  content: @Composable () -> Unit
) {
  val useDark = when (darkThemePreference) {
    "DARK" -> true
    "LIGHT" -> false
    else -> isSystemInDarkTheme()
  }

  val extendedColors = if (useDark) DarkBloomExtendedColors else LightBloomExtendedColors

  CompositionLocalProvider(
    LocalBloomColors provides extendedColors,
    LocalBloomTypography provides DefaultBloomTypographyTokens,
    LocalBloomShapes provides BloomShapeTokens(),
    LocalBloomSpacing provides BloomSpacingTokens(),
    LocalBloomElevation provides BloomElevationTokens()
  ) {
    MaterialTheme(
      colorScheme = if (useDark) SakuraDarkColorScheme else SakuraLightColorScheme,
      typography = Typography,
      shapes = BloomM3Shapes,
      content = content
    )
  }
}
