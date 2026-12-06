package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Default Warm Espresso & Cream tokens (cleaner, brighter, zero muddy glow)
val AwaazCreamBg = Color(0xFFFAF6F0)
val AwaazCardBg = Color(0xFFFFFFFF)
val AwaazCardElevated = Color(0xFFFFFFFF)
val AwaazEspresso = Color(0xFF3B1A12)
val AwaazEspressoDark = Color(0xFF28100A)
val AwaazEspressoSoft = Color(0xFF5D3327)
val AwaazTextPrimary = Color(0xFF1F110D)
val AwaazTextSecondary = Color(0xFF6B5750)
val AwaazBorderWarm = Color(0xFFEAE1D6)
val AwaazChipOutline = Color(0xFFD2C3B4)
val AwaazPillSurface = Color(0xFFF5EFE7)
val AwaazVerifiedBlue = Color(0xFF2B7CE9)
val AwaazLiveRed = Color(0xFFE02F2F)
val AwaazOnlineGreen = Color(0xFF1D8348)
val AwaazWarmGold = Color(0xFFE09F1F)
val AwaazSoftRose = Color(0xFFF3E4DC)
val AwaazWarmShadow = Color(0xFF4A2E20)

enum class AwaazThemePreset(
  val title: String,
  val subtitle: String,
  val swatchPrimary: Color,
  val swatchAccent: Color,
) {
  ESPRESSO_CREAM("Espresso", "Warm cream & cocoa", Color(0xFF3B1A12), Color(0xFFF3E4DC)),
  ROSEWOOD_BLUSH("Rosewood", "Soft blush & berry", Color(0xFF6B213A), Color(0xFFF6DFE5)),
  SAGE_COCOA("Sage", "Fresh oat & forest", Color(0xFF1E4D3B), Color(0xFFDBEBE2)),
  ROYAL_PLUM("Plum", "Pearl & deep violet", Color(0xFF352259), Color(0xFFE7E0F5)),
}

enum class AwaazFontPreset(
  val title: String,
  val subtitle: String,
) {
  MODERN_BOLD("Modern Bold", "Ultra-crisp & legible"),
  POPPINS_PRO("Poppins Pro", "Clean editorial rounded"),
  EDITORIAL("Outfit Brand", "Geometric display"),
  SOFT_FRIENDLY("Jakarta Soft", "Warm & friendly"),
}

@Immutable
data class AwaazPalette(
  val background: Color,
  val card: Color,
  val pill: Color,
  val primary: Color,
  val primaryDark: Color,
  val primarySoft: Color,
  val softTint: Color,
  val textPrimary: Color,
  val textSecondary: Color,
  val border: Color,
  val chipOutline: Color,
  val verifiedBlue: Color = AwaazVerifiedBlue,
  val liveRed: Color = AwaazLiveRed,
  val onlineGreen: Color = AwaazOnlineGreen,
  val gold: Color = AwaazWarmGold,
)

fun paletteFor(preset: AwaazThemePreset): AwaazPalette = when (preset) {
  AwaazThemePreset.ESPRESSO_CREAM -> AwaazPalette(
    background = Color(0xFFFAF6F0),
    card = Color(0xFFFFFFFF),
    pill = Color(0xFFF4EDE4),
    primary = Color(0xFF3B1A12),
    primaryDark = Color(0xFF260F09),
    primarySoft = Color(0xFF5D3428),
    softTint = Color(0xFFF3E4DC),
    textPrimary = Color(0xFF1D100C),
    textSecondary = Color(0xFF6C574F),
    border = Color(0xFFEAE0D4),
    chipOutline = Color(0xFFCDBDAE),
  )
  AwaazThemePreset.ROSEWOOD_BLUSH -> AwaazPalette(
    background = Color(0xFFFDF7F6),
    card = Color(0xFFFFFFFF),
    pill = Color(0xFFF8ECEE),
    primary = Color(0xFF6B213A),
    primaryDark = Color(0xFF4B1427),
    primarySoft = Color(0xFF8C3653),
    softTint = Color(0xFFF6DFE5),
    textPrimary = Color(0xFF231017),
    textSecondary = Color(0xFF70565E),
    border = Color(0xFFEFDFE2),
    chipOutline = Color(0xFFD9BCC3),
  )
  AwaazThemePreset.SAGE_COCOA -> AwaazPalette(
    background = Color(0xFFF6F8F5),
    card = Color(0xFFFFFFFF),
    pill = Color(0xFFECF2EC),
    primary = Color(0xFF1E4D3B),
    primaryDark = Color(0xFF123427),
    primarySoft = Color(0xFF2F6A53),
    softTint = Color(0xFFDBEBE2),
    textPrimary = Color(0xFF10201A),
    textSecondary = Color(0xFF546860),
    border = Color(0xFFDDE6DF),
    chipOutline = Color(0xFFBACCC0),
  )
  AwaazThemePreset.ROYAL_PLUM -> AwaazPalette(
    background = Color(0xFFF8F6FB),
    card = Color(0xFFFFFFFF),
    pill = Color(0xFFEFEBF6),
    primary = Color(0xFF352259),
    primaryDark = Color(0xFF22143D),
    primarySoft = Color(0xFF513880),
    softTint = Color(0xFFE7E0F5),
    textPrimary = Color(0xFF171026),
    textSecondary = Color(0xFF5F5670),
    border = Color(0xFFE3DCF0),
    chipOutline = Color(0xFFC5B9DB),
  )
}

val LocalAwaazPalette = staticCompositionLocalOf { paletteFor(AwaazThemePreset.ESPRESSO_CREAM) }
