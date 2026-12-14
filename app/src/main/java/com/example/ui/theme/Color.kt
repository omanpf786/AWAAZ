package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Legacy static fallback tokens (prefer LocalAwaazPalette.current in all UI)
val AwaazCreamBg = Color(0xFFFAF6F4)
val AwaazCardBg = Color(0xFFFFFFFF)
val AwaazCardElevated = Color(0xFFFFFFFF)
val AwaazEspresso = Color(0xFF5A1624)
val AwaazEspressoDark = Color(0xFF360B15)
val AwaazEspressoSoft = Color(0xFF7C2537)
val AwaazTextPrimary = Color(0xFF191113)
val AwaazTextSecondary = Color(0xFF625457)
val AwaazBorderWarm = Color(0xFFEAE0DE)
val AwaazChipOutline = Color(0xFFD8C8C6)
val AwaazPillSurface = Color(0xFFF3ECEA)
val AwaazVerifiedBlue = Color(0xFF2563EB)
val AwaazLiveRed = Color(0xFFDC2626)
val AwaazOnlineGreen = Color(0xFF059669)
val AwaazWarmGold = Color(0xFFD97706)
val AwaazSoftRose = Color(0xFFF6E9EC)
val AwaazWarmShadow = Color(0xFF24090F)

enum class AwaazThemeMode(
  val title: String,
  val subtitle: String,
  val previewBg: Color,
  val previewCard: Color,
  val previewAccent: Color,
) {
  LIGHT(
    title = "Light",
    subtitle = "Warm ivory & dark kaleji",
    previewBg = Color(0xFFFAF6F4),
    previewCard = Color(0xFFFFFFFF),
    previewAccent = Color(0xFF5A1624),
  ),
  DARK(
    title = "Dark",
    subtitle = "Obsidian velvet & kaleji",
    previewBg = Color(0xFF0E090B),
    previewCard = Color(0xFF181114),
    previewAccent = Color(0xFFE57C90),
  ),
}

enum class AwaazFontPreset(
  val title: String,
  val subtitle: String,
) {
  MODERN_BOLD("Modern Bold", "Montserrat & Jakarta bold"),
  POPPINS_PRO("Poppins Pro", "Clean editorial rounded"),
  EDITORIAL("Outfit Brand", "Geometric display"),
  SOFT_FRIENDLY("Space Pro", "Space Grotesk stylish"),
}

@Immutable
data class AwaazPalette(
  val isDark: Boolean,
  val background: Color,
  val card: Color,
  val pill: Color,
  val primary: Color,
  val onPrimary: Color,
  val primaryDark: Color,
  val primarySoft: Color,
  val softTint: Color,
  val textPrimary: Color,
  val textSecondary: Color,
  val border: Color,
  val chipOutline: Color,
  val mapCanvas: Color,
  val mapRoad: Color,
  val verifiedBlue: Color = AwaazVerifiedBlue,
  val liveRed: Color = AwaazLiveRed,
  val onlineGreen: Color = AwaazOnlineGreen,
  val gold: Color = AwaazWarmGold,
  val accentCyan: Color = Color(0xFF0891B2),
  val accentMagenta: Color = Color(0xFF9D174D),
)

fun paletteFor(mode: AwaazThemeMode): AwaazPalette = when (mode) {
  AwaazThemeMode.LIGHT -> AwaazPalette(
    isDark = false,
    background = Color(0xFFFAF6F4),
    card = Color(0xFFFFFFFF),
    pill = Color(0xFFF3ECEA),
    primary = Color(0xFF5A1624),
    onPrimary = Color.White,
    primaryDark = Color(0xFF360B15),
    primarySoft = Color(0xFF7C2537),
    softTint = Color(0xFFF6E9EC),
    textPrimary = Color(0xFF191113),
    textSecondary = Color(0xFF625457),
    border = Color(0xFFEAE0DE),
    chipOutline = Color(0xFFD8C8C6),
    mapCanvas = Color(0xFFF2EAE8),
    mapRoad = Color(0xFFE0D1CE),
    verifiedBlue = Color(0xFF2563EB),
    liveRed = Color(0xFFDC2626),
    onlineGreen = Color(0xFF059669),
    gold = Color(0xFFD97706),
    accentCyan = Color(0xFF0891B2),
    accentMagenta = Color(0xFF9D174D),
  )

  AwaazThemeMode.DARK -> AwaazPalette(
    isDark = true,
    background = Color(0xFF0E090B),
    card = Color(0xFF181114),
    pill = Color(0xFF23191D),
    primary = Color(0xFFE57C90),
    onPrimary = Color(0xFF280710),
    primaryDark = Color(0xFF3E111C),
    primarySoft = Color(0xFFB8475F),
    softTint = Color(0xFF2A141B),
    textPrimary = Color(0xFFFCF7F8),
    textSecondary = Color(0xFFBAA8AE),
    border = Color(0xFF2F2026),
    chipOutline = Color(0xFF473038),
    mapCanvas = Color(0xFF150E11),
    mapRoad = Color(0xFF301E25),
    verifiedBlue = Color(0xFF60A5FA),
    liveRed = Color(0xFFFB7185),
    onlineGreen = Color(0xFF34D399),
    gold = Color(0xFFFBBF24),
    accentCyan = Color(0xFF22D3EE),
    accentMagenta = Color(0xFFF472B6),
  )
}

val LocalAwaazPalette = staticCompositionLocalOf { paletteFor(AwaazThemeMode.LIGHT) }
