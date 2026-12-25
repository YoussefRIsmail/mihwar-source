/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 * Contact / WhatsApp: +20 101 958 4594 | Email: yousefzaky25@outlook.com
 * Unauthorized copying, modification, or redistribution is strictly prohibited.
 */

package com.youssefreda.mihwar.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

/**
 * Represents either a one-off daily task (oneOffDate != null)
 * or a recurring weekly template task (recurrenceType = WEEKLY / ALTERNATING_WEEKS).
 */
@Serializable
@Entity(
    tableName = "tasks",
    indices = [Index("oneOffDate"), Index("linkedMilestoneId")]
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val note: String = "",
    val category: String = "PERSONAL", // TaskCategory.name
    val recurrenceType: String = "ONE_OFF", // RecurrenceType.name
    /** Comma-separated ISO weekdays (1=Mon..7=Sun) for recurring tasks */
    val weekdaysCsv: String = "",
    /** ISO date (yyyy-MM-dd) when recurrenceType == ONE_OFF */
    val oneOffDate: String? = null,
    /** Minutes from midnight (0..1439), null means untimed/flexible */
    val startMinute: Int? = null,
    val durationMinutes: Int = 30,
    val isPriority: Boolean = false,
    val reminderEnabled: Boolean = true,
    val reminderLeadMinutes: Int? = null,
    /** Optional anchor week epoch day for alternating weeks */
    val anchorEpochDay: Long = 0L,
    val linkedMilestoneId: Long? = null,
    val isArchived: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Serializable
@Entity(
    tableName = "daily_completions",
    primaryKeys = ["taskId", "isoDate"],
    foreignKeys = [
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("isoDate")]
)
data class DailyCompletionEntity(
    val taskId: Long,
    val isoDate: String,
    val isCompleted: Boolean = true,
    val isSkippedForDay: Boolean = false,
    val overrideTitle: String? = null,
    val overrideStartMinute: Int? = null,
    val completedAtMs: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "daily_reflections")
data class DailyReflectionEntity(
    @PrimaryKey val isoDate: String,
    val content: String,
    val updatedAtMs: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val trackName: String,
    val title: String,
    val description: String = "",
    val status: String = "ACTIVE", // GoalStatus.name
    val targetDateIso: String? = null,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Serializable
@Entity(
    tableName = "milestones",
    foreignKeys = [
        ForeignKey(
            entity = GoalEntity::class,
            parentColumns = ["id"],
            childColumns = ["goalId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("goalId")]
)
data class MilestoneEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val goalId: Long,
    val title: String,
    val targetCount: Int = 1,
    val currentCount: Int = 0,
    val isDone: Boolean = false,
    val orderIndex: Int = 0
)
