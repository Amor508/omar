package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.model.AppThemeColor

@Immutable
data class AppBrandPalette(
    val headerTop: Color,
    val headerBottom: Color,
    val navEdge: Color,
    val navCenter: Color,
    val navSelectedContent: Color,
    val primaryGlow: Color,
    val secondaryGlow: Color,
    val cardElevatedDark: Color,
    val cardBorder: Color,
    val accentGold: Color,
    val accentGoldBright: Color
)

val DefaultBrandPalette = AppBrandPalette(
    headerTop = MidnightSapphireDeep,
    headerBottom = Color(0xFF133A56),
    navEdge = Color(0xFF081729),
    navCenter = Color(0xFF123654),
    navSelectedContent = Color(0xFF08182B),
    primaryGlow = TealLuminousBright,
    secondaryGlow = TealLuminous,
    cardElevatedDark = DarkSurfaceCard,
    cardBorder = GoldAccent.copy(alpha = 0.55f),
    accentGold = GoldAccent,
    accentGoldBright = GoldAccentLight
)

val LocalAppBrandPalette = staticCompositionLocalOf { DefaultBrandPalette }

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themeColor: AppThemeColor = AppThemeColor.CELESTIAL_TEAL,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val brandPalette = when (themeColor) {
        AppThemeColor.CELESTIAL_TEAL -> AppBrandPalette(
            headerTop = Color(0xFF071426),
            headerBottom = Color(0xFF15455C),
            navEdge = Color(0xFF08172B),
            navCenter = Color(0xFF123A52),
            navSelectedContent = Color(0xFF07182B),
            primaryGlow = TealLuminousBright,
            secondaryGlow = TealLuminous,
            cardElevatedDark = Color(0xFF132944),
            cardBorder = GoldAccent.copy(alpha = 0.58f),
            accentGold = GoldAccent,
            accentGoldBright = GoldAccentLight
        )
        AppThemeColor.EMERALD -> AppBrandPalette(
            headerTop = Color(0xFF07241B),
            headerBottom = Color(0xFF12523E),
            navEdge = Color(0xFF061E16),
            navCenter = Color(0xFF0F4030),
            navSelectedContent = Color(0xFF07231A),
            primaryGlow = Color(0xFF2DD4BF),
            secondaryGlow = Color(0xFF0F766E),
            cardElevatedDark = Color(0xFF132D24),
            cardBorder = GoldAccent.copy(alpha = 0.52f),
            accentGold = GoldAccent,
            accentGoldBright = GoldAccentLight
        )
        AppThemeColor.ROYAL_GOLD -> AppBrandPalette(
            headerTop = Color(0xFF181207),
            headerBottom = Color(0xFF3E2D11),
            navEdge = Color(0xFF151006),
            navCenter = Color(0xFF2D210C),
            navSelectedContent = Color(0xFF1B1406),
            primaryGlow = Color(0xFFF6D365),
            secondaryGlow = Color(0xFFD4A238),
            cardElevatedDark = Color(0xFF251D0F),
            cardBorder = GoldAccent.copy(alpha = 0.65f),
            accentGold = GoldAccent,
            accentGoldBright = GoldAccentLight
        )
        AppThemeColor.DEEP_BLUE -> AppBrandPalette(
            headerTop = Color(0xFF090B24),
            headerBottom = Color(0xFF2A265E),
            navEdge = Color(0xFF0A0D27),
            navCenter = Color(0xFF1E2252),
            navSelectedContent = Color(0xFF0A0D26),
            primaryGlow = Color(0xFF7DD3FC),
            secondaryGlow = Color(0xFF6366F1),
            cardElevatedDark = Color(0xFF171C42),
            cardBorder = Color(0xFFA5B4FC).copy(alpha = 0.55f),
            accentGold = GoldAccent,
            accentGoldBright = GoldAccentLight
        )
    }

    val primaryColor = when (themeColor) {
        AppThemeColor.CELESTIAL_TEAL -> if (darkTheme) TealLuminousBright else TealLuminous
        AppThemeColor.EMERALD -> if (darkTheme) Color(0xFF26A69A) else Color(0xFF0F5C46)
        AppThemeColor.ROYAL_GOLD -> if (darkTheme) GoldAccent else Color(0xFFB38420)
        AppThemeColor.DEEP_BLUE -> if (darkTheme) Color(0xFF60A5FA) else Color(0xFF1E3A8A)
    }

    val primaryContainerColor = when (themeColor) {
        AppThemeColor.CELESTIAL_TEAL -> if (darkTheme) Color(0xFF10324A) else Color(0xFFDDF0F5)
        AppThemeColor.EMERALD -> if (darkTheme) Color(0xFF0F3B2C) else Color(0xFFE3F5EE)
        AppThemeColor.ROYAL_GOLD -> if (darkTheme) Color(0xFF3A2E12) else Color(0xFFFEF3C7)
        AppThemeColor.DEEP_BLUE -> if (darkTheme) Color(0xFF191F4A) else Color(0xFFE0E7FF)
    }

    val backgroundCol = when (themeColor) {
        AppThemeColor.CELESTIAL_TEAL -> if (darkTheme) DarkBackground else LightBackground
        AppThemeColor.EMERALD -> if (darkTheme) Color(0xFF071310) else Color(0xFFF3F9F6)
        AppThemeColor.ROYAL_GOLD -> if (darkTheme) Color(0xFF110D06) else Color(0xFFFAF7F0)
        AppThemeColor.DEEP_BLUE -> if (darkTheme) Color(0xFF07091A) else Color(0xFFF2F4FB)
    }

    val surfaceCol = when (themeColor) {
        AppThemeColor.CELESTIAL_TEAL -> if (darkTheme) DarkSurface else LightSurface
        AppThemeColor.EMERALD -> if (darkTheme) Color(0xFF0F201A) else LightSurface
        AppThemeColor.ROYAL_GOLD -> if (darkTheme) Color(0xFF1C160C) else LightSurface
        AppThemeColor.DEEP_BLUE -> if (darkTheme) Color(0xFF101430) else LightSurface
    }

    val surfaceVariantCol = when (themeColor) {
        AppThemeColor.CELESTIAL_TEAL -> if (darkTheme) DarkSurfaceCard else LightSurfaceCard
        AppThemeColor.EMERALD -> if (darkTheme) Color(0xFF162C24) else Color(0xFFE6F2EC)
        AppThemeColor.ROYAL_GOLD -> if (darkTheme) Color(0xFF282012) else Color(0xFFF5EFE0)
        AppThemeColor.DEEP_BLUE -> if (darkTheme) Color(0xFF192046) else Color(0xFFE6EBF8)
    }

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = primaryColor,
            onPrimary = Color(0xFF051322),
            primaryContainer = primaryContainerColor,
            onPrimaryContainer = GoldAccentLight,
            secondary = GoldAccent,
            onSecondary = Color(0xFF071324),
            secondaryContainer = surfaceVariantCol,
            onSecondaryContainer = DarkTextPrimary,
            tertiary = TealLuminousBright,
            background = backgroundCol,
            onBackground = DarkTextPrimary,
            surface = surfaceCol,
            onSurface = DarkTextPrimary,
            surfaceVariant = surfaceVariantCol,
            onSurfaceVariant = DarkTextSecondary
        )
    } else {
        lightColorScheme(
            primary = primaryColor,
            onPrimary = Color.White,
            primaryContainer = primaryContainerColor,
            onPrimaryContainer = primaryColor,
            secondary = GoldAccentDark,
            onSecondary = Color.White,
            secondaryContainer = surfaceVariantCol,
            onSecondaryContainer = LightTextPrimary,
            tertiary = TealLuminous,
            background = backgroundCol,
            onBackground = LightTextPrimary,
            surface = surfaceCol,
            onSurface = LightTextPrimary,
            surfaceVariant = surfaceVariantCol,
            onSurfaceVariant = LightTextSecondary
        )
    }

    CompositionLocalProvider(LocalAppBrandPalette provides brandPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
