/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 * Contact / WhatsApp: +20 101 958 4594 | Email: yousefzaky25@outlook.com
 * Unauthorized copying, modification, or redistribution is strictly prohibited.
 */

package com.youssefreda.mihwar.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.youssefreda.mihwar.BuildConfig
import com.youssefreda.mihwar.data.MihwarRepository
import com.youssefreda.mihwar.data.local.TaskEntity
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

object AlarmScheduler {

    const val ACTION_ALARM_TRIGGER = "${BuildConfig.APPLICATION_ID}.ACTION_ALARM_TRIGGER"
    const val ACTION_MARK_DONE = "${BuildConfig.APPLICATION_ID}.ACTION_MARK_DONE"
    const val ACTION_SNOOZE_10M = "${BuildConfig.APPLICATION_ID}.ACTION_SNOOZE_10M"

    const val EXTRA_TASK_ID = "extra_task_id"
    const val EXTRA_TASK_TITLE = "extra_task_title"
    const val EXTRA_ISO_DATE = "extra_iso_date"

    fun scheduleAllUpcoming(
        context: Context,
        tasks: List<TaskEntity>,
        defaultLeadMinutes: Int,
        enabled: Boolean
    ) {
        if (!enabled) return
        val today = LocalDate.now()
        val nowMs = System.currentTimeMillis()
        tasks.forEach { task ->
            val startMin = task.startMinute ?: return@forEach
            if (!task.reminderEnabled || task.isArchived) return@forEach
            val lead = (task.reminderLeadMinutes ?: defaultLeadMinutes).coerceAtLeast(0)

            for (dayOffset in 0..6) {
                val date = today.plusDays(dayOffset.toLong())
                if (!MihwarRepository.appliesToDate(task, date)) continue
                val triggerTime = LocalDateTime.of(
                    date,
                    LocalTime.of((startMin / 60).coerceIn(0, 23), (startMin % 60).coerceIn(0, 59))
                ).minusMinutes(lead.toLong())
                val triggerMs = triggerTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                if (triggerMs > nowMs + 5_000L) {
                    scheduleExactOrFallback(context, task.id, task.title, date.toString(), triggerMs)
                    break
                }
            }
        }
    }

    fun scheduleExactOrFallback(
        context: Context,
        taskId: Long,
        title: String,
        isoDate: String,
        triggerAtMs: Long
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            action = ACTION_ALARM_TRIGGER
            putExtra(EXTRA_TASK_ID, taskId)
            putExtra(EXTRA_TASK_TITLE, title)
            putExtra(EXTRA_ISO_DATE, isoDate)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            taskId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        if (canExact) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
        }
    }

    fun cancelTaskAlarm(context: Context, taskId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            action = ACTION_ALARM_TRIGGER
        }
        val pi = PendingIntent.getBroadcast(
            context,
            taskId.toInt(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        alarmManager.cancel(pi)
    }
}
