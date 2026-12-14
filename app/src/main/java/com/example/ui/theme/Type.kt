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

val MontserratFontFamily = FontFamily(
  Font(R.font.montserrat, FontWeight.Normal),
)

val SpaceGroteskFontFamily = FontFamily(
  Font(R.font.space_grotesk, FontWeight.Normal),
)

fun typographyFor(preset: AwaazFontPreset): Typography {
  val displayFamily = when (preset) {
    AwaazFontPreset.MODERN_BOLD -> MontserratFontFamily
    AwaazFontPreset.POPPINS_PRO -> PoppinsFontFamily
    AwaazFontPreset.EDITORIAL -> OutfitFontFamily
    AwaazFontPreset.SOFT_FRIENDLY -> SpaceGroteskFontFamily
  }
  val bodyFamily = when (preset) {
    AwaazFontPreset.MODERN_BOLD -> JakartaFontFamily
    AwaazFontPreset.POPPINS_PRO -> PoppinsFontFamily
    AwaazFontPreset.EDITORIAL -> JakartaFontFamily
    AwaazFontPreset.SOFT_FRIENDLY -> JakartaFontFamily
  }

  return Typography(
    displaySmall = TextStyle(
      fontFamily = displayFamily,
      fontWeight = FontWeight.Black,
      fontSynthesis = FontSynthesis.All,
      fontSize = 29.sp,
      lineHeight = 35.sp,
      letterSpacing = (-0.5).sp,
    ),
    headlineMedium = TextStyle(
      fontFamily = displayFamily,
      fontWeight = FontWeight.ExtraBold,
      fontSynthesis = FontSynthesis.All,
      fontSize = 24.sp,
      lineHeight = 30.sp,
      letterSpacing = (-0.35).sp,
    ),
    headlineSmall = TextStyle(
      fontFamily = displayFamily,
      fontWeight = FontWeight.ExtraBold,
      fontSynthesis = FontSynthesis.All,
      fontSize = 20.sp,
      lineHeight = 25.sp,
      letterSpacing = (-0.25).sp,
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
      fontSize = 14.5.sp,
      lineHeight = 19.5.sp,
      letterSpacing = (-0.1).sp,
    ),
    bodyLarge = TextStyle(
      fontFamily = bodyFamily,
      fontWeight = FontWeight.Medium,
      fontSynthesis = FontSynthesis.All,
      fontSize = 15.sp,
      lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
      fontFamily = bodyFamily,
      fontWeight = FontWeight.Normal,
      fontSynthesis = FontSynthesis.All,
      fontSize = 14.sp,
      lineHeight = 20.sp,
    ),
    bodySmall = TextStyle(
      fontFamily = bodyFamily,
      fontWeight = FontWeight.Normal,
      fontSynthesis = FontSynthesis.All,
      fontSize = 12.5.sp,
      lineHeight = 17.5.sp,
    ),
    labelLarge = TextStyle(
      fontFamily = bodyFamily,
      fontWeight = FontWeight.Bold,
      fontSynthesis = FontSynthesis.All,
      fontSize = 14.sp,
      lineHeight = 18.sp,
    ),
    labelMedium = TextStyle(
      fontFamily = bodyFamily,
      fontWeight = FontWeight.Bold,
      fontSynthesis = FontSynthesis.All,
      fontSize = 12.5.sp,
      lineHeight = 16.sp,
    ),
    labelSmall = TextStyle(
      fontFamily = bodyFamily,
      fontWeight = FontWeight.SemiBold,
      fontSynthesis = FontSynthesis.All,
      fontSize = 11.5.sp,
      lineHeight = 15.sp,
    ),
  )
}

val Typography = typographyFor(AwaazFontPreset.MODERN_BOLD)
