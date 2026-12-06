package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val OutfitFontFamily = FontFamily(
  Font(R.font.outfit, FontWeight.Normal),
)

val JakartaFontFamily = FontFamily(
  Font(R.font.plus_jakarta_sans, FontWeight.Normal),
)

val PoppinsFontFamily = FontFamily(
  Font(R.font.poppins, FontWeight.Normal),
)

fun typographyFor(preset: AwaazFontPreset): Typography {
  val displayFamily = when (preset) {
    AwaazFontPreset.MODERN_BOLD -> FontFamily.SansSerif
    AwaazFontPreset.POPPINS_PRO -> PoppinsFontFamily
    AwaazFontPreset.EDITORIAL -> OutfitFontFamily
    AwaazFontPreset.SOFT_FRIENDLY -> JakartaFontFamily
  }
  val bodyFamily = when (preset) {
    AwaazFontPreset.MODERN_BOLD -> FontFamily.SansSerif
    AwaazFontPreset.POPPINS_PRO -> PoppinsFontFamily
    AwaazFontPreset.EDITORIAL -> FontFamily.SansSerif
    AwaazFontPreset.SOFT_FRIENDLY -> JakartaFontFamily
  }

  return Typography(
    displaySmall = TextStyle(
      fontFamily = displayFamily,
      fontWeight = FontWeight.Black,
      fontSynthesis = FontSynthesis.All,
      fontSize = 30.sp,
      lineHeight = 36.sp,
      letterSpacing = (-0.6).sp,
    ),
    headlineMedium = TextStyle(
      fontFamily = displayFamily,
      fontWeight = FontWeight.ExtraBold,
      fontSynthesis = FontSynthesis.All,
      fontSize = 24.sp,
      lineHeight = 30.sp,
      letterSpacing = (-0.4).sp,
    ),
    headlineSmall = TextStyle(
      fontFamily = displayFamily,
      fontWeight = FontWeight.Bold,
      fontSynthesis = FontSynthesis.All,
      fontSize = 20.sp,
      lineHeight = 25.sp,
      letterSpacing = (-0.3).sp,
    ),
    titleLarge = TextStyle(
      fontFamily = displayFamily,
      fontWeight = FontWeight.Bold,
      fontSynthesis = FontSynthesis.All,
      fontSize = 18.sp,
      lineHeight = 23.sp,
      letterSpacing = (-0.2).sp,
    ),
    titleMedium = TextStyle(
      fontFamily = bodyFamily,
      fontWeight = FontWeight.Bold,
      fontSynthesis = FontSynthesis.All,
      fontSize = 16.sp,
      lineHeight = 22.sp,
      letterSpacing = (-0.15).sp,
    ),
    titleSmall = TextStyle(
      fontFamily = bodyFamily,
      fontWeight = FontWeight.Bold,
      fontSynthesis = FontSynthesis.All,
      fontSize = 14.sp,
      lineHeight = 19.sp,
      letterSpacing = (-0.1).sp,
    ),
    bodyLarge = TextStyle(
      fontFamily = bodyFamily,
      fontWeight = FontWeight.Normal,
      fontSynthesis = FontSynthesis.All,
      fontSize = 15.sp,
      lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
      fontFamily = bodyFamily,
      fontWeight = FontWeight.Normal,
      fontSynthesis = FontSynthesis.All,
      fontSize = 13.5.sp,
      lineHeight = 19.5.sp,
    ),
    bodySmall = TextStyle(
      fontFamily = bodyFamily,
      fontWeight = FontWeight.Normal,
      fontSynthesis = FontSynthesis.All,
      fontSize = 12.sp,
      lineHeight = 16.5.sp,
    ),
    labelLarge = TextStyle(
      fontFamily = bodyFamily,
      fontWeight = FontWeight.Bold,
      fontSynthesis = FontSynthesis.All,
      fontSize = 13.5.sp,
      lineHeight = 18.sp,
    ),
    labelMedium = TextStyle(
      fontFamily = bodyFamily,
      fontWeight = FontWeight.SemiBold,
      fontSynthesis = FontSynthesis.All,
      fontSize = 12.sp,
      lineHeight = 16.sp,
    ),
    labelSmall = TextStyle(
      fontFamily = bodyFamily,
      fontWeight = FontWeight.Medium,
      fontSynthesis = FontSynthesis.All,
      fontSize = 11.sp,
      lineHeight = 14.sp,
    ),
  )
}

val Typography = typographyFor(AwaazFontPreset.MODERN_BOLD)
