/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 * Contact / WhatsApp: +20 101 958 4594 | Email: yousefzaky25@outlook.com
 * Unauthorized copying, modification, or redistribution is strictly prohibited.
 */

package com.youssefreda.mihwar.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarViewWeek
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Today
import androidx.compose.ui.graphics.vector.ImageVector

enum class MihwarDestination(
    val route: String,
    val labelAr: String,
    val labelEn: String,
    val icon: ImageVector
) {
    TODAY("today", "اليوم", "Today", Icons.Rounded.Today),
    WEEK("week", "الأسبوع", "Week", Icons.Rounded.CalendarViewWeek),
    INSIGHTS("insights", "الشهر", "Insights", Icons.Rounded.Insights),
    GOALS("goals", "الأهداف", "Goals", Icons.Rounded.Flag),
    SETTINGS("settings", "الإعدادات", "Settings", Icons.Rounded.Settings)
}
