/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 * Contact / WhatsApp: +20 101 958 4594 | Email: yousefzaky25@outlook.com
 * Unauthorized copying, modification, or redistribution is strictly prohibited.
 */

package com.youssefreda.mihwar.ui.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.youssefreda.mihwar.data.local.MilestoneEntity
import com.youssefreda.mihwar.domain.RecurrenceType
import com.youssefreda.mihwar.domain.TaskCategory
import com.youssefreda.mihwar.domain.formatMinutesToTime
import com.youssefreda.mihwar.domain.weekdayLabel
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddTaskDialog(
    isArabic: Boolean,
    defaultDate: LocalDate,
    defaultWeekly: Boolean = false,
    milestones: List<MilestoneEntity> = emptyList(),
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        note: String,
        category: TaskCategory,
        recurrenceType: RecurrenceType,
        weekdays: Set<Int>,
        startMinute: Int?,
        durationMinutes: Int,
        isPriority: Boolean,
        linkedMilestoneId: Long?
    ) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(TaskCategory.WORK) }
    var recurrenceType by remember {
        mutableStateOf(if (defaultWeekly) RecurrenceType.WEEKLY else RecurrenceType.ONE_OFF)
    }
    var selectedDays by remember { mutableStateOf(setOf(defaultDate.dayOfWeek.value)) }
    var hasTime by remember { mutableStateOf(true) }
    var startHour by remember { mutableIntStateOf(9) }
    var startMin by remember { mutableIntStateOf(0) }
    var duration by remember { mutableIntStateOf(45) }
    var isPriority by remember { mutableStateOf(false) }
    var selectedMilestoneId by remember { mutableStateOf<Long?>(null) }

    val quickTimeOptions = listOf(6 * 60, 8 * 60, 9 * 60, 12 * 60, 15 * 60, 18 * 60, 20 * 60, 21 * 60 + 30)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isArabic) "إضافة مهمة جديدة" else "Add New Task",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(if (isArabic) "عنوان المهمة" else "Task title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(if (isArabic) "ملاحظة (اختياري)" else "Note (optional)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = if (isArabic) "التصنيف" else "Category",
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TaskCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(if (isArabic) cat.labelAr else cat.labelEn) }
                        )
                    }
                }

                Text(
                    text = if (isArabic) "التكرار" else "Recurrence",
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = recurrenceType == RecurrenceType.ONE_OFF,
                        onClick = { recurrenceType = RecurrenceType.ONE_OFF },
                        label = { Text(if (isArabic) "اليوم فقط" else "One-off") }
                    )
                    FilterChip(
                        selected = recurrenceType == RecurrenceType.WEEKLY,
                        onClick = { recurrenceType = RecurrenceType.WEEKLY },
                        label = { Text(if (isArabic) "أسبوعي" else "Weekly") }
                    )
                    FilterChip(
                        selected = recurrenceType == RecurrenceType.ALTERNATING_WEEKS,
                        onClick = { recurrenceType = RecurrenceType.ALTERNATING_WEEKS },
                        label = { Text(if (isArabic) "أسبوع بعد أسبوع" else "Biweekly") }
                    )
                }

                if (recurrenceType != RecurrenceType.ONE_OFF) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(6, 7, 1, 2, 3, 4, 5).forEach { iso ->
                            val isSel = selectedDays.contains(iso)
                            FilterChip(
                                selected = isSel,
                                onClick = {
                                    selectedDays = if (isSel && selectedDays.size > 1) {
                                        selectedDays - iso
                                    } else {
                                        selectedDays + iso
                                    }
                                },
                                label = { Text(weekdayLabel(iso, isArabic).take(if (isArabic) 6 else 3)) }
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = hasTime, onCheckedChange = { hasTime = it })
                    Text(if (isArabic) "تحديد وقت للمهمة" else "Schedule a time")
                }

                if (hasTime) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        quickTimeOptions.forEach { mins ->
                            val currentTotal = startHour * 60 + startMin
                            FilterChip(
                                selected = currentTotal == mins,
                                onClick = {
                                    startHour = mins / 60
                                    startMin = mins % 60
                                },
                                label = { Text(formatMinutesToTime(mins, isArabic)) }
                            )
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(15, 30, 45, 60, 90).forEach { d ->
                            FilterChip(
                                selected = duration == d,
                                onClick = { duration = d },
                                label = { Text(if (isArabic) "$d د" else "${d}m") }
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isPriority, onCheckedChange = { isPriority = it })
                    Text(if (isArabic) "أولوية قصوى (كتلة تركيز)" else "High Priority Focus Block")
                }

                if (milestones.isNotEmpty()) {
                    Text(
                        text = if (isArabic) "ربط بمرحلة هدف (اختياري)" else "Link to Goal Milestone (optional)",
                        style = MaterialTheme.typography.labelLarge
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilterChip(
                            selected = selectedMilestoneId == null,
                            onClick = { selectedMilestoneId = null },
                            label = { Text(if (isArabic) "بدون" else "None") }
                        )
                        milestones.take(6).forEach { ms ->
                            FilterChip(
                                selected = selectedMilestoneId == ms.id,
                                onClick = { selectedMilestoneId = ms.id },
                                label = { Text(ms.title.take(18)) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank(),
                onClick = {
                    onSave(
                        title,
                        note,
                        category,
                        recurrenceType,
                        selectedDays,
                        if (hasTime) startHour * 60 + startMin else null,
                        duration,
                        isPriority,
                        selectedMilestoneId
                    )
                    onDismiss()
                }
            ) {
                Text(if (isArabic) "حفظ" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isArabic) "إلغاء" else "Cancel")
            }
        }
    )
}
