/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 * Contact / WhatsApp: +20 101 958 4594 | Email: yousefzaky25@outlook.com
 * Unauthorized copying, modification, or redistribution is strictly prohibited.
 */

package com.youssefreda.mihwar.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.youssefreda.mihwar.domain.ThemeMode

object MihwarColors {
    // Light Mode — Warm Ivory & Slate
    val LightBackground = Color(0xFFF6F7F5)
    val LightSurface = Color(0xFFFFFFFF)
    val LightSurfaceVariant = Color(0xFFECEFE9)
    val LightPrimary = Color(0xFF0F766E)
    val LightAccent = Color(0xFFD97706)
    val LightSuccess = Color(0xFF059669)
    val LightWarning = Color(0xFFDC2626)
    val LightTextPrimary = Color(0xFF111827)
    val LightTextSecondary = Color(0xFF52606D)
    val LightDivider = Color(0xFFE2E8E4)

    // Dark Mode — Obsidian & Mint
    val DarkBackground = Color(0xFF0E1318)
    val DarkSurface = Color(0xFF161E26)
    val DarkSurfaceVariant = Color(0xFF1F2A35)
    val DarkPrimary = Color(0xFF14B8A6)
    val DarkAccent = Color(0xFFF59E0B)
    val DarkSuccess = Color(0xFF10B981)
    val DarkWarning = Color(0xFFF87171)
    val DarkTextPrimary = Color(0xFFF3F4F6)
    val DarkTextSecondary = Color(0xFF9CA3AF)
    val DarkDivider = Color(0xFF26323E)
}

private val LightColorScheme = lightColorScheme(
    primary = MihwarColors.LightPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCCFBF1),
    onPrimaryContainer = Color(0xFF0B4F4A),
    secondary = MihwarColors.LightAccent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF78350F),
    background = MihwarColors.LightBackground,
    onBackground = MihwarColors.LightTextPrimary,
    surface = MihwarColors.LightSurface,
    onSurface = MihwarColors.LightTextPrimary,
    surfaceVariant = MihwarColors.LightSurfaceVariant,
    onSurfaceVariant = MihwarColors.LightTextSecondary,
    outlineVariant = MihwarColors.LightDivider,
    error = MihwarColors.LightWarning,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = MihwarColors.DarkPrimary,
    onPrimary = Color(0xFF042F2E),
    primaryContainer = Color(0xFF134E4A),
    onPrimaryContainer = Color(0xFF99F6E4),
    secondary = MihwarColors.DarkAccent,
    onSecondary = Color(0xFF291800),
    secondaryContainer = Color(0xFF451A03),
    onSecondaryContainer = Color(0xFFFDE68A),
    background = MihwarColors.DarkBackground,
    onBackground = MihwarColors.DarkTextPrimary,
    surface = MihwarColors.DarkSurface,
    onSurface = MihwarColors.DarkTextPrimary,
    surfaceVariant = MihwarColors.DarkSurfaceVariant,
    onSurfaceVariant = MihwarColors.DarkTextSecondary,
    outlineVariant = MihwarColors.DarkDivider,
    error = MihwarColors.DarkWarning,
    onError = Color(0xFF450A0A)
)

private val MihwarShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private val MihwarTypography = Typography(
    headlineSmall = TextStyle(
        fontSize = 22.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.Bold
    ),
    titleLarge = TextStyle(
        fontSize = 19.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.SemiBold
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Normal
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal
    ),
    bodySmall = TextStyle(
        fontSize = 12.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Normal
    ),
    labelLarge = TextStyle(
        fontSize = 14.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.SemiBold
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Medium
    )
)

@Composable
fun MihwarTheme(
    themeMode: ThemeMode,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    MaterialTheme(
        colorScheme = if (isDark) DarkColorScheme else LightColorScheme,
        typography = MihwarTypography,
        shapes = MihwarShapes,
        content = content
    )
}
