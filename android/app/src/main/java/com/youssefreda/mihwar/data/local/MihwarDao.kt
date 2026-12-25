/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 * Contact / WhatsApp: +20 101 958 4594 | Email: yousefzaky25@outlook.com
 * Unauthorized copying, modification, or redistribution is strictly prohibited.
 */

package com.youssefreda.mihwar.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MihwarDao {

    // Tasks
    @Query("SELECT * FROM tasks WHERE isArchived = 0 ORDER BY COALESCE(startMinute, 9999), id")
    fun observeActiveTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE isArchived = 0")
    suspend fun getActiveTasksSync(): List<TaskEntity>

    @Query("SELECT * FROM tasks ORDER BY id")
    suspend fun getAllTasksSync(): List<TaskEntity>

    @Query("SELECT * FROM tasks WHERE id = :taskId LIMIT 1")
    suspend fun getTaskById(taskId: Long): TaskEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskEntity>)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteTaskById(taskId: Long)

    // Daily Completions & Overrides
    @Query("SELECT * FROM daily_completions WHERE isoDate = :isoDate")
    fun observeCompletionsForDate(isoDate: String): Flow<List<DailyCompletionEntity>>

    @Query("SELECT * FROM daily_completions WHERE isoDate BETWEEN :startIso AND :endIso")
    fun observeCompletionsInRange(startIso: String, endIso: String): Flow<List<DailyCompletionEntity>>

    @Query("SELECT * FROM daily_completions")
    suspend fun getAllCompletionsSync(): List<DailyCompletionEntity>

    @Query("SELECT * FROM daily_completions WHERE taskId = :taskId AND isoDate = :isoDate LIMIT 1")
    suspend fun getCompletion(taskId: Long, isoDate: String): DailyCompletionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCompletion(completion: DailyCompletionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletions(completions: List<DailyCompletionEntity>)

    // Daily Reflections
    @Query("SELECT * FROM daily_reflections WHERE isoDate = :isoDate LIMIT 1")
    fun observeReflection(isoDate: String): Flow<DailyReflectionEntity?>

    @Query("SELECT * FROM daily_reflections")
    suspend fun getAllReflectionsSync(): List<DailyReflectionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReflection(reflection: DailyReflectionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReflections(reflections: List<DailyReflectionEntity>)

    // Goals & Milestones
    @Query("SELECT * FROM goals ORDER BY status, id")
    fun observeGoals(): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals ORDER BY id")
    suspend fun getAllGoalsSync(): List<GoalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: GoalEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoals(goals: List<GoalEntity>)

    @Update
    suspend fun updateGoal(goal: GoalEntity)

    @Delete
    suspend fun deleteGoal(goal: GoalEntity)

    @Query("SELECT * FROM milestones ORDER BY goalId, orderIndex, id")
    fun observeMilestones(): Flow<List<MilestoneEntity>>

    @Query("SELECT * FROM milestones ORDER BY id")
    suspend fun getAllMilestonesSync(): List<MilestoneEntity>

    @Query("SELECT * FROM milestones WHERE id = :milestoneId LIMIT 1")
    suspend fun getMilestoneById(milestoneId: Long): MilestoneEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMilestone(milestone: MilestoneEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMilestones(milestones: List<MilestoneEntity>)

    @Update
    suspend fun updateMilestone(milestone: MilestoneEntity)

    @Delete
    suspend fun deleteMilestone(milestone: MilestoneEntity)

    // Wipe All Data
    @Query("DELETE FROM daily_completions")
    suspend fun clearCompletions()

    @Query("DELETE FROM daily_reflections")
    suspend fun clearReflections()

    @Query("DELETE FROM tasks")
    suspend fun clearTasks()

    @Query("DELETE FROM milestones")
    suspend fun clearMilestones()

    @Query("DELETE FROM goals")
    suspend fun clearGoals()
}
