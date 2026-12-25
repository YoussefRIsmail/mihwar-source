/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 * Contact / WhatsApp: +20 101 958 4594 | Email: yousefzaky25@outlook.com
 * Unauthorized copying, modification, or redistribution is strictly prohibited.
 */

package com.youssefreda.mihwar.data.cloud

import android.content.Context
import android.content.IntentSender
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

sealed interface DriveAuthResult {
    data class Authorized(val accessToken: String) : DriveAuthResult
    data class NeedsConsent(val pendingIntentSender: IntentSender) : DriveAuthResult
    data class Failed(val message: String) : DriveAuthResult
}

/**
 * Zero-cost cross-device sync using the user's own hidden Google Drive `appDataFolder`.
 * Developer storage cost: $0 forever regardless of user count.
 */
object DriveAppDataSyncManager {

    private const val DRIVE_APPDATA_SCOPE = "https://www.googleapis.com/auth/drive.appdata"
    private const val BACKUP_FILENAME = "mihwar_backup_v1.json"
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun authorizeDriveAppData(context: Context): DriveAuthResult = withContext(Dispatchers.IO) {
        runCatching {
            val request = AuthorizationRequest.builder()
                .setRequestedScopes(listOf(Scope(DRIVE_APPDATA_SCOPE)))
                .build()
            val result = Identity.getAuthorizationClient(context)
                .authorize(request)
                .await()

            if (result.hasResolution()) {
                val pendingIntent = result.pendingIntent
                if (pendingIntent != null) {
                    DriveAuthResult.NeedsConsent(pendingIntent.intentSender)
                } else {
                    DriveAuthResult.Failed("Authorization requires user consent.")
                }
            } else {
                val token = result.accessToken
                if (!token.isNullOrBlank()) {
                    DriveAuthResult.Authorized(token)
                } else {
                    DriveAuthResult.Failed("Empty Drive access token.")
                }
            }
        }.getOrElse { err ->
            DriveAuthResult.Failed(err.localizedMessage ?: "Drive authorization failed.")
        }
    }

    suspend fun findBackupFileId(accessToken: String): Result<String?> = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            val url = URL(
                "https://www.googleapis.com/drive/v3/files?spaces=appDataFolder" +
                    "&q=name%3D'$BACKUP_FILENAME'&fields=files(id,name,modifiedTime)&pageSize=1"
            )
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Authorization", "Bearer $accessToken")
            }
            val code = conn.responseCode
            val body = (if (code in 200..299) conn.inputStream else conn.errorStream)
                ?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                return@withContext Result.failure(IllegalStateException("Drive list failed (HTTP $code)"))
            }
            val files = json.parseToJsonElement(body).jsonObject["files"]?.jsonArray.orEmpty()
            val fileId = files.firstOrNull()?.jsonObject?.get("id")?.jsonPrimitive?.content
            Result.success(fileId)
        } catch (t: Throwable) {
            Result.failure(t)
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun uploadBackup(accessToken: String, payloadJson: String): Result<Long> =
        withContext(Dispatchers.IO) {
            val existingId = findBackupFileId(accessToken).getOrNull()
            var conn: HttpURLConnection? = null
            try {
                val boundary = "mihwar_boundary_${System.currentTimeMillis()}"
                val url = if (existingId != null) {
                    URL("https://www.googleapis.com/upload/drive/v3/files/$existingId?uploadType=multipart")
                } else {
                    URL("https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart")
                }
                val metadata = if (existingId != null) {
                    """{"name":"$BACKUP_FILENAME"}"""
                } else {
                    """{"name":"$BACKUP_FILENAME","parents":["appDataFolder"]}"""
                }
                val body = buildString {
                    append("--$boundary\r\n")
                    append("Content-Type: application/json; charset=UTF-8\r\n\r\n")
                    append(metadata)
                    append("\r\n--$boundary\r\n")
                    append("Content-Type: application/json; charset=UTF-8\r\n\r\n")
                    append(payloadJson)
                    append("\r\n--$boundary--\r\n")
                }.toByteArray(Charsets.UTF_8)

                conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = if (existingId != null) "PATCH" else "POST"
                    doOutput = true
                    connectTimeout = 15_000
                    readTimeout = 20_000
                    setRequestProperty("Authorization", "Bearer $accessToken")
                    setRequestProperty("Content-Type", "multipart/related; boundary=$boundary")
                }
                conn.outputStream.use { it.write(body) }
                val code = conn.responseCode
                if (code !in 200..299) {
                    return@withContext Result.failure(IllegalStateException("Drive upload failed (HTTP $code)"))
                }
                Result.success(System.currentTimeMillis())
            } catch (t: Throwable) {
                Result.failure(t)
            } finally {
                conn?.disconnect()
            }
        }

    suspend fun downloadBackup(accessToken: String): Result<String?> = withContext(Dispatchers.IO) {
        val fileId = findBackupFileId(accessToken).getOrElse { return@withContext Result.failure(it) }
            ?: return@withContext Result.success(null)
        var conn: HttpURLConnection? = null
        try {
            val url = URL("https://www.googleapis.com/drive/v3/files/$fileId?alt=media")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 15_000
                readTimeout = 20_000
                setRequestProperty("Authorization", "Bearer $accessToken")
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                return@withContext Result.failure(IllegalStateException("Drive download failed (HTTP $code)"))
            }
            val content = conn.inputStream.bufferedReader().use { it.readText() }
            Result.success(content)
        } catch (t: Throwable) {
            Result.failure(t)
        } finally {
            conn?.disconnect()
        }
    }
}
