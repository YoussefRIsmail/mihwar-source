/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 * Contact / WhatsApp: +20 101 958 4594 | Email: yousefzaky25@outlook.com
 * Unauthorized copying, modification, or redistribution is strictly prohibited.
 */

package com.youssefreda.mihwar.domain

import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoField
import java.util.Locale

data class DualDate(
    val gregorianLabel: String,
    val hijriLabel: String
)

object HijriDateHelper {

    private val arabicMonths = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    private val englishMonths = listOf(
        "Muharram", "Safar", "Rabi' I", "Rabi' II",
        "Jumada I", "Jumada II", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qa'dah", "Dhu al-Hijjah"
    )

    fun formatDualDate(
        date: LocalDate,
        hijriOffsetDays: Int,
        isArabic: Boolean
    ): DualDate {
        val locale = if (isArabic) Locale("ar") else Locale.ENGLISH
        val gregPattern = if (isArabic) "EEEE، d MMMM yyyy" else "EEEE, d MMMM yyyy"
        val gregLabel = date.format(DateTimeFormatter.ofPattern(gregPattern, locale))

        val adjusted = date.plusDays(hijriOffsetDays.coerceIn(-2, 2).toLong())
        val hijrahDate = HijrahDate.from(adjusted)
        val day = hijrahDate.get(ChronoField.DAY_OF_MONTH)
        val monthIdx = (hijrahDate.get(ChronoField.MONTH_OF_YEAR) - 1).coerceIn(0, 11)
        val year = hijrahDate.get(ChronoField.YEAR)

        val hijriLabel = if (isArabic) {
            "$day ${arabicMonths[monthIdx]} $year هـ"
        } else {
            "$day ${englishMonths[monthIdx]} $year AH"
        }
        return DualDate(gregorianLabel = gregLabel, hijriLabel = hijriLabel)
    }

    fun formatShortMonthYear(year: Int, month: Int, isArabic: Boolean): String {
        val locale = if (isArabic) Locale("ar") else Locale.ENGLISH
        val date = LocalDate.of(year, month, 1)
        return date.format(DateTimeFormatter.ofPattern("MMMM yyyy", locale))
    }
}
