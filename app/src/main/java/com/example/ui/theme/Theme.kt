package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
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

data class IslamicAccentColors(
    val gold: Color,
    val goldBright: Color,
    val goldContainer: Color,
    val onGoldContainer: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val ornamentTint: Color,
)

val LocalIslamicAccents = staticCompositionLocalOf {
    IslamicAccentColors(
        gold = GoldPrimary,
        goldBright = GoldBright,
        goldContainer = GoldWash,
        onGoldContainer = EmeraldDeep,
        heroStart = EmeraldDeep,
        heroEnd = EmeraldMid,
        ornamentTint = GoldPrimary.copy(alpha = 0.14f),
    )
}

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldMist,
    onPrimaryContainer = EmeraldDeep,
    secondary = GoldPrimary,
    onSecondary = Color.White,
    secondaryContainer = GoldWash,
    onSecondaryContainer = EmeraldDeep,
    tertiary = EmeraldSoft,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldWash,
    onTertiaryContainer = EmeraldDeep,
    background = IvoryCanvas,
    onBackground = InkDark,
    surface = IvorySurface,
    onSurface = InkDark,
    surfaceVariant = IvorySurfaceAlt,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8F6F0),
    surfaceContainer = IvorySurfaceAlt,
    surfaceContainerHigh = Color(0xFFEEEBE2),
    surfaceContainerHighest = Color(0xFFE6E2D6),
    outline = IvoryOutline,
    outlineVariant = Color(0xFFE8E4D9),
    error = ErrorLight,
    onError = Color.White,
)

private val DarkColorScheme = darkColorScheme(
    primary = GoldBright,
    onPrimary = EmeraldDeep,
    primaryContainer = EmeraldMid,
    onPrimaryContainer = TextLight,
    secondary = GoldPrimary,
    onSecondary = EmeraldDeep,
    secondaryContainer = GoldDarkContainer,
    onSecondaryContainer = GoldBright,
    tertiary = EmeraldSoft,
    onTertiary = Color.White,
    tertiaryContainer = ObsidianSurfaceHigh,
    onTertiaryContainer = TextLight,
    background = ObsidianCanvas,
    onBackground = TextLight,
    surface = ObsidianSurface,
    onSurface = TextLight,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = TextLightMuted,
    surfaceContainerLowest = Color(0xFF04100D),
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceHigh,
    surfaceContainerHigh = ObsidianSurfaceHighest,
    surfaceContainerHighest = Color(0xFF204D40),
    outline = ObsidianOutline,
    outlineVariant = Color(0xFF1A382F),
    error = ErrorDark,
    onError = Color(0xFF690005),
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun AlQuranMajeedTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val accents = if (darkTheme) {
        IslamicAccentColors(
            gold = GoldBright,
            goldBright = GoldBright,
            goldContainer = GoldDarkContainer,
            onGoldContainer = GoldBright,
            heroStart = ObsidianCanvas,
            heroEnd = EmeraldPrimary,
            ornamentTint = GoldBright.copy(alpha = 0.12f),
        )
    } else {
        IslamicAccentColors(
            gold = GoldPrimary,
            goldBright = GoldBright,
            goldContainer = GoldWash,
            onGoldContainer = EmeraldDeep,
            heroStart = EmeraldDeep,
            heroEnd = EmeraldMid,
            ornamentTint = GoldPrimary.copy(alpha = 0.14f),
        )
    }

    CompositionLocalProvider(LocalIslamicAccents provides accents) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
