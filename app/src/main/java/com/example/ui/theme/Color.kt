package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Core Brand Palette - Sawan Music Distribution 2026
val NavyAbyss = Color(0xFF050816)
val NavyMidnight = Color(0xFF090D1F)
val NavySurface = Color(0xFF101630)
val NavyElevated = Color(0xFF172044)
val NavyBorder = Color(0xFF253263)

// AMOLED Pure Black
val AmoledBlack = Color(0xFF000000)
val AmoledSurface = Color(0xFF090C14)
val AmoledElevated = Color(0xFF121826)

// Light Studio Mode
val LightCanvas = Color(0xFFF3F6FC)
val LightSurface = Color(0xFFFFFFFF)
val LightElevated = Color(0xFFE7EEF9)
val LightBorder = Color(0xFFD0DCF0)
val LightTextPrimary = Color(0xFF0B122A)
val LightTextSecondary = Color(0xFF4B587C)

// Accent Presets (Theme Studio)
val ElectricBlue = Color(0xFF3B82F6)
val NeonCyan = Color(0xFF06B6D4)
val NeonViolet = Color(0xFF8B5CF6)
val MagentaPulse = Color(0xFFEC4899)
val EmeraldNeon = Color(0xFF10B981)
val AmberGold = Color(0xFFF59E0B)
val CrimsonAlert = Color(0xFFEF4444)

// Text Colors (Dark)
val TextPrimaryDark = Color(0xFFF8FAFC)
val TextSecondaryDark = Color(0xFF94A3B8)
val TextMutedDark = Color(0xFF64748B)

enum class ThemeMode(val label: String) {
    DARK("Dark Navy"),
    AMOLED("AMOLED Black"),
    LIGHT("Light Studio")
}

enum class AccentPreset(
    val label: String,
    val primary: Color,
    val secondary: Color,
    val tertiary: Color
) {
    ELECTRIC_SAPPHIRE("Electric Sapphire", ElectricBlue, NeonViolet, NeonCyan),
    CYBER_VIOLET("Cyber Violet", NeonViolet, MagentaPulse, ElectricBlue),
    EMERALD_PULSE("Emerald Pulse", EmeraldNeon, NeonCyan, ElectricBlue),
    SUNSET_GOLD("Sunset Gold", AmberGold, MagentaPulse, NeonViolet),
    CRIMSON_NEON("Crimson Neon", CrimsonAlert, NeonViolet, AmberGold)
}
