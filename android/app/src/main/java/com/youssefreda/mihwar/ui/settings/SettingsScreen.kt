/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 * Contact / WhatsApp: +20 101 958 4594 | Email: yousefzaky25@outlook.com
 * Unauthorized copying, modification, or redistribution is strictly prohibited.
 */

package com.youssefreda.mihwar.ui.settings

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.youssefreda.mihwar.BuildConfig
import com.youssefreda.mihwar.domain.AppLanguage
import com.youssefreda.mihwar.domain.ThemeMode
import com.youssefreda.mihwar.ui.MihwarViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    viewModel: MihwarViewModel,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit
) {
    val context = LocalContext.current
    val prefs by viewModel.prefs.collectAsState()
    val updateState by viewModel.updateUiState.collectAsState()
    val isArabic = prefs.language == AppLanguage.AR

    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showLicenseDialog by remember { mutableStateOf(false) }
    var wipeStep by remember { mutableStateOf(0) }

    val lastCheckedText = remember(prefs.lastUpdateCheckMs, isArabic) {
        if (prefs.lastUpdateCheckMs == 0L) {
            if (isArabic) "لم يتم التحقق بعد" else "Never checked"
        } else {
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.ENGLISH)
            sdf.format(Date(prefs.lastUpdateCheckMs))
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = if (isArabic) "الإعدادات والملكية" else "Settings & Ownership",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        // Appearance & Language
        item {
            SettingsCard(title = if (isArabic) "المظهر واللغة" else "Appearance & Language") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = prefs.themeMode == mode,
                            onClick = { viewModel.setThemeMode(mode) },
                            label = { Text(if (isArabic) mode.labelAr else mode.labelEn) }
                        )
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = prefs.language == lang,
                            onClick = { viewModel.setLanguage(lang) },
                            label = { Text(if (isArabic) lang.labelAr else lang.labelEn) }
                        )
                    }
                }
                Text(
                    text = if (isArabic) "بداية الأسبوع" else "Week starts on",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        6 to (if (isArabic) "السبت" else "Saturday"),
                        7 to (if (isArabic) "الأحد" else "Sunday"),
                        1 to (if (isArabic) "الإثنين" else "Monday")
                    ).forEach { (iso, label) ->
                        FilterChip(
                            selected = prefs.weekStartDayIso == iso,
                            onClick = { viewModel.setWeekStartDay(iso) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }

        // Hijri Date
        item {
            SettingsCard(title = if (isArabic) "التاريخ الهجري" else "Hijri Date") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (isArabic) "إظهار التاريخ الهجري" else "Show Hijri Date")
                    Switch(
                        checked = prefs.showHijriDate,
                        onCheckedChange = { viewModel.setShowHijri(it) }
                    )
                }
                if (prefs.showHijriDate) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (-2..2).forEach { offset ->
                            FilterChip(
                                selected = prefs.hijriOffsetDays == offset,
                                onClick = { viewModel.setHijriOffset(offset) },
                                label = { Text(if (offset > 0) "+$offset" else "$offset") }
                            )
                        }
                    }
                }
            }
        }

        // Notifications
        item {
            SettingsCard(title = if (isArabic) "التنبيهات" else "Notifications") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (isArabic) "تفعيل التنبيهات المحلية" else "Enable local reminders")
                    Switch(
                        checked = prefs.notificationsEnabled,
                        onCheckedChange = { viewModel.setNotificationsEnabled(it) }
                    )
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0, 5, 10, 15, 30).forEach { lead ->
                        FilterChip(
                            selected = prefs.defaultReminderLeadMinutes == lead,
                            onClick = { viewModel.setDefaultReminderLead(lead) },
                            label = {
                                Text(
                                    if (lead == 0) (if (isArabic) "عند البدء" else "At start")
                                    else (if (isArabic) "قبل $lead د" else "${lead}m before")
                                )
                            }
                        )
                    }
                }
                OutlinedButton(
                    onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                            )
                        }
                    },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.BatteryAlert, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(if (isArabic) "تحسين عمل التنبيهات بالخلفية" else "Battery Optimization Settings")
                }
            }
        }

        // Backup & Data
        item {
            SettingsCard(title = if (isArabic) "النسخ الاحتياطي والبيانات" else "Backup & Data") {
                Text(
                    text = if (isArabic) {
                        "تُحفظ جميع بياناتك محلياً على جهازك فقط بصيغة JSON (schemaVersion: 1)."
                    } else {
                        "All data stays 100% local on your device (JSON schemaVersion: 1)."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onExportBackup,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(if (isArabic) "تصدير" else "Export")
                    }
                    OutlinedButton(
                        onClick = onImportBackup,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(if (isArabic) "استيراد" else "Import")
                    }
                }
                TextButton(
                    onClick = { wipeStep = 1 },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(if (isArabic) "حذف جميع البيانات المحلية" else "Wipe all local data")
                }
            }
        }

        // App Updates
        item {
            SettingsCard(title = if (isArabic) "التحديثات" else "App Updates") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (isArabic) "التحقق التلقائي من التحديثات" else "Auto-check for updates (24h)")
                    Switch(
                        checked = prefs.autoCheckUpdates,
                        onCheckedChange = { viewModel.setAutoCheckUpdates(it) }
                    )
                }
                Text(
                    text = if (isArabic) "آخر تحقق: $lastCheckedText" else "Last checked: $lastCheckedText",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val statusMsg = if (isArabic) updateState.statusMessageAr else updateState.statusMessageEn
                if (!statusMsg.isNullOrBlank()) {
                    Text(
                        text = statusMsg,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
                Button(
                    onClick = { viewModel.checkUpdatesManually() },
                    enabled = !updateState.isChecking,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    if (updateState.isChecking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(Icons.Rounded.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.size(8.dp))
                    Text(if (isArabic) "التحقق الآن" else "Check for Updates Now")
                }
            }
        }

        // Mandatory In-App Ownership & Contact Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (isArabic) "حول التطبيق وحقوق الملكية" else "About & Ownership",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "مِحْوَر | Mihwar — v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "جميع الحقوق محفوظة © 2026 — المطور: ${BuildConfig.DEVELOPER_NAME}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = if (isArabic) {
                            "هذا التطبيق بملكية فكرية حصرية للمطور. يُمنع إعادة نشر الكود المصدري أو استنساخ الهوية أو التوزيع التجاري دون إذن خطي مسبق."
                        } else {
                            "This application is the exclusive intellectual property of the developer. Unauthorized copying, republishing, cloning, or commercial redistribution is strictly prohibited without prior written permission."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_DIAL, Uri.parse("tel:${BuildConfig.DEVELOPER_PHONE}"))
                                    )
                                }
                            },
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(if (isArabic) "اتصال هاتفي" else "Call")
                        }

                        Button(
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/201019584594"))
                                    )
                                }
                            },
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(if (isArabic) "تواصل واتساب" else "WhatsApp")
                        }

                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(
                                            Intent.ACTION_SENDTO,
                                            Uri.parse("mailto:${BuildConfig.DEVELOPER_EMAIL}?subject=Mihwar%20App%20Support")
                                        )
                                    )
                                }
                            },
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(if (isArabic) "بريد إلكتروني" else "Email")
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TextButton(onClick = { showPrivacyDialog = true }) {
                            Text(if (isArabic) "سياسة الخصوصية" else "Privacy Policy")
                        }
                        TextButton(onClick = { showLicenseDialog = true }) {
                            Text(if (isArabic) "عرض الترخيص" else "License Notice")
                        }
                    }

                    Text(
                        text = "Build: ${BuildConfig.BUILD_DATE} • ${BuildConfig.DEVELOPER_PHONE_LOCAL} • ${BuildConfig.DEVELOPER_EMAIL}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text(if (isArabic) "سياسة الخصوصية" else "Privacy Policy") },
            text = {
                Text(
                    if (isArabic) {
                        "تطبيق مِحْوَر يعمل محلياً بالكامل بدون إعلانات أو تتبع أو خوادم تحليلات. جميع مهامك وتأملاتك وأهدافك محفوظة على جهازك فقط. الاتصال بالإنترنت يُستخدم فقط عند التحقق من وجود تحديثات للتطبيق."
                    } else {
                        "Mihwar operates completely offline with zero ads, zero tracking, and zero analytics servers. All tasks, reflections, and goals stay strictly on your device. Internet access is used solely to check for app updates."
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text(if (isArabic) "حسناً" else "OK")
                }
            }
        )
    }

    if (showLicenseDialog) {
        AlertDialog(
            onDismissRequest = { showLicenseDialog = false },
            title = { Text(if (isArabic) "إشعار الترخيص" else "License Notice") },
            text = {
                Text(
                    "Proprietary — All Rights Reserved © 2026 Eng. Youssef Reda.\n\n" +
                        "Contact: ${BuildConfig.DEVELOPER_PHONE} | ${BuildConfig.DEVELOPER_EMAIL}\n\n" +
                        "Unauthorized copying, modification, sublicensing, or redistribution is strictly prohibited."
                )
            },
            confirmButton = {
                TextButton(onClick = { showLicenseDialog = false }) {
                    Text(if (isArabic) "إغلاق" else "Close")
                }
            }
        )
    }

    if (wipeStep == 1) {
        AlertDialog(
            onDismissRequest = { wipeStep = 0 },
            title = { Text(if (isArabic) "تأكيد حذف البيانات" else "Confirm Data Wipe") },
            text = {
                Text(
                    if (isArabic) "هل تريد حقاً حذف جميع المهام والأهداف والتأملات المحلية؟"
                    else "Do you really want to wipe all local tasks, goals, and reflections?"
                )
            },
            confirmButton = {
                Button(
                    onClick = { wipeStep = 2 },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text(if (isArabic) "متابعة" else "Continue") }
            },
            dismissButton = {
                TextButton(onClick = { wipeStep = 0 }) {
                    Text(if (isArabic) "إلغاء" else "Cancel")
                }
            }
        )
    } else if (wipeStep == 2) {
        AlertDialog(
            onDismissRequest = { wipeStep = 0 },
            title = { Text(if (isArabic) "التأكيد النهائي" else "Final Confirmation") },
            text = {
                Text(
                    if (isArabic) "لا يمكن التراجع عن هذه العملية. تأكد من تصدير نسخة احتياطية أولاً."
                    else "This action cannot be undone. Make sure you exported a backup first."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.wipeAllData()
                        wipeStep = 0
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text(if (isArabic) "حذف نهائي" else "Wipe Permanently") }
            },
            dismissButton = {
                TextButton(onClick = { wipeStep = 0 }) {
                    Text(if (isArabic) "إلغاء" else "Cancel")
                }
            }
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            content()
        }
    }
}
