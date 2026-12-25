/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 * Contact / WhatsApp: +20 101 958 4594 | Email: yousefzaky25@outlook.com
 * Unauthorized copying, modification, or redistribution is strictly prohibited.
 */

package com.youssefreda.mihwar.update

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.youssefreda.mihwar.BuildConfig

@Composable
fun UpdateDialog(
    info: UpdateInfo,
    downloadState: DownloadState,
    isArabic: Boolean,
    onUpdateNow: () -> Unit,
    onOpenPermissionSettings: () -> Unit,
    onLater: () -> Unit,
    onSkipVersion: () -> Unit
) {
    val context = LocalContext.current
    val sizeMb = if (info.apkSizeBytes > 0) {
        String.format("%.1f MB", info.apkSizeBytes / (1024f * 1024f))
    } else null

    AlertDialog(
        onDismissRequest = {
            if (!info.isForceUpdate && downloadState !is DownloadState.Downloading) {
                onLater()
            }
        },
        properties = DialogProperties(
            dismissOnBackPress = !info.isForceUpdate,
            dismissOnClickOutside = !info.isForceUpdate
        ),
        title = {
            Text(
                text = if (isArabic) {
                    "يتوفر تحديث جديد لتطبيق مِحْوَر! (${info.versionTag})"
                } else {
                    "New Mihwar Update Available (${info.versionTag})"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isArabic) {
                        "الإصدار الحالي: v${BuildConfig.VERSION_NAME} ← الجديد: v${info.versionName}"
                    } else {
                        "Current: v${BuildConfig.VERSION_NAME} → New: v${info.versionName}"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                if (sizeMb != null || info.publishedAt.isNotBlank()) {
                    Text(
                        text = listOfNotNull(
                            sizeMb?.let { if (isArabic) "الحجم: $it" else "Size: $it" },
                            info.publishedAt.takeIf { it.isNotBlank() }?.let {
                                if (isArabic) "التاريخ: $it" else "Released: $it"
                            }
                        ).joinToString(" • "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (info.isForceUpdate) {
                    Text(
                        text = if (isArabic) {
                            "هذا التحديث ضروري للاستمرار بأمان والحفاظ على بياناتك."
                        } else {
                            "This update is required to keep your app and data safe."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (info.changelog.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isArabic) "ما الجديد في هذا التحديث:" else "What's new:",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = info.changelog,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                when (downloadState) {
                    is DownloadState.Downloading -> {
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { downloadState.progressPercent / 100f },
                            modifier = Modifier.fillMaxWidth()
                        )
                        val dlMb = String.format("%.1f MB", downloadState.downloadedBytes / (1024f * 1024f))
                        Text(
                            text = if (isArabic) {
                                "جاري التنزيل: ${downloadState.progressPercent}% ($dlMb)"
                            } else {
                                "Downloading: ${downloadState.progressPercent}% ($dlMb)"
                            },
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    is DownloadState.NeedsInstallPermission -> {
                        Text(
                            text = if (isArabic) {
                                "يرجى السماح بتثبيت التطبيقات من هذا المصدر ثم الضغط مرة أخرى."
                            } else {
                                "Please allow installing apps from this source, then tap again."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                        OutlinedButton(onClick = onOpenPermissionSettings) {
                            Text(if (isArabic) "فتح إعدادات السماح" else "Open Install Settings")
                        }
                    }
                    is DownloadState.Failed -> {
                        Text(
                            text = if (isArabic) {
                                "تعذّر التنزيل داخل التطبيق: ${downloadState.message}"
                            } else {
                                "In-app download failed: ${downloadState.message}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                        OutlinedButton(onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(info.releasePageUrl))
                                )
                            }
                        }) {
                            Text(
                                if (isArabic) "فتح صفحة التنزيل في المتصفح" else "Open Release Page"
                            )
                        }
                    }
                    else -> Unit
                }
            }
        },
        confirmButton = {
            if (downloadState !is DownloadState.Downloading) {
                Button(onClick = onUpdateNow) {
                    Text(if (isArabic) "تحديث الآن" else "Update Now")
                }
            }
        },
        dismissButton = {
            if (!info.isForceUpdate && downloadState !is DownloadState.Downloading) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = onSkipVersion) {
                        Text(if (isArabic) "تخطي" else "Skip")
                    }
                    TextButton(onClick = onLater) {
                        Text(if (isArabic) "لاحقاً" else "Later")
                    }
                }
            }
        }
    )
}
