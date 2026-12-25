/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 * Contact / WhatsApp: +20 101 958 4594 | Email: yousefzaky25@outlook.com
 * Unauthorized copying, modification, or redistribution is strictly prohibited.
 */

package com.youssefreda.mihwar.domain

data class TimedBlock(
    val id: Long,
    val title: String,
    val startMinute: Int?,
    val durationMinutes: Int
)

object ConflictDetector {

    fun detectConflicts(blocks: List<TimedBlock>): List<ConflictPair> {
        val timed = blocks
            .filter { it.startMinute != null && it.durationMinutes > 0 }
            .sortedBy { it.startMinute!! }

        val conflicts = mutableListOf<ConflictPair>()
        for (i in 0 until timed.size) {
            val a = timed[i]
            val aStart = a.startMinute!!
            val aEnd = aStart + a.durationMinutes
            for (j in i + 1 until timed.size) {
                val b = timed[j]
                val bStart = b.startMinute!!
                if (bStart >= aEnd) break
                val bEnd = bStart + b.durationMinutes
                val overlap = minOf(aEnd, bEnd) - maxOf(aStart, bStart)
                if (overlap > 0) {
                    conflicts += ConflictPair(
                        firstTaskId = a.id,
                        secondTaskId = b.id,
                        firstTitle = a.title,
                        secondTitle = b.title,
                        overlapMinutes = overlap
                    )
                }
            }
        }
        return conflicts
    }
}
