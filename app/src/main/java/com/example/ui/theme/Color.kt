package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val ArxtonWhite = Color(0xFFFFFFFF)
val ArxtonInk = Color(0xFF0A0A0A)
val ArxtonStone = Color(0xFFF6F1EA)
val ArxtonMid = Color(0xFF6A6A68)
val ArxtonLine = Color(0xFFE2DCD2)
val ArxtonGold = Color(0xFFB59A5B)
val ArxtonBurgundy = Color(0xFF8B1E2D)
val ArxtonWine = Color(0xFF4A101A)
val ArxtonLtdBg = Color(0xFF5A1320)
val ArxtonFooterBg = Color(0xFF1B0A0E)
val ArxtonFooterInk = Color(0xFFB9A9AC)

val ArxtonDarkBg = Color(0xFF0A0A0A)
val ArxtonDarkInk = Color(0xFFF2F2F0)
val ArxtonDarkStone = Color(0xFF181818)
val ArxtonDarkMid = Color(0xFF9A9A97)
val ArxtonDarkLine = Color(0xFF2A2A2A)

@Immutable
data class ArxtonExtendedColors(
    val stone: Color,
    val mid: Color,
    val line: Color,
    val gold: Color,
    val burgundy: Color,
    val wine: Color,
    val ltdBg: Color,
    val ltdInk: Color,
    val footerBg: Color,
    val footerInk: Color,
    val heroBg: Color,
    val heroInk: Color,
    val isDark: Boolean,
)

val LightArxtonColors = ArxtonExtendedColors(
    stone = ArxtonStone,
    mid = ArxtonMid,
    line = ArxtonLine,
    gold = ArxtonGold,
    burgundy = ArxtonBurgundy,
    wine = ArxtonWine,
    ltdBg = ArxtonLtdBg,
    ltdInk = ArxtonDarkInk,
    footerBg = ArxtonFooterBg,
    footerInk = ArxtonFooterInk,
    heroBg = ArxtonWhite,
    heroInk = ArxtonInk,
    isDark = false,
)

val DarkArxtonColors = ArxtonExtendedColors(
    stone = ArxtonDarkStone,
    mid = ArxtonDarkMid,
    line = ArxtonDarkLine,
    gold = ArxtonGold,
    burgundy = ArxtonBurgundy,
    wine = ArxtonWine,
    ltdBg = ArxtonLtdBg,
    ltdInk = ArxtonDarkInk,
    footerBg = ArxtonFooterBg,
    footerInk = ArxtonFooterInk,
    heroBg = ArxtonWhite,
    heroInk = ArxtonInk,
    isDark = true,
)

val LocalArxtonColors = staticCompositionLocalOf { LightArxtonColors }
