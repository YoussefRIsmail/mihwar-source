/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 * Contact / WhatsApp: +20 101 958 4594 | Email: yousefzaky25@outlook.com
 * Unauthorized copying, modification, or redistribution is strictly prohibited.
 */

package com.youssefreda.mihwar.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.youssefreda.mihwar.MihwarApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != "android.intent.action.QUICKBOOT_POWERON" &&
            intent.action != Intent.ACTION_MY_PACKAGE_REPLACED
        ) return

        val pending = goAsync()
        val app = context.applicationContext as MihwarApp
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                val prefs = app.preferencesManager.preferencesFlow.first()
                val tasks = app.repository.getActiveTasksSync()
                AlarmScheduler.scheduleAllUpcoming(
                    context = context,
                    tasks = tasks,
                    defaultLeadMinutes = prefs.defaultReminderLeadMinutes,
                    enabled = prefs.notificationsEnabled
                )
            }
            pending.finish()
        }
    }
}
