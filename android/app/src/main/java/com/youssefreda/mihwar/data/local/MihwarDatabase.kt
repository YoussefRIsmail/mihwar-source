/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 * Contact / WhatsApp: +20 101 958 4594 | Email: yousefzaky25@outlook.com
 * Unauthorized copying, modification, or redistribution is strictly prohibited.
 */

package com.youssefreda.mihwar.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        TaskEntity::class,
        DailyCompletionEntity::class,
        DailyReflectionEntity::class,
        GoalEntity::class,
        MilestoneEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MihwarDatabase : RoomDatabase() {
    abstract fun dao(): MihwarDao

    companion object {
        @Volatile
        private var INSTANCE: MihwarDatabase? = null

        fun getInstance(context: Context): MihwarDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MihwarDatabase::class.java,
                    "mihwar_local.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
