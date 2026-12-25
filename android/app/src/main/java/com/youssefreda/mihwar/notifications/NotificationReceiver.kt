/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 * Contact / WhatsApp: +20 101 958 4594 | Email: yousefzaky25@outlook.com
 * Unauthorized copying, modification, or redistribution is strictly prohibited.
 */

package com.youssefreda.mihwar.notifications

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.youssefreda.mihwar.MainActivity
import com.youssefreda.mihwar.MihwarApp
import com.youssefreda.mihwar.R
import java.time.LocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getLongExtra(AlarmScheduler.EXTRA_TASK_ID, -1L)
        val title = intent.getStringExtra(AlarmScheduler.EXTRA_TASK_TITLE).orEmpty()
        val isoDate = intent.getStringExtra(AlarmScheduler.EXTRA_ISO_DATE) ?: LocalDate.now().toString()
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        when (intent.action) {
            AlarmScheduler.ACTION_MARK_DONE -> {
                if (taskId > 0) {
                    val pendingResult = goAsync()
                    val app = context.applicationContext as MihwarApp
                    CoroutineScope(Dispatchers.IO).launch {
                        runCatching {
                            app.repository.setTaskCompleted(taskId, LocalDate.parse(isoDate), true)
                        }
                        manager.cancel(taskId.toInt())
                        pendingResult.finish()
                    }
                }
            }
            AlarmScheduler.ACTION_SNOOZE_10M -> {
                manager.cancel(taskId.toInt())
                if (taskId > 0) {
                    AlarmScheduler.scheduleExactOrFallback(
                        context = context,
                        taskId = taskId,
                        title = title,
                        isoDate = isoDate,
                        triggerAtMs = System.currentTimeMillis() + 10 * 60_000L
                    )
                }
            }
            AlarmScheduler.ACTION_ALARM_TRIGGER -> {
                if (taskId <= 0 || title.isBlank()) return

                val openAppIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val contentPi = PendingIntent.getActivity(
                    context,
                    taskId.toInt(),
                    openAppIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val doneIntent = Intent(context, NotificationReceiver::class.java).apply {
                    action = AlarmScheduler.ACTION_MARK_DONE
                    putExtra(AlarmScheduler.EXTRA_TASK_ID, taskId)
                    putExtra(AlarmScheduler.EXTRA_TASK_TITLE, title)
                    putExtra(AlarmScheduler.EXTRA_ISO_DATE, isoDate)
                }
                val donePi = PendingIntent.getBroadcast(
                    context,
                    (taskId * 10 + 1).toInt(),
                    doneIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val snoozeIntent = Intent(context, NotificationReceiver::class.java).apply {
                    action = AlarmScheduler.ACTION_SNOOZE_10M
                    putExtra(AlarmScheduler.EXTRA_TASK_ID, taskId)
                    putExtra(AlarmScheduler.EXTRA_TASK_TITLE, title)
                    putExtra(AlarmScheduler.EXTRA_ISO_DATE, isoDate)
                }
                val snoozePi = PendingIntent.getBroadcast(
                    context,
                    (taskId * 10 + 2).toInt(),
                    snoozeIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val notification = NotificationCompat.Builder(context, MihwarApp.REMINDER_CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_stat_mihwar)
                    .setContentTitle(title)
                    .setContentText(context.getString(R.string.app_name))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true)
                    .setContentIntent(contentPi)
                    .addAction(0, context.getString(R.string.notification_action_done), donePi)
                    .addAction(0, context.getString(R.string.notification_action_snooze), snoozePi)
                    .build()

                manager.notify(taskId.toInt(), notification)
            }
        }
    }
}
