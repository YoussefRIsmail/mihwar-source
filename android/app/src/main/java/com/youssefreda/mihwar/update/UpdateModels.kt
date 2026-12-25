/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 * Contact / WhatsApp: +20 101 958 4594 | Email: yousefzaky25@outlook.com
 * Unauthorized copying, modification, or redistribution is strictly prohibited.
 */

package com.youssefreda.mihwar.update

data class UpdateInfo(
    val versionTag: String,
    val versionName: String,
    val changelog: String,
    val apkUrl: String?,
    val apkFileName: String?,
    val releasePageUrl: String,
    val apkSizeBytes: Long,
    val publishedAt: String,
    val sha256: String? = null,
    val isForceUpdate: Boolean = false
)

sealed interface UpdateCheckResult {
    data class UpdateAvailable(val info: UpdateInfo) : UpdateCheckResult
    data class UpToDate(val currentVersion: String) : UpdateCheckResult
    data object NoReleasesYet : UpdateCheckResult
    data class Error(val message: String) : UpdateCheckResult
}

sealed interface DownloadState {
    data object Idle : DownloadState
    data class Downloading(val progressPercent: Int, val downloadedBytes: Long, val totalBytes: Long) : DownloadState
    data object ReadyToInstall : DownloadState
    data object NeedsInstallPermission : DownloadState
    data class Failed(val message: String) : DownloadState
}
