/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 * Contact / WhatsApp: +20 101 958 4594 | Email: yousefzaky25@outlook.com
 * Unauthorized copying, modification, or redistribution is strictly prohibited.
 */

package com.youssefreda.mihwar.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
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
import com.youssefreda.mihwar.domain.AppTheme
import com.youssefreda.mihwar.domain.ThemeMode

// Classic Light — Warm Ivory & Deep Teal
private val ClassicLight = lightColorScheme(
    primary = Color(0xFF0F766E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD9F2EE),
    onPrimaryContainer = Color(0xFF0B4F4A),
    secondary = Color(0xFFD97706),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD9F2EE),
    onSecondaryContainer = Color(0xFF0F766E),
    background = Color(0xFFF6F7F5),
    onBackground = Color(0xFF111827),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF111827),
    surfaceVariant = Color(0xFFECEFE9),
    onSurfaceVariant = Color(0xFF52606D),
    outlineVariant = Color(0xFFE2E8E4),
    error = Color(0xFFDC2626),
    onError = Color.White
)

// Classic Dark — Obsidian & Mint
private val ClassicDark = darkColorScheme(
    primary = Color(0xFF14B8A6),
    onPrimary = Color(0xFF042F2E),
    primaryContainer = Color(0xFF143532),
    onPrimaryContainer = Color(0xFF99F6E4),
    secondary = Color(0xFFF59E0B),
    onSecondary = Color(0xFF291800),
    secondaryContainer = Color(0xFF143532),
    onSecondaryContainer = Color(0xFF14B8A6),
    background = Color(0xFF0E1318),
    onBackground = Color(0xFFF3F4F6),
    surface = Color(0xFF161E26),
    onSurface = Color(0xFFF3F4F6),
    surfaceVariant = Color(0xFF1F2A35),
    onSurfaceVariant = Color(0xFF9CA3AF),
    outlineVariant = Color(0xFF26323E),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A)
)

// Warm Paper — Creamy Parchment & Coffee Ink
private val PaperScheme = lightColorScheme(
    primary = Color(0xFF5D4037),
    onPrimary = Color(0xFFFFFDF7),
    primaryContainer = Color(0xFFEBE1D1),
    onPrimaryContainer = Color(0xFF3E2723),
    secondary = Color(0xFFB45309),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEBE1D1),
    onSecondaryContainer = Color(0xFF5D4037),
    background = Color(0xFFF7F3E9),
    onBackground = Color(0xFF2E221A),
    surface = Color(0xFFFFFDF7),
    onSurface = Color(0xFF2E221A),
    surfaceVariant = Color(0xFFEDE5D5),
    onSurfaceVariant = Color(0xFF6B5B4E),
    outlineVariant = Color(0xFFE0D5C1),
    error = Color(0xFFB91C1C),
    onError = Color.White
)

// Vintage Sepia — Antique Linen & Bronze Ink
private val SepiaScheme = lightColorScheme(
    primary = Color(0xFF8C4A27),
    onPrimary = Color(0xFFFBF7F0),
    primaryContainer = Color(0xFFE5D4BE),
    onPrimaryContainer = Color(0xFF4E2612),
    secondary = Color(0xFFC2703A),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE5D4BE),
    onSecondaryContainer = Color(0xFF7A3E1F),
    background = Color(0xFFEFE6D5),
    onBackground = Color(0xFF3A2A1D),
    surface = Color(0xFFF8F2E6),
    onSurface = Color(0xFF3A2A1D),
    surfaceVariant = Color(0xFFE4D8C3),
    onSurfaceVariant = Color(0xFF6C5744),
    outlineVariant = Color(0xFFD5C5AA),
    error = Color(0xFFA32626),
    onError = Color.White
)

// Botanical Sage — Soft Mist & Deep Forest
private val SageScheme = lightColorScheme(
    primary = Color(0xFF2F6F4E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD7EAE0),
    onPrimaryContainer = Color(0xFF1B4332),
    secondary = Color(0xFFD97706),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD7EAE0),
    onSecondaryContainer = Color(0xFF2F6F4E),
    background = Color(0xFFF1F5F0),
    onBackground = Color(0xFF1C2B22),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1C2B22),
    surfaceVariant = Color(0xFFE3ECE2),
    onSurfaceVariant = Color(0xFF526658),
    outlineVariant = Color(0xFFD6E2D5),
    error = Color(0xFFDC2626),
    onError = Color.White
)

// Rosé Pine Dawn — Editorial Warm Rose & Pine
private val RoseDawnScheme = lightColorScheme(
    primary = Color(0xFF286983),
    onPrimary = Color(0xFFFAF4ED),
    primaryContainer = Color(0xFFDFEBEE),
    onPrimaryContainer = Color(0xFF1C4C5F),
    secondary = Color(0xFFB4637A),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDFEBEE),
    onSecondaryContainer = Color(0xFF286983),
    background = Color(0xFFFAF4ED),
    onBackground = Color(0xFF575279),
    surface = Color(0xFFFFFBF6),
    onSurface = Color(0xFF575279),
    surfaceVariant = Color(0xFFF2E9E1),
    onSurfaceVariant = Color(0xFF797593),
    outlineVariant = Color(0xFFE8DED5),
    error = Color(0xFFB4637A),
    onError = Color.White
)

// Arctic Nord — Polar Night & Frost Cyan
private val NordScheme = darkColorScheme(
    primary = Color(0xFF88C0D0),
    onPrimary = Color(0xFF2E3440),
    primaryContainer = Color(0xFF3E4C5E),
    onPrimaryContainer = Color(0xFFD8ECF2),
    secondary = Color(0xFFEBCB8B),
    onSecondary = Color(0xFF2E3440),
    secondaryContainer = Color(0xFF3E4C5E),
    onSecondaryContainer = Color(0xFF88C0D0),
    background = Color(0xFF2E3440),
    onBackground = Color(0xFFECEFF4),
    surface = Color(0xFF3B4252),
    onSurface = Color(0xFFECEFF4),
    surfaceVariant = Color(0xFF434C5E),
    onSurfaceVariant = Color(0xFFD8DEE9),
    outlineVariant = Color(0xFF4C566A),
    error = Color(0xFFBF616A),
    onError = Color(0xFFECEFF4)
)

// Rosé Pine Moon — Twilight Velvet & Foam
private val RoseMoonScheme = darkColorScheme(
    primary = Color(0xFF9CCFD8),
    onPrimary = Color(0xFF232136),
    primaryContainer = Color(0xFF363854),
    onPrimaryContainer = Color(0xFFE0DEF4),
    secondary = Color(0xFFF6C177),
    onSecondary = Color(0xFF232136),
    secondaryContainer = Color(0xFF363854),
    onSecondaryContainer = Color(0xFF9CCFD8),
    background = Color(0xFF232136),
    onBackground = Color(0xFFE0DEF4),
    surface = Color(0xFF2A273F),
    onSurface = Color(0xFFE0DEF4),
    surfaceVariant = Color(0xFF393552),
    onSurfaceVariant = Color(0xFF908CAA),
    outlineVariant = Color(0xFF44415A),
    error = Color(0xFFEB6F92),
    onError = Color(0xFF232136)
)

// Pure AMOLED — True Black & Crisp Mint
private val AmoledScheme = darkColorScheme(
    primary = Color(0xFF2DD4BF),
    onPrimary = Color(0xFF00201C),
    primaryContainer = Color(0xFF0D2E2A),
    onPrimaryContainer = Color(0xFF99F6E4),
    secondary = Color(0xFFF59E0B),
    onSecondary = Color(0xFF291800),
    secondaryContainer = Color(0xFF0D2E2A),
    onSecondaryContainer = Color(0xFF2DD4BF),
    background = Color(0xFF000000),
    onBackground = Color(0xFFF5F7FA),
    surface = Color(0xFF111518),
    onSurface = Color(0xFFF5F7FA),
    surfaceVariant = Color(0xFF1A2024),
    onSurfaceVariant = Color(0xFF9AA5B1),
    outlineVariant = Color(0xFF232B30),
    error = Color(0xFFF87171),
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

fun resolveColorScheme(appTheme: AppTheme, themeMode: ThemeMode, systemDark: Boolean): ColorScheme {
    val classicDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    return when (appTheme) {
        AppTheme.CLASSIC -> if (classicDark) ClassicDark else ClassicLight
        AppTheme.PAPER -> PaperScheme
        AppTheme.SEPIA -> SepiaScheme
        AppTheme.SAGE -> SageScheme
        AppTheme.ROSE_DAWN -> RoseDawnScheme
        AppTheme.NORD -> NordScheme
        AppTheme.ROSE_MOON -> RoseMoonScheme
        AppTheme.AMOLED -> AmoledScheme
    }
}

@Composable
fun MihwarTheme(
    appTheme: AppTheme = AppTheme.CLASSIC,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val colorScheme = resolveColorScheme(
        appTheme = appTheme,
        themeMode = themeMode,
        systemDark = isSystemInDarkTheme()
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MihwarTypography,
        shapes = MihwarShapes,
        content = content
    )
}
