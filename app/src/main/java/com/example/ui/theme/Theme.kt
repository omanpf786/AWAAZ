package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val LocalIsUrdu = staticCompositionLocalOf { false }

val AwaazShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun AwaazTheme(
  themeMode: AwaazThemeMode = AwaazThemeMode.LIGHT,
  fontPreset: AwaazFontPreset = AwaazFontPreset.MODERN_BOLD,
  isUrdu: Boolean = false,
  content: @Composable () -> Unit,
) {
  val palette = paletteFor(themeMode)
  val colorScheme = if (palette.isDark) {
    darkColorScheme(
      primary = palette.primary,
      onPrimary = palette.onPrimary,
      primaryContainer = palette.softTint,
      onPrimaryContainer = palette.textPrimary,
      secondary = palette.primarySoft,
      onSecondary = palette.onPrimary,
      secondaryContainer = palette.pill,
      onSecondaryContainer = palette.textPrimary,
      tertiary = palette.onlineGreen,
      onTertiary = Color.Black,
      background = palette.background,
      onBackground = palette.textPrimary,
      surface = palette.card,
      onSurface = palette.textPrimary,
      surfaceVariant = palette.pill,
      onSurfaceVariant = palette.textSecondary,
      outline = palette.border,
      error = palette.liveRed,
      onError = Color.White,
    )
  } else {
    lightColorScheme(
      primary = palette.primary,
      onPrimary = palette.onPrimary,
      primaryContainer = palette.softTint,
      onPrimaryContainer = palette.primaryDark,
      secondary = palette.primarySoft,
      onSecondary = Color.White,
      secondaryContainer = palette.pill,
      onSecondaryContainer = palette.textPrimary,
      tertiary = palette.onlineGreen,
      onTertiary = Color.White,
      background = palette.background,
      onBackground = palette.textPrimary,
      surface = palette.card,
      onSurface = palette.textPrimary,
      surfaceVariant = palette.pill,
      onSurfaceVariant = palette.textSecondary,
      outline = palette.border,
      error = palette.liveRed,
      onError = Color.White,
    )
  }

  CompositionLocalProvider(
    LocalAwaazPalette provides palette,
    LocalIsUrdu provides isUrdu,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = typographyFor(fontPreset),
      shapes = AwaazShapes,
      content = content,
    )
  }
}
