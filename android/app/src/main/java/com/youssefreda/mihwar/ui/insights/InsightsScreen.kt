/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 * Contact / WhatsApp: +20 101 958 4594 | Email: yousefzaky25@outlook.com
 * Unauthorized copying, modification, or redistribution is strictly prohibited.
 */

package com.youssefreda.mihwar.ui.insights

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.youssefreda.mihwar.data.MihwarRepository
import com.youssefreda.mihwar.domain.AppLanguage
import com.youssefreda.mihwar.domain.DayCompletionRecord
import com.youssefreda.mihwar.domain.HijriDateHelper
import com.youssefreda.mihwar.domain.StatsCalculator
import com.youssefreda.mihwar.domain.TaskCategory
import com.youssefreda.mihwar.domain.weekdayLabel
import com.youssefreda.mihwar.ui.MihwarViewModel
import java.time.LocalDate
import java.time.YearMonth

private fun shortWeekdayHeader(isoDayOfWeek: Int, isArabic: Boolean): String = if (isArabic) {
    when (isoDayOfWeek) {
        6 -> "س"
        7 -> "ح"
        1 -> "ن"
        2 -> "ث"
        3 -> "ر"
        4 -> "خ"
        5 -> "ج"
        else -> ""
    }
} else {
    when (isoDayOfWeek) {
        6 -> "Sat"
        7 -> "Sun"
        1 -> "Mon"
        2 -> "Tue"
        3 -> "Wed"
        4 -> "Thu"
        5 -> "Fri"
        else -> ""
    }
}

@Composable
fun InsightsScreen(viewModel: MihwarViewModel) {
    val prefs by viewModel.prefs.collectAsState()
    val isArabic = prefs.language == AppLanguage.AR
    val allTasks by viewModel.activeTasks.collectAsState()

    var currentMonth by remember { mutableStateOf(YearMonth.now()) }
    var selectedInspectDate by remember { mutableStateOf<LocalDate?>(null) }

    val orderedWeekdays = remember(prefs.weekStartDayIso) {
        (0..6).map { ((prefs.weekStartDayIso - 1 + it) % 7) + 1 }
    }

    val startOfMonth = currentMonth.atDay(1)
    val endOfMonth = currentMonth.atEndOfMonth()
    val monthCompletions by viewModel
        .observeCompletionsInRange(startOfMonth, endOfMonth)
        .collectAsState(initial = emptyList())

    val dayRecords = remember(currentMonth, allTasks, monthCompletions) {
        val byDate = monthCompletions.groupBy { it.isoDate }
        (1..currentMonth.lengthOfMonth()).map { day ->
            val date = currentMonth.atDay(day)
            val scheduled = allTasks.filter { MihwarRepository.appliesToDate(it, date) }
            val completedIds = byDate[date.toString()]?.filter { it.isCompleted }?.map { it.taskId }?.toSet().orEmpty()
            DayCompletionRecord(
                date = date,
                scheduledCount = scheduled.size,
                completedCount = scheduled.count { completedIds.contains(it.id) }
            )
        }
    }

    // Pad leading empty cells so day 1 aligns cleanly under its real weekday column
    val calendarCells: List<DayCompletionRecord?> = remember(dayRecords, orderedWeekdays) {
        val firstDayIso = startOfMonth.dayOfWeek.value
        val leadingBlanks = orderedWeekdays.indexOf(firstDayIso).coerceAtLeast(0)
        List(leadingBlanks) { null } + dayRecords
    }

    val currentStreak = remember(dayRecords) { StatsCalculator.calculateCurrentStreak(dayRecords, LocalDate.now()) }
    val longestStreak = remember(dayRecords) { StatsCalculator.calculateLongestStreak(dayRecords) }
    val bestWeekday = remember(dayRecords) { StatsCalculator.calculateBestWeekday(dayRecords) }
    val totalCompleted = dayRecords.sumOf { it.completedCount }
    val totalScheduled = dayRecords.sumOf { it.scheduledCount }
    val overallPct = if (totalScheduled == 0) 0 else ((totalCompleted * 100f) / totalScheduled).toInt()

    val primaryColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = if (isArabic) "الشهر والتحليلات" else "Monthly Insights",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        // Streak & Rate Summary Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    title = if (isArabic) "نسبة الإنجاز" else "Completion",
                    value = "$overallPct%",
                    subtitle = "$totalCompleted / $totalScheduled",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = if (isArabic) "الاستمرارية" else "Streak",
                    value = "$currentStreak",
                    subtitle = if (isArabic) "الأطول: $longestStreak يوم" else "Best: ${longestStreak}d",
                    showFlame = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Monthly Ring Calendar with Weekday Headers
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { currentMonth = currentMonth.minusMonths(1) }) {
                            Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                        }
                        Text(
                            text = HijriDateHelper.formatShortMonthYear(
                                currentMonth.year,
                                currentMonth.monthValue,
                                isArabic
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { currentMonth = currentMonth.plusMonths(1) }) {
                            Icon(Icons.Rounded.ChevronLeft, contentDescription = null)
                        }
                    }

                    // Weekday Column Header Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        orderedWeekdays.forEach { iso ->
                            Text(
                                text = shortWeekdayHeader(iso, isArabic),
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    val chunks = calendarCells.chunked(7)
                    chunks.forEach { weekRow ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            weekRow.forEach { rec ->
                                if (rec == null) {
                                    Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                                } else {
                                    val isToday = rec.date == LocalDate.now()
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clickable { selectedInspectDate = rec.date }
                                    ) {
                                        Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                                            val stroke = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                                            drawCircle(color = trackColor, style = stroke)
                                            if (rec.ratio > 0f) {
                                                drawArc(
                                                    color = primaryColor,
                                                    startAngle = -90f,
                                                    sweepAngle = rec.ratio * 360f,
                                                    useCenter = false,
                                                    style = stroke
                                                )
                                            }
                                        }
                                        Text(
                                            text = "${rec.date.dayOfMonth}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isToday) primaryColor else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                            repeat(7 - weekRow.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Selected Day Quick Inspector
        selectedInspectDate?.let { d ->
            val rec = dayRecords.firstOrNull { it.date == d }
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = HijriDateHelper.formatDualDate(d, prefs.hijriOffsetDays, isArabic).gregorianLabel,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = if (isArabic) {
                                "تم إنجاز ${rec?.completedCount ?: 0} من أصل ${rec?.scheduledCount ?: 0} مهام"
                            } else {
                                "Completed ${rec?.completedCount ?: 0} of ${rec?.scheduledCount ?: 0} tasks"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        // Smart Insight Banner
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (isArabic) "خلاصة ذكية" else "Smart Insight",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (bestWeekday != null) {
                            if (isArabic) {
                                "أكثر أيامك إنجازاً هذا الشهر هو يوم ${weekdayLabel(bestWeekday, true)}."
                            } else {
                                "Your most productive weekday this month is ${weekdayLabel(bestWeekday, false)}."
                            }
                        } else {
                            if (isArabic) {
                                "ابدأ بإنجاز مهامك اليومية لتظهر لك تحليلات التقدم هنا."
                            } else {
                                "Complete a few daily tasks to unlock your offline insights."
                            }
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        // Category Consistency Breakdown
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isArabic) "توازن المحاور" else "Category Balance",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    TaskCategory.entries.forEach { cat ->
                        val catTasks = allTasks.filter { it.category == cat.name }
                        val ratio = if (allTasks.isEmpty()) 0f else catTasks.size.toFloat() / allTasks.size
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(if (isArabic) cat.labelAr else cat.labelEn, style = MaterialTheme.typography.bodySmall)
                                Text("${catTasks.size}", style = MaterialTheme.typography.labelSmall)
                            }
                            LinearProgressIndicator(
                                progress = { ratio },
                                modifier = Modifier.fillMaxWidth().height(6.dp),
                                color = Color(cat.colorHex),
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    subtitle: String,
    showFlame: Boolean = false,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                if (showFlame) {
                    Icon(
                        Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
