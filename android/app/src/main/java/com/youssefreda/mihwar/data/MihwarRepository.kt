/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 * Contact / WhatsApp: +20 101 958 4594 | Email: yousefzaky25@outlook.com
 * Unauthorized copying, modification, or redistribution is strictly prohibited.
 */

package com.youssefreda.mihwar.data

import com.youssefreda.mihwar.data.backup.BackupManager
import com.youssefreda.mihwar.data.backup.MihwarBackupPayload
import com.youssefreda.mihwar.data.local.DailyCompletionEntity
import com.youssefreda.mihwar.data.local.DailyReflectionEntity
import com.youssefreda.mihwar.data.local.GoalEntity
import com.youssefreda.mihwar.data.local.MihwarDao
import com.youssefreda.mihwar.data.local.MilestoneEntity
import com.youssefreda.mihwar.data.local.TaskEntity
import com.youssefreda.mihwar.domain.RecurrenceType
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

class MihwarRepository(private val dao: MihwarDao) {

    val activeTasks: Flow<List<TaskEntity>> = dao.observeActiveTasks()
    val goals: Flow<List<GoalEntity>> = dao.observeGoals()
    val milestones: Flow<List<MilestoneEntity>> = dao.observeMilestones()

    fun observeCompletionsForDate(date: LocalDate): Flow<List<DailyCompletionEntity>> =
        dao.observeCompletionsForDate(date.toString())

    fun observeCompletionsInRange(start: LocalDate, end: LocalDate): Flow<List<DailyCompletionEntity>> =
        dao.observeCompletionsInRange(start.toString(), end.toString())

    fun observeReflection(date: LocalDate): Flow<DailyReflectionEntity?> =
        dao.observeReflection(date.toString())

    suspend fun getActiveTasksSync(): List<TaskEntity> = dao.getActiveTasksSync()

    suspend fun saveTask(task: TaskEntity): Long =
        if (task.id == 0L) dao.insertTask(task) else {
            dao.updateTask(task)
            task.id
        }

    suspend fun deleteTask(task: TaskEntity) = dao.deleteTask(task)

    suspend fun setTaskCompleted(taskId: Long, date: LocalDate, completed: Boolean) {
        val existing = dao.getCompletion(taskId, date.toString())
        val updated = (existing ?: DailyCompletionEntity(taskId = taskId, isoDate = date.toString()))
            .copy(
                isCompleted = completed,
                isSkippedForDay = false,
                completedAtMs = System.currentTimeMillis()
            )
        dao.upsertCompletion(updated)

        // Advance linked goal milestone when completing a task
        if (existing?.isCompleted != completed) {
            val task = dao.getTaskById(taskId)
            val milestoneId = task?.linkedMilestoneId
            if (milestoneId != null) {
                val ms = dao.getMilestoneById(milestoneId)
                if (ms != null) {
                    val delta = if (completed) 1 else -1
                    val nextCount = (ms.currentCount + delta).coerceIn(0, ms.targetCount)
                    dao.updateMilestone(
                        ms.copy(
                            currentCount = nextCount,
                            isDone = nextCount >= ms.targetCount
                        )
                    )
                }
            }
        }
    }

    suspend fun overrideTaskForDate(
        taskId: Long,
        date: LocalDate,
        newTitle: String?,
        newStartMinute: Int?,
        skipForDay: Boolean = false
    ) {
        val existing = dao.getCompletion(taskId, date.toString())
        dao.upsertCompletion(
            (existing ?: DailyCompletionEntity(taskId = taskId, isoDate = date.toString(), isCompleted = false))
                .copy(
                    overrideTitle = newTitle,
                    overrideStartMinute = newStartMinute,
                    isSkippedForDay = skipForDay
                )
        )
    }

    suspend fun saveReflection(date: LocalDate, content: String) {
        dao.upsertReflection(
            DailyReflectionEntity(
                isoDate = date.toString(),
                content = content.trim(),
                updatedAtMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveGoal(goal: GoalEntity): Long =
        if (goal.id == 0L) dao.insertGoal(goal) else {
            dao.updateGoal(goal)
            goal.id
        }

    suspend fun deleteGoal(goal: GoalEntity) = dao.deleteGoal(goal)

    suspend fun saveMilestone(milestone: MilestoneEntity): Long =
        if (milestone.id == 0L) dao.insertMilestone(milestone) else {
            dao.updateMilestone(milestone)
            milestone.id
        }

    suspend fun deleteMilestone(milestone: MilestoneEntity) = dao.deleteMilestone(milestone)

    suspend fun exportBackupJson(): String {
        val payload = MihwarBackupPayload(
            tasks = dao.getAllTasksSync(),
            completions = dao.getAllCompletionsSync(),
            reflections = dao.getAllReflectionsSync(),
            goals = dao.getAllGoalsSync(),
            milestones = dao.getAllMilestonesSync()
        )
        return BackupManager.encode(payload)
    }

    suspend fun restoreFromBackup(payload: MihwarBackupPayload) {
        dao.clearCompletions()
        dao.clearReflections()
        dao.clearTasks()
        dao.clearMilestones()
        dao.clearGoals()

        dao.insertGoals(payload.goals)
        dao.insertMilestones(payload.milestones)
        dao.insertTasks(payload.tasks)
        dao.insertCompletions(payload.completions)
        dao.insertReflections(payload.reflections)
    }

    suspend fun wipeAllData() {
        dao.clearCompletions()
        dao.clearReflections()
        dao.clearTasks()
        dao.clearMilestones()
        dao.clearGoals()
    }

    companion object {
        fun appliesToDate(task: TaskEntity, date: LocalDate): Boolean {
            if (task.isArchived) return false
            return when (runCatching { RecurrenceType.valueOf(task.recurrenceType) }.getOrDefault(RecurrenceType.ONE_OFF)) {
                RecurrenceType.ONE_OFF -> task.oneOffDate == date.toString()
                RecurrenceType.WEEKLY -> {
                    val iso = date.dayOfWeek.value
                    parseWeekdays(task.weekdaysCsv).contains(iso)
                }
                RecurrenceType.ALTERNATING_WEEKS -> {
                    val iso = date.dayOfWeek.value
                    if (!parseWeekdays(task.weekdaysCsv).contains(iso)) return false
                    val weekDiff = (date.toEpochDay() - task.anchorEpochDay) / 7L
                    weekDiff % 2L == 0L
                }
            }
        }

        fun parseWeekdays(csv: String): Set<Int> =
            csv.split(",")
                .mapNotNull { it.trim().toIntOrNull() }
                .filter { it in 1..7 }
                .toSet()
    }
}
