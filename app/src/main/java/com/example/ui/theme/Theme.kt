package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

data class SawanExtendedColors(
    val isDark: Boolean,
    val cardGlass: Color,
    val cardBorder: Color,
    val gradientStart: Color,
    val gradientEnd: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val textMuted: Color
)

val LocalSawanColors = staticCompositionLocalOf {
    SawanExtendedColors(
        isDark = true,
        cardGlass = NavySurface.copy(alpha = 0.85f),
        cardBorder = NavyBorder,
        gradientStart = ElectricBlue,
        gradientEnd = NeonViolet,
        success = EmeraldNeon,
        warning = AmberGold,
        danger = CrimsonAlert,
        textMuted = TextMutedDark
    )
}

val SawanShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SawanMusicTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    accentPreset: AccentPreset = AccentPreset.ELECTRIC_SAPPHIRE,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeMode) {
        ThemeMode.DARK -> darkColorScheme(
            primary = accentPreset.primary,
            onPrimary = Color.White,
            primaryContainer = accentPreset.primary.copy(alpha = 0.18f),
            onPrimaryContainer = Color.White,
            secondary = accentPreset.secondary,
            onSecondary = Color.White,
            secondaryContainer = accentPreset.secondary.copy(alpha = 0.18f),
            onSecondaryContainer = Color.White,
            tertiary = accentPreset.tertiary,
            onTertiary = Color.White,
            background = NavyAbyss,
            onBackground = TextPrimaryDark,
            surface = NavyMidnight,
            onSurface = TextPrimaryDark,
            surfaceVariant = NavySurface,
            onSurfaceVariant = TextSecondaryDark,
            surfaceContainerHigh = NavyElevated,
            outline = NavyBorder,
            outlineVariant = NavyBorder.copy(alpha = 0.5f),
            error = CrimsonAlert,
            onError = Color.White
        )
        ThemeMode.AMOLED -> darkColorScheme(
            primary = accentPreset.primary,
            onPrimary = Color.White,
            primaryContainer = accentPreset.primary.copy(alpha = 0.2f),
            onPrimaryContainer = Color.White,
            secondary = accentPreset.secondary,
            onSecondary = Color.White,
            secondaryContainer = accentPreset.secondary.copy(alpha = 0.2f),
            onSecondaryContainer = Color.White,
            tertiary = accentPreset.tertiary,
            onTertiary = Color.White,
            background = AmoledBlack,
            onBackground = TextPrimaryDark,
            surface = AmoledSurface,
            onSurface = TextPrimaryDark,
            surfaceVariant = AmoledElevated,
            onSurfaceVariant = TextSecondaryDark,
            surfaceContainerHigh = AmoledElevated,
            outline = Color(0xFF1E293B),
            outlineVariant = Color(0xFF141B2D),
            error = CrimsonAlert,
            onError = Color.White
        )
        ThemeMode.LIGHT -> lightColorScheme(
            primary = accentPreset.primary,
            onPrimary = Color.White,
            primaryContainer = accentPreset.primary.copy(alpha = 0.12f),
            onPrimaryContainer = LightTextPrimary,
            secondary = accentPreset.secondary,
            onSecondary = Color.White,
            secondaryContainer = accentPreset.secondary.copy(alpha = 0.12f),
            onSecondaryContainer = LightTextPrimary,
            tertiary = accentPreset.tertiary,
            onTertiary = Color.White,
            background = LightCanvas,
            onBackground = LightTextPrimary,
            surface = LightSurface,
            onSurface = LightTextPrimary,
            surfaceVariant = LightElevated,
            onSurfaceVariant = LightTextSecondary,
            surfaceContainerHigh = LightElevated,
            outline = LightBorder,
            outlineVariant = LightBorder.copy(alpha = 0.6f),
            error = CrimsonAlert,
            onError = Color.White
        )
    }

    val extended = when (themeMode) {
        ThemeMode.DARK -> SawanExtendedColors(
            isDark = true,
            cardGlass = NavySurface.copy(alpha = 0.88f),
            cardBorder = NavyBorder,
            gradientStart = accentPreset.primary,
            gradientEnd = accentPreset.secondary,
            success = EmeraldNeon,
            warning = AmberGold,
            danger = CrimsonAlert,
            textMuted = TextMutedDark
        )
        ThemeMode.AMOLED -> SawanExtendedColors(
            isDark = true,
            cardGlass = AmoledSurface.copy(alpha = 0.94f),
            cardBorder = Color(0xFF1E293B),
            gradientStart = accentPreset.primary,
            gradientEnd = accentPreset.secondary,
            success = EmeraldNeon,
            warning = AmberGold,
            danger = CrimsonAlert,
            textMuted = TextMutedDark
        )
        ThemeMode.LIGHT -> SawanExtendedColors(
            isDark = false,
            cardGlass = LightSurface.copy(alpha = 0.96f),
            cardBorder = LightBorder,
            gradientStart = accentPreset.primary,
            gradientEnd = accentPreset.secondary,
            success = Color(0xFF059669),
            warning = Color(0xFFD97706),
            danger = Color(0xFFDC2626),
            textMuted = LightTextSecondary
        )
    }

    CompositionLocalProvider(LocalSawanColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SawanTypography,
            shapes = SawanShapes,
            content = content
        )
    }
}
