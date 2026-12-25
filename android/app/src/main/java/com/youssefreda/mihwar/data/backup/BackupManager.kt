/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 * Contact / WhatsApp: +20 101 958 4594 | Email: yousefzaky25@outlook.com
 * Unauthorized copying, modification, or redistribution is strictly prohibited.
 */

package com.youssefreda.mihwar.data.backup

import com.youssefreda.mihwar.data.local.DailyCompletionEntity
import com.youssefreda.mihwar.data.local.DailyReflectionEntity
import com.youssefreda.mihwar.data.local.GoalEntity
import com.youssefreda.mihwar.data.local.MilestoneEntity
import com.youssefreda.mihwar.data.local.TaskEntity
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class MihwarBackupPayload(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val app: String = "Mihwar",
    val exportedAtMs: Long = System.currentTimeMillis(),
    val tasks: List<TaskEntity> = emptyList(),
    val completions: List<DailyCompletionEntity> = emptyList(),
    val reflections: List<DailyReflectionEntity> = emptyList(),
    val goals: List<GoalEntity> = emptyList(),
    val milestones: List<MilestoneEntity> = emptyList()
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
    }
}

object BackupManager {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encode(payload: MihwarBackupPayload): String = json.encodeToString(payload)

    fun decodeAndValidate(rawJson: String): Result<MihwarBackupPayload> = runCatching {
        val payload = json.decodeFromString<MihwarBackupPayload>(rawJson)
        require(payload.schemaVersion in 1..MihwarBackupPayload.CURRENT_SCHEMA_VERSION) {
            "Unsupported backup schemaVersion: ${payload.schemaVersion}"
        }
        payload
    }
}
