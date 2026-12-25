/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 * Contact / WhatsApp: +20 101 958 4594 | Email: yousefzaky25@outlook.com
 * Unauthorized copying, modification, or redistribution is strictly prohibited.
 */

package com.youssefreda.mihwar.domain

import java.time.LocalDate

data class DayCompletionRecord(
    val date: LocalDate,
    val scheduledCount: Int,
    val completedCount: Int
) {
    val ratio: Float
        get() = if (scheduledCount == 0) 0f else (completedCount.toFloat() / scheduledCount).coerceIn(0f, 1f)
}

object StatsCalculator {

    fun calculateCurrentStreak(records: List<DayCompletionRecord>, today: LocalDate): Int {
        val byDate = records.associateBy { it.date }
        var streak = 0
        var cursor = today
        while (true) {
            val rec = byDate[cursor]
            if (rec != null && rec.scheduledCount > 0 && rec.completedCount > 0) {
                streak++
                cursor = cursor.minusDays(1)
            } else if (cursor == today && (rec == null || rec.completedCount == 0)) {
                // Allow streak to continue if today just started
                cursor = cursor.minusDays(1)
                if (byDate[cursor]?.let { it.scheduledCount > 0 && it.completedCount > 0 } != true) {
                    break
                }
            } else {
                break
            }
        }
        return streak
    }

    fun calculateLongestStreak(records: List<DayCompletionRecord>): Int {
        val activeDates = records
            .filter { it.scheduledCount > 0 && it.completedCount > 0 }
            .map { it.date }
            .distinct()
            .sorted()

        var longest = 0
        var current = 0
        var prev: LocalDate? = null
        for (date in activeDates) {
            current = if (prev != null && prev.plusDays(1) == date) current + 1 else 1
            if (current > longest) longest = current
            prev = date
        }
        return longest
    }

    fun calculateBestWeekday(records: List<DayCompletionRecord>): Int? {
        val grouped = records
            .filter { it.scheduledCount > 0 }
            .groupBy { it.date.dayOfWeek.value }
        if (grouped.isEmpty()) return null
        return grouped.maxByOrNull { (_, days) ->
            days.sumOf { it.completedCount }.toDouble() / days.sumOf { it.scheduledCount }.coerceAtLeast(1)
        }?.key
    }
}
