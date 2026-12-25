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
