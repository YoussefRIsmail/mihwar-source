/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 * Contact / WhatsApp: +20 101 958 4594 | Email: yousefzaky25@outlook.com
 * Unauthorized copying, modification, or redistribution is strictly prohibited.
 */

package com.youssefreda.mihwar.domain

import kotlinx.serialization.Serializable

@Serializable
enum class TaskCategory(val labelAr: String, val labelEn: String, val colorHex: Long) {
    WORSHIP("عبادة", "Worship", 0xFF0F766E),
    WORK("عمل", "Work", 0xFF2563EB),
    HEALTH("صحة", "Health", 0xFF059669),
    LEARNING("تعلم", "Learning", 0xFFD97706),
    PERSONAL("شخصي", "Personal", 0xFF7C3AED)
}

@Serializable
enum class TimeOfDaySlot(val labelAr: String, val labelEn: String) {
    MORNING("الصباح", "Morning"),
    AFTERNOON("الظهيرة", "Afternoon"),
    EVENING("المساء", "Evening"),
    UNTIMED("مرن", "Flexible");

    companion object {
        fun fromStartMinute(minute: Int?): TimeOfDaySlot {
            if (minute == null) return UNTIMED
            return when {
                minute < 12 * 60 -> MORNING
                minute < 17 * 60 -> AFTERNOON
                else -> EVENING
            }
        }
    }
}

@Serializable
enum class GoalStatus(val labelAr: String, val labelEn: String) {
    ACTIVE("نشط الآن", "Active Focus"),
    UPCOMING("قيد الإعداد", "Upcoming"),
    DEFERRED("مؤجّل", "Deferred"),
    ACHIEVED("مكتمل", "Achieved")
}

@Serializable
enum class RecurrenceType {
    ONE_OFF,
    WEEKLY,
    ALTERNATING_WEEKS
}

enum class ThemeMode(val labelAr: String, val labelEn: String) {
    SYSTEM("تلقائي", "System"),
    LIGHT("فاتح", "Light"),
    DARK("داكن", "Dark")
}

enum class AppTheme(
    val labelAr: String,
    val labelEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val isForcedDark: Boolean?,
    val previewBg: Long,
    val previewSurface: Long,
    val previewPrimary: Long,
    val previewAccent: Long
) {
    CLASSIC("كلاسيك", "Classic", "عاجي / أوبسيديان", "Ivory / Obsidian", null, 0xFFF6F7F5, 0xFFFFFFFF, 0xFF0F766E, 0xFFD97706),
    PAPER("ورقي", "Paper", "ورق كريمي دافئ", "Warm Parchment", false, 0xFFF7F3E9, 0xFFFFFDF7, 0xFF5D4037, 0xFFB45309),
    SEPIA("عتيق", "Sepia", "حبر ومخطوطات", "Antique Ink", false, 0xFFEFE6D5, 0xFFF8F2E6, 0xFF8C4A27, 0xFFC2703A),
    SAGE("واحة", "Sage", "أخضر نباتي هادئ", "Botanical Green", false, 0xFFF1F5F0, 0xFFFFFFFF, 0xFF2F6F4E, 0xFFD97706),
    ROSE_DAWN("فجر", "Dawn", "وردة الصباح الهادئ", "Rosé Pine Dawn", false, 0xFFFAF4ED, 0xFFFFFBF6, 0xFF286983, 0xFFB4637A),
    NORD("قطبي", "Nord", "أزرق شتوي مريح", "Arctic Frost", true, 0xFF2E3440, 0xFF3B4252, 0xFF88C0D0, 0xFFEBCB8B),
    ROSE_MOON("قمر", "Moon", "ليل بنفسجي هادئ", "Rosé Pine Moon", true, 0xFF232136, 0xFF2A273F, 0xFF9CCFD8, 0xFFF6C177),
    AMOLED("أسود", "AMOLED", "أسود نقي للشاشة", "True Black OLED", true, 0xFF000000, 0xFF111518, 0xFF2DD4BF, 0xFFF59E0B)
}

enum class AppLanguage(val code: String, val labelAr: String, val labelEn: String) {
    AR("ar", "العربية", "Arabic"),
    EN("en", "English", "English")
}

data class ConflictPair(
    val firstTaskId: Long,
    val secondTaskId: Long,
    val firstTitle: String,
    val secondTitle: String,
    val overlapMinutes: Int
)

data class CategoryStat(
    val category: TaskCategory,
    val completed: Int,
    val total: Int
) {
    val ratePercent: Int
        get() = if (total == 0) 0 else ((completed * 100f) / total).toInt()
}

data class InsightSummary(
    val totalCompleted: Int,
    val totalScheduled: Int,
    val overallRatePercent: Int,
    val currentStreakDays: Int,
    val longestStreakDays: Int,
    val bestWeekdayIso: Int?,
    val mostMissedTaskTitle: String?,
    val categoryStats: List<CategoryStat>
)

fun formatMinutesToTime(minutes: Int?, isArabic: Boolean): String {
    if (minutes == null) return if (isArabic) "بدون وقت" else "Untimed"
    val h24 = (minutes / 60).coerceIn(0, 23)
    val m = (minutes % 60).coerceIn(0, 59)
    val h12 = when {
        h24 == 0 -> 12
        h24 > 12 -> h24 - 12
        else -> h24
    }
    val amPm = if (isArabic) {
        if (h24 < 12) "ص" else "م"
    } else {
        if (h24 < 12) "AM" else "PM"
    }
    return String.format("%d:%02d %s", h12, m, amPm)
}

fun weekdayLabel(isoDayOfWeek: Int, isArabic: Boolean): String = if (isArabic) {
    when (isoDayOfWeek) {
        1 -> "الإثنين"
        2 -> "الثلاثاء"
        3 -> "الأربعاء"
        4 -> "الخميس"
        5 -> "الجمعة"
        6 -> "السبت"
        7 -> "الأحد"
        else -> ""
    }
} else {
    when (isoDayOfWeek) {
        1 -> "Mon"
        2 -> "Tue"
        3 -> "Wed"
        4 -> "Thu"
        5 -> "Fri"
        6 -> "Sat"
        7 -> "Sun"
        else -> ""
    }
}
