package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

/**
 * Editorial serif for brand wordmark, screen headings, hero summary numbers, and section titles.
 * Bundled locally under SIL Open Font License 1.1 (see assets/FONT_LICENSES.txt).
 */
val PlayfairDisplayFontFamily = FontFamily(
  Font(R.font.playfair_display, FontWeight.Normal),
  Font(R.font.playfair_display, FontWeight.Medium),
  Font(R.font.playfair_display, FontWeight.SemiBold),
  Font(R.font.playfair_display, FontWeight.Bold)
)

/**
 * Geometric humanist sans-serif for controls, body copy, labels, calendar digits, and metrics.
 * Bundled locally under SIL Open Font License 1.1 (see assets/FONT_LICENSES.txt).
 */
val PlusJakartaSansFontFamily = FontFamily(
  Font(R.font.plus_jakarta_sans, FontWeight.Normal),
  Font(R.font.plus_jakarta_sans, FontWeight.Medium),
  Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
  Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

/**
 * Extended typography tokens preserving every named scale and tracking value in Colour DESIGN.md.
 */
data class BloomTypographyTokens(
  val display: TextStyle,
  val headlineLarge: TextStyle,
  val headlineLargeMobile: TextStyle,
  val headlineMedium: TextStyle,
  val headlineSmall: TextStyle,
  val titleLarge: TextStyle,
  val titleMedium: TextStyle,
  val titleSmall: TextStyle,
  val bodyLarge: TextStyle,
  val bodyMedium: TextStyle,
  val bodySmall: TextStyle,
  val labelLarge: TextStyle,
  val labelMedium: TextStyle,
  val labelSmall: TextStyle,
  val brandSub: TextStyle
)

val DefaultBloomTypographyTokens = BloomTypographyTokens(
  display = TextStyle(
    fontFamily = PlayfairDisplayFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 38.sp,
    lineHeight = 46.sp,
    letterSpacing = (-0.76).sp // -0.02em
  ),
  headlineLarge = TextStyle(
    fontFamily = PlayfairDisplayFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 30.sp,
    lineHeight = 38.sp,
    letterSpacing = (-0.30).sp // -0.01em
  ),
  headlineLargeMobile = TextStyle(
    fontFamily = PlayfairDisplayFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 26.sp,
    lineHeight = 34.sp,
    letterSpacing = (-0.26).sp // -0.01em
  ),
  headlineMedium = TextStyle(
    fontFamily = PlayfairDisplayFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 22.sp,
    lineHeight = 28.sp
  ),
  headlineSmall = TextStyle(
    fontFamily = PlayfairDisplayFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 18.sp,
    lineHeight = 24.sp
  ),
  titleLarge = TextStyle(
    fontFamily = PlayfairDisplayFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 18.sp,
    lineHeight = 24.sp
  ),
  titleMedium = TextStyle(
    fontFamily = PlusJakartaSansFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 16.sp,
    lineHeight = 22.sp
  ),
  titleSmall = TextStyle(
    fontFamily = PlusJakartaSansFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 14.sp,
    lineHeight = 20.sp
  ),
  bodyLarge = TextStyle(
    fontFamily = PlusJakartaSansFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 15.sp,
    lineHeight = 22.sp
  ),
  bodyMedium = TextStyle(
    fontFamily = PlusJakartaSansFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 13.sp,
    lineHeight = 19.sp
  ),
  bodySmall = TextStyle(
    fontFamily = PlusJakartaSansFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 12.sp,
    lineHeight = 16.sp
  ),
  labelLarge = TextStyle(
    fontFamily = PlusJakartaSansFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 14.sp,
    lineHeight = 18.sp
  ),
  labelMedium = TextStyle(
    fontFamily = PlusJakartaSansFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 12.sp,
    lineHeight = 16.sp,
    letterSpacing = 0.24.sp // 0.02em
  ),
  labelSmall = TextStyle(
    fontFamily = PlusJakartaSansFontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 10.sp,
    lineHeight = 14.sp,
    letterSpacing = 0.80.sp // 0.08em
  ),
  brandSub = TextStyle(
    fontFamily = PlusJakartaSansFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 10.sp,
    lineHeight = 14.sp,
    letterSpacing = 2.20.sp // 0.22em ("MENSTRUAL WELLNESS")
  )
)

/**
 * Material 3 Typography aligned with Soft Sakura Wellness hierarchy.
 */
val Typography = Typography(
  displayLarge = DefaultBloomTypographyTokens.display,
  displayMedium = DefaultBloomTypographyTokens.headlineLarge,
  displaySmall = DefaultBloomTypographyTokens.headlineLarge,
  headlineLarge = DefaultBloomTypographyTokens.headlineLargeMobile,
  headlineMedium = DefaultBloomTypographyTokens.headlineMedium,
  headlineSmall = DefaultBloomTypographyTokens.headlineSmall,
  titleLarge = TextStyle(
    fontFamily = PlayfairDisplayFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 18.sp,
    lineHeight = 24.sp
  ),
  titleMedium = DefaultBloomTypographyTokens.titleMedium,
  titleSmall = TextStyle(
    fontFamily = PlusJakartaSansFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 14.sp,
    lineHeight = 20.sp
  ),
  bodyLarge = DefaultBloomTypographyTokens.bodyLarge,
  bodyMedium = DefaultBloomTypographyTokens.bodyMedium,
  bodySmall = DefaultBloomTypographyTokens.bodySmall,
  labelLarge = DefaultBloomTypographyTokens.labelLarge,
  labelMedium = DefaultBloomTypographyTokens.labelMedium,
  labelSmall = DefaultBloomTypographyTokens.labelSmall
)
