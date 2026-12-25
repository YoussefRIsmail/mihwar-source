/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 * Contact / WhatsApp: +20 101 958 4594 | Email: yousefzaky25@outlook.com
 * Unauthorized copying, modification, or redistribution is strictly prohibited.
 */

package com.youssefreda.mihwar.ui.week

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.youssefreda.mihwar.data.MihwarRepository
import com.youssefreda.mihwar.data.local.TaskEntity
import com.youssefreda.mihwar.domain.AppLanguage
import com.youssefreda.mihwar.domain.ConflictDetector
import com.youssefreda.mihwar.domain.RecurrenceType
import com.youssefreda.mihwar.domain.TaskCategory
import com.youssefreda.mihwar.domain.TimedBlock
import com.youssefreda.mihwar.domain.formatMinutesToTime
import com.youssefreda.mihwar.domain.weekdayLabel
import com.youssefreda.mihwar.ui.MihwarViewModel
import com.youssefreda.mihwar.ui.today.AddTaskDialog
import java.time.LocalDate

@Composable
fun WeekScreen(viewModel: MihwarViewModel) {
    val prefs by viewModel.prefs.collectAsState()
    val isArabic = prefs.language == AppLanguage.AR
    val allTasks by viewModel.activeTasks.collectAsState()
    val milestones by viewModel.milestones.collectAsState()

    val orderedDays = remember(prefs.weekStartDayIso) {
        (0..6).map { ((prefs.weekStartDayIso - 1 + it) % 7) + 1 }
    }

    val todayIsoDay = remember { LocalDate.now().dayOfWeek.value }
    var selectedIsoDay by remember { mutableIntStateOf(todayIsoDay) }
    var overviewMode by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var taskToCopy by remember { mutableStateOf<TaskEntity?>(null) }

    val dayStripState = rememberLazyListState()
    val selectedDayIndex = remember(orderedDays, selectedIsoDay) {
        orderedDays.indexOf(selectedIsoDay).coerceAtLeast(0)
    }

    LaunchedEffect(selectedDayIndex, overviewMode) {
        if (!overviewMode) {
            dayStripState.animateScrollToItem(selectedDayIndex)
        }
    }

    val weeklyTasks = remember(allTasks) {
        allTasks.filter { it.recurrenceType != RecurrenceType.ONE_OFF.name }
    }

    val dayTasks = remember(weeklyTasks, selectedIsoDay) {
        weeklyTasks
            .filter { MihwarRepository.parseWeekdays(it.weekdaysCsv).contains(selectedIsoDay) }
            .sortedWith(compareBy({ it.startMinute ?: Int.MAX_VALUE }, { it.id }))
    }

    val conflicts = remember(dayTasks) {
        ConflictDetector.detectConflicts(
            dayTasks.map { TimedBlock(it.id, it.title, it.startMinute, it.durationMinutes) }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isArabic) "إيقاع الأسبوع" else "Weekly Rhythm",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = !overviewMode,
                            onClick = { overviewMode = false },
                            label = { Text(if (isArabic) "يومي" else "Day") }
                        )
                        FilterChip(
                            selected = overviewMode,
                            onClick = { overviewMode = true },
                            label = { Text(if (isArabic) "شامل" else "All") }
                        )
                    }
                }
            }

            if (!overviewMode) {
                item {
                    LazyRow(
                        state = dayStripState,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(orderedDays) { _, iso ->
                            val count = weeklyTasks.count {
                                MihwarRepository.parseWeekdays(it.weekdaysCsv).contains(iso)
                            }
                            val selected = iso == selectedIsoDay
                            val isToday = iso == todayIsoDay
                            val chipBorder = if (isToday && !selected) {
                                BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                            } else {
                                BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                border = chipBorder,
                                modifier = Modifier.clickable { selectedIsoDay = iso }
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = weekdayLabel(iso, isArabic),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary
                                        else if (isToday) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "$count",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                if (conflicts.isNotEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.1f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                                val first = conflicts.first()
                                Text(
                                    text = if (isArabic) {
                                        "تعارض زمني (${first.overlapMinutes} د): «${first.firstTitle}» مع «${first.secondTitle}»"
                                    } else {
                                        "Time conflict (${first.overlapMinutes}m): ${first.firstTitle} & ${first.secondTitle}"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }

                if (dayTasks.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 28.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isArabic) {
                                        "لا توجد مهام متكررة يوم ${weekdayLabel(selectedIsoDay, true)}."
                                    } else {
                                        "No recurring tasks for ${weekdayLabel(selectedIsoDay, false)}."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                itemsIndexed(dayTasks, key = { _, t -> t.id }) { _, task ->
                    val cat = runCatching { TaskCategory.valueOf(task.category) }.getOrDefault(TaskCategory.PERSONAL)
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(cat.colorHex))
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(task.title, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "${formatMinutesToTime(task.startMinute, isArabic)} • ${task.durationMinutes}m",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { taskToCopy = task }) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null)
                            }
                            IconButton(onClick = { viewModel.deleteTask(task) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = null)
                            }
                        }
                    }
                }
            } else {
                // Full Week Overview
                itemsIndexed(orderedDays) { _, iso ->
                    val list = weeklyTasks
                        .filter { MihwarRepository.parseWeekdays(it.weekdaysCsv).contains(iso) }
                        .sortedBy { it.startMinute ?: Int.MAX_VALUE }
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = if (iso == todayIsoDay) {
                            BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                        } else {
                            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${weekdayLabel(iso, isArabic)} (${list.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            if (list.isEmpty()) {
                                Text(
                                    text = if (isArabic) "يوم مرن" else "Open day",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                list.forEach { t ->
                                    Text(
                                        text = "• ${formatMinutesToTime(t.startMinute, isArabic)} — ${t.title}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddTaskDialog(
            isArabic = isArabic,
            defaultDate = LocalDate.now(),
            defaultWeekly = true,
            milestones = milestones,
            onDismiss = { showAddDialog = false },
            onSave = { title, note, cat, rec, days, startMin, dur, prio, msId ->
                viewModel.addOrUpdateTask(
                    title = title,
                    note = note,
                    category = cat,
                    recurrenceType = rec,
                    weekdays = if (rec == RecurrenceType.ONE_OFF) days else days.ifEmpty { setOf(selectedIsoDay) },
                    oneOffDate = LocalDate.now(),
                    startMinute = startMin,
                    durationMinutes = dur,
                    isPriority = prio,
                    linkedMilestoneId = msId
                )
            }
        )
    }

    taskToCopy?.let { task ->
        AlertDialog(
            onDismissRequest = { taskToCopy = null },
            title = { Text(if (isArabic) "نسخ إلى يوم آخر" else "Duplicate to another day") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    orderedDays.forEach { targetIso ->
                        TextButton(
                            onClick = {
                                viewModel.duplicateTaskToDay(task, targetIso)
                                taskToCopy = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(weekdayLabel(targetIso, isArabic))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { taskToCopy = null }) {
                    Text(if (isArabic) "إغلاق" else "Close")
                }
            }
        )
    }
}
