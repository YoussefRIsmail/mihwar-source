/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 * Contact / WhatsApp: +20 101 958 4594 | Email: yousefzaky25@outlook.com
 * Unauthorized copying, modification, or redistribution is strictly prohibited.
 */

package com.youssefreda.mihwar.update

import com.youssefreda.mihwar.BuildConfig
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull

object UpdateChecker {

    private val json = Json { ignoreUnknownKeys = true }

    private const val ALLOWED_GITHUB_HOST = "github.com"
    private const val ALLOWED_GITHUB_PATH = "/YoussefRIsmail/"
    private const val ALLOWED_OBJECTS_HOST = "objects.githubusercontent.com"

    fun isAllowedDownloadUrl(urlString: String): Boolean {
        return runCatching {
            val url = URL(urlString)
            if (url.protocol.lowercase() != "https") return false
            val host = url.host.lowercase()
            when (host) {
                ALLOWED_GITHUB_HOST -> url.path.startsWith(ALLOWED_GITHUB_PATH)
                ALLOWED_OBJECTS_HOST -> true
                else -> false
            }
        }.getOrDefault(false)
    }

    suspend fun checkForUpdates(
        apiUrl: String = BuildConfig.UPDATES_API_URL,
        currentVersion: String = BuildConfig.VERSION_NAME,
        includeBeta: Boolean = false
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL(apiUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8_000
                readTimeout = 8_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Mihwar-Android/${currentVersion}")
            }

            val code = conn.responseCode
            if (code == 404) {
                return@withContext UpdateCheckResult.UpToDate(currentVersion)
            }
            if (code !in 200..299) {
                return@withContext UpdateCheckResult.Error("HTTP $code")
            }

            val bodyText = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()

            val obj = json.parseToJsonElement(bodyText).jsonObject
            val isDraft = obj["draft"]?.jsonPrimitive?.booleanOrNull ?: false
            val isPrerelease = obj["prerelease"]?.jsonPrimitive?.booleanOrNull ?: false
            if (isDraft || (isPrerelease && !includeBeta)) {
                return@withContext UpdateCheckResult.UpToDate(currentVersion)
            }

            val tagName = obj["tag_name"]?.jsonPrimitive?.content.orEmpty()
            val cleanVersion = tagName.removePrefix("v").removePrefix("V")
            if (!SemVerParser.isNewer(cleanVersion, currentVersion)) {
                return@withContext UpdateCheckResult.UpToDate(currentVersion)
            }

            val releaseBody = obj["body"]?.jsonPrimitive?.content.orEmpty()
            val htmlUrl = obj["html_url"]?.jsonPrimitive?.content ?: BuildConfig.RELEASES_PAGE_URL
            val publishedAt = obj["published_at"]?.jsonPrimitive?.content.orEmpty().take(10)
            val isForce = releaseBody.contains("[REQUIRED]", ignoreCase = true)

            val assets = obj["assets"]?.jsonArray.orEmpty()
            val apkAsset = assets
                .mapNotNull { runCatching { it.jsonObject }.getOrNull() }
                .firstOrNull { asset ->
                    asset["name"]?.jsonPrimitive?.content?.endsWith(".apk", ignoreCase = true) == true
                }

            val rawApkUrl = apkAsset?.get("browser_download_url")?.jsonPrimitive?.content
            val safeApkUrl = rawApkUrl?.takeIf { isAllowedDownloadUrl(it) }
            val apkSize = apkAsset?.get("size")?.jsonPrimitive?.longOrNull ?: 0L

            val shaRegex = Regex("SHA256[:\\s]+([a-fA-F0-9]{64})")
            val parsedSha = shaRegex.find(releaseBody)?.groupValues?.getOrNull(1)?.lowercase()

            UpdateCheckResult.UpdateAvailable(
                UpdateInfo(
                    versionTag = tagName,
                    versionName = cleanVersion,
                    changelog = releaseBody.replace("[REQUIRED]", "", ignoreCase = true).trim(),
                    apkUrl = safeApkUrl,
                    releasePageUrl = htmlUrl,
                    apkSizeBytes = apkSize,
                    publishedAt = publishedAt,
                    sha256 = parsedSha,
                    isForceUpdate = isForce
                )
            )
        }.getOrElse { err ->
            UpdateCheckResult.Error(err.localizedMessage ?: "Network error")
        }
    }
}
