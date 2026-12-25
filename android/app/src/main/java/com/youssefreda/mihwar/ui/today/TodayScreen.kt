/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 * Contact / WhatsApp: +20 101 958 4594 | Email: yousefzaky25@outlook.com
 * Unauthorized copying, modification, or redistribution is strictly prohibited.
 */

package com.youssefreda.mihwar.ui.today

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.youssefreda.mihwar.data.MihwarRepository
import com.youssefreda.mihwar.data.local.DailyCompletionEntity
import com.youssefreda.mihwar.data.local.TaskEntity
import com.youssefreda.mihwar.domain.AppLanguage
import com.youssefreda.mihwar.domain.HijriDateHelper
import com.youssefreda.mihwar.domain.TaskCategory
import com.youssefreda.mihwar.domain.TimeOfDaySlot
import com.youssefreda.mihwar.domain.formatMinutesToTime
import com.youssefreda.mihwar.ui.MihwarViewModel
import java.time.LocalDate
import java.time.LocalTime

private data class TodayTaskRow(
    val task: TaskEntity,
    val title: String,
    val startMinute: Int?,
    val isCompleted: Boolean
)

@Composable
fun TodayScreen(viewModel: MihwarViewModel) {
    val prefs by viewModel.prefs.collectAsState()
    val isArabic = prefs.language == AppLanguage.AR
    val today = remember { LocalDate.now() }
    val allTasks by viewModel.activeTasks.collectAsState()
    val milestones by viewModel.milestones.collectAsState()
    val completions by viewModel.observeCompletionsForDate(today).collectAsState(initial = emptyList())
    val reflection by viewModel.observeReflection(today).collectAsState(initial = null)
    val haptics = LocalHapticFeedback.current

    var showAddDialog by remember { mutableStateOf(false) }
    var reflectionExpanded by remember { mutableStateOf(false) }
    var reflectionDraft by remember(reflection?.content) { mutableStateOf(reflection?.content.orEmpty()) }

    val completionMap = remember(completions) { completions.associateBy { it.taskId } }
    val rows = remember(allTasks, completionMap, today) {
        allTasks
            .filter { MihwarRepository.appliesToDate(it, today) }
            .filter { completionMap[it.id]?.isSkippedForDay != true }
            .map { task ->
                val comp = completionMap[task.id]
                TodayTaskRow(
                    task = task,
                    title = comp?.overrideTitle?.takeIf { it.isNotBlank() } ?: task.title,
                    startMinute = comp?.overrideStartMinute ?: task.startMinute,
                    isCompleted = comp?.isCompleted == true
                )
            }
            .sortedWith(compareBy({ it.startMinute ?: Int.MAX_VALUE }, { it.task.id }))
    }

    val completedCount = rows.count { it.isCompleted }
    val totalCount = rows.size
    val progress = if (totalCount == 0) 0f else completedCount.toFloat() / totalCount
    val dualDate = remember(today, prefs.hijriOffsetDays, isArabic) {
        HijriDateHelper.formatDualDate(today, prefs.hijriOffsetDays, isArabic)
    }

    val nowMinutes = remember { LocalTime.now().hour * 60 + LocalTime.now().minute }
    val nextFocus = remember(rows, nowMinutes) {
        rows.firstOrNull { !it.isCompleted && (it.startMinute ?: Int.MAX_VALUE) >= nowMinutes - 30 }
            ?: rows.firstOrNull { !it.isCompleted }
    }

    val grouped = remember(rows) {
        TimeOfDaySlot.entries.mapNotNull { slot ->
            val items = rows.filter { TimeOfDaySlot.fromStartMinute(it.startMinute) == slot }
            if (items.isEmpty()) null else slot to items
        }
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
                Icon(Icons.Rounded.Add, contentDescription = if (isArabic) "إضافة مهمة" else "Add Task")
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
            // Dual Date Header & Progress Ring
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isArabic) "مِحْوَر • اليوم" else "Mihwar • Today",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = dualDate.gregorianLabel,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            if (prefs.showHijriDate) {
                                Text(
                                    text = dualDate.hijriLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(60.dp)) {
                            CircularProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.fillMaxSize(),
                                strokeWidth = 5.dp,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${(progress * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Active Focus Card
            if (nextFocus != null) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (isArabic) "كتلة التركيز القادمة" else "Active Focus Block",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                )
                            }
                            Text(
                                text = nextFocus.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = buildString {
                                        append(formatMinutesToTime(nextFocus.startMinute, isArabic))
                                        append(" • ")
                                        append(if (isArabic) "${nextFocus.task.durationMinutes} دقيقة" else "${nextFocus.task.durationMinutes} min")
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                                )
                                Button(
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        viewModel.toggleTaskCompleted(nextFocus.task.id, today, true)
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.onPrimary,
                                        contentColor = MaterialTheme.colorScheme.primary
                                    )
                                ) {
                                    Text(if (isArabic) "إتمام الآن" else "Complete")
                                }
                            }
                        }
                    }
                }
            }

            // Empty State
            if (rows.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (isArabic) "يومك هادئ ومنظم ✨" else "Your day is open and calm ✨",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (isArabic) {
                                    "اضغط على زر + لإضافة مهمة اليوم أو بناء إيقاعك الأسبوعي."
                                } else {
                                    "Tap + to add a task for today or build your weekly rhythm."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Quick-Check Timeline grouped by slot
            grouped.forEach { (slot, slotItems) ->
                item {
                    Text(
                        text = if (isArabic) slot.labelAr else slot.labelEn,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                    )
                }
                items(slotItems, key = { it.task.id }) { row ->
                    TodayTaskCard(
                        row = row,
                        isArabic = isArabic,
                        onToggle = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.toggleTaskCompleted(row.task.id, today, !row.isCompleted)
                        },
                        onDelete = { viewModel.deleteTask(row.task) }
                    )
                }
            }

            // Collapsible Daily Reflection
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { reflectionExpanded = !reflectionExpanded },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.EditNote,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (isArabic) "تأمل اليوم السريع" else "Quick Daily Reflection",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Icon(
                                if (reflectionExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null
                            )
                        }
                        AnimatedVisibility(visible = reflectionExpanded) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = reflectionDraft,
                                    onValueChange = { reflectionDraft = it },
                                    placeholder = {
                                        Text(
                                            if (isArabic) "ما الذي سار بشكل ممتاز اليوم؟" else "What went well today?"
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    minLines = 2
                                )
                                Button(
                                    onClick = { viewModel.saveReflection(today, reflectionDraft) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Text(if (isArabic) "حفظ الملاحظة" else "Save Note")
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
            defaultDate = today,
            milestones = milestones,
            onDismiss = { showAddDialog = false },
            onSave = { title, note, cat, rec, days, startMin, dur, prio, msId ->
                viewModel.addOrUpdateTask(
                    title = title,
                    note = note,
                    category = cat,
                    recurrenceType = rec,
                    weekdays = days,
                    oneOffDate = today,
                    startMinute = startMin,
                    durationMinutes = dur,
                    isPriority = prio,
                    linkedMilestoneId = msId
                )
            }
        )
    }
}

@Composable
private fun TodayTaskCard(
    row: TodayTaskRow,
    isArabic: Boolean,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val category = runCatching { TaskCategory.valueOf(row.task.category) }.getOrDefault(TaskCategory.PERSONAL)
    val bgColor by animateColorAsState(
        targetValue = if (row.isCompleted) {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        label = "taskCardBg"
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = bgColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(38.dp)
                    .clip(CircleShape)
                    .background(Color(category.colorHex))
            )
            Spacer(Modifier.width(10.dp))
            Icon(
                imageVector = if (row.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (row.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = row.title,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        textDecoration = if (row.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    )
                    if (row.task.isPriority) {
                        Icon(
                            Icons.Rounded.Star,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                Text(
                    text = "${if (isArabic) category.labelAr else category.labelEn} • ${formatMinutesToTime(row.startMinute, isArabic)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Rounded.DeleteOutline,
                    contentDescription = if (isArabic) "حذف" else "Delete",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
