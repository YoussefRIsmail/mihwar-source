/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 * Contact / WhatsApp: +20 101 958 4594 | Email: yousefzaky25@outlook.com
 * Unauthorized copying, modification, or redistribution is strictly prohibited.
 */

package com.youssefreda.mihwar.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.youssefreda.mihwar.BuildConfig
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

object UpdateDownloader {

    private const val UPDATES_SUBDIR = "updates"
    private const val APK_MIME = "application/vnd.android.package-archive"
    private const val PROGRESS_THROTTLE_MS = 100L

    suspend fun downloadAndVerifyApk(
        context: Context,
        info: UpdateInfo,
        requireChecksum: Boolean = !BuildConfig.DEBUG,
        onProgress: (DownloadState.Downloading) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        var outFile: File? = null
        try {
            val apkUrl = info.apkUrl
                ?: throw IllegalStateException("No verified APK download URL found in release.")
            require(UpdateChecker.isAllowedDownloadUrl(apkUrl)) {
                "Blocked untrusted APK download host."
            }

            if (requireChecksum && info.sha256.isNullOrBlank()) {
                throw SecurityException(
                    "Missing SHA-256 integrity hash for this release. Please download via browser."
                )
            }

            val baseCache = context.externalCacheDir ?: context.cacheDir
            val updatesDir = File(baseCache, UPDATES_SUBDIR).apply { mkdirs() }
            updatesDir.listFiles()?.forEach { it.delete() }
            outFile = File(updatesDir, "mihwar-${info.versionName}.apk")

            conn = (URL(apkUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 15_000
                readTimeout = 30_000
                setRequestProperty("User-Agent", "Mihwar-Android-Updater")
            }

            if (conn.responseCode !in 200..299) {
                throw IllegalStateException("Download failed (HTTP ${conn.responseCode})")
            }

            // Re-validate final redirected URL
            if (!UpdateChecker.isAllowedDownloadUrl(conn.url.toString())) {
                throw SecurityException("Blocked redirected APK host.")
            }

            val totalBytes = conn.contentLengthLong.takeIf { it > 0 } ?: info.apkSizeBytes
            var downloaded = 0L
            var lastEmitMs = 0L
            var lastPercent = -1
            val digest = MessageDigest.getInstance("SHA-256")
            val ctx = currentCoroutineContext()

            conn.inputStream.use { input ->
                FileOutputStream(outFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        ctx.ensureActive()
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        digest.update(buffer, 0, read)
                        downloaded += read

                        val pct = if (totalBytes > 0) {
                            ((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 100)
                        } else {
                            0
                        }
                        val now = System.currentTimeMillis()
                        if (pct != lastPercent && (now - lastEmitMs >= PROGRESS_THROTTLE_MS || pct == 100)) {
                            lastEmitMs = now
                            lastPercent = pct
                            onProgress(DownloadState.Downloading(pct, downloaded, totalBytes))
                        }
                    }
                    output.flush()
                }
            }

            if (outFile.length() == 0L) {
                outFile.delete()
                throw IllegalStateException("Downloaded APK is empty.")
            }

            val expectedSha = info.sha256
            if (!expectedSha.isNullOrBlank()) {
                val actual = digest.digest().joinToString("") { "%02x".format(it) }
                if (!actual.equals(expectedSha, ignoreCase = true)) {
                    outFile.delete()
                    throw SecurityException("APK SHA-256 integrity verification failed.")
                }
            } else if (requireChecksum) {
                outFile.delete()
                throw SecurityException("Missing SHA-256 integrity hash.")
            }

            Result.success(outFile)
        } catch (t: Throwable) {
            outFile?.takeIf { it.exists() }?.delete()
            Result.failure(t)
        } finally {
            conn?.disconnect()
        }
    }

    fun canRequestPackageInstalls(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun openInstallPermissionSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    fun launchInstaller(context: Context, apkFile: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, APK_MIME)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
    }
}
