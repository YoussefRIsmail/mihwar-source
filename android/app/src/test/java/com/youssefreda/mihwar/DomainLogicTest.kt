/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 */

package com.youssefreda.mihwar

import com.youssefreda.mihwar.data.backup.BackupManager
import com.youssefreda.mihwar.data.backup.MihwarBackupPayload
import com.youssefreda.mihwar.data.local.TaskEntity
import com.youssefreda.mihwar.domain.ConflictDetector
import com.youssefreda.mihwar.domain.DayCompletionRecord
import com.youssefreda.mihwar.domain.StatsCalculator
import com.youssefreda.mihwar.domain.TimedBlock
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainLogicTest {

    @Test
    fun detectsOverlappingTimeBlocks() {
        val conflicts = ConflictDetector.detectConflicts(
            listOf(
                TimedBlock(1L, "Deep Work", startMinute = 9 * 60, durationMinutes = 60),
                TimedBlock(2L, "Call", startMinute = 9 * 60 + 30, durationMinutes = 45),
                TimedBlock(3L, "Lunch", startMinute = 13 * 60, durationMinutes = 30)
            )
        )
        assertEquals(1, conflicts.size)
        assertEquals(30, conflicts.first().overlapMinutes)
    }

    @Test
    fun calculatesStreaksCorrectly() {
        val today = LocalDate.of(2026, 12, 25)
        val records = listOf(
            DayCompletionRecord(today.minusDays(2), scheduledCount = 3, completedCount = 2),
            DayCompletionRecord(today.minusDays(1), scheduledCount = 3, completedCount = 3),
            DayCompletionRecord(today, scheduledCount = 3, completedCount = 1)
        )
        assertEquals(3, StatsCalculator.calculateCurrentStreak(records, today))
        assertEquals(3, StatsCalculator.calculateLongestStreak(records))
    }

    @Test
    fun roundTripsBackupJsonSchemaV1() {
        val original = MihwarBackupPayload(
            tasks = listOf(TaskEntity(id = 1L, title = "Morning reading", category = "LEARNING"))
        )
        val encoded = BackupManager.encode(original)
        val decoded = BackupManager.decodeAndValidate(encoded)
        assertTrue(decoded.isSuccess)
        assertEquals(1, decoded.getOrThrow().schemaVersion)
        assertEquals("Morning reading", decoded.getOrThrow().tasks.first().title)
    }
}
