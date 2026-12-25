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
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull

object UpdateChecker {

    private val json = Json { ignoreUnknownKeys = true }

    private const val ALLOWED_GITHUB_HOST = "github.com"
    private const val ALLOWED_GITHUB_PATH = "/YoussefRIsmail/mihwar-releases/"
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

    /**
     * Deterministically selects the best APK asset from a release.
     * Excludes debug/unsigned APKs when selecting a release artifact.
     */
    fun selectBestApkAsset(assets: List<JsonObject>, isReleaseBuild: Boolean = !BuildConfig.DEBUG): JsonObject? {
        val apkAssets = assets.filter { asset ->
            asset["name"]?.jsonPrimitive?.content?.endsWith(".apk", ignoreCase = true) == true
        }
        if (apkAssets.isEmpty()) return null

        val candidates = if (isReleaseBuild) {
            apkAssets.filterNot { asset ->
                val name = asset["name"]?.jsonPrimitive?.content.orEmpty().lowercase()
                name.contains("debug") || name.contains("unsigned")
            }
        } else {
            apkAssets
        }

        if (candidates.isEmpty()) return null

        return candidates.firstOrNull {
            val name = it["name"]?.jsonPrimitive?.content.orEmpty().lowercase()
            name.contains("release")
        } ?: candidates.firstOrNull {
            val name = it["name"]?.jsonPrimitive?.content.orEmpty().lowercase()
            name.contains("universal")
        } ?: candidates.first()
    }

    fun parseSha256ForAsset(checksumsContent: String, apkFileName: String?): String? {
        val lineRegex = Regex("^([a-fA-F0-9]{64})\\s+\\*?(.+)$")
        val lines = checksumsContent.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }
        var firstHash: String? = null
        for (line in lines) {
            val match = lineRegex.find(line) ?: continue
            val hash = match.groupValues[1].lowercase()
            val file = match.groupValues[2].trim().substringAfterLast("/")
            if (firstHash == null) firstHash = hash
            if (apkFileName != null && file.equals(apkFileName, ignoreCase = true)) {
                return hash
            }
        }
        return if (apkFileName == null) firstHash else null
    }

    private fun fetchText(urlString: String, acceptHeader: String): Pair<Int, String> {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = true
                connectTimeout = 8_000
                readTimeout = 10_000
                setRequestProperty("Accept", acceptHeader)
                setRequestProperty("User-Agent", "Mihwar-Android/${BuildConfig.VERSION_NAME}")
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            code to body
        } finally {
            conn?.disconnect()
        }
    }

    private fun pickTargetRelease(rawBody: String, includeBeta: Boolean): JsonObject? {
        return if (includeBeta) {
            val arr = json.parseToJsonElement(rawBody).jsonArray
            arr.mapNotNull { runCatching { it.jsonObject }.getOrNull() }
                .filterNot { it["draft"]?.jsonPrimitive?.booleanOrNull ?: false }
                .maxByOrNull { obj ->
                    val tag = obj["tag_name"]?.jsonPrimitive?.content.orEmpty()
                    SemVerParser.parse(tag) ?: SemVer(0, 0, 0)
                }
        } else {
            val obj = json.parseToJsonElement(rawBody).jsonObject
            val isDraft = obj["draft"]?.jsonPrimitive?.booleanOrNull ?: false
            val isPrerelease = obj["prerelease"]?.jsonPrimitive?.booleanOrNull ?: false
            if (isDraft || isPrerelease) null else obj
        }
    }

    suspend fun checkForUpdates(
        currentVersion: String = BuildConfig.VERSION_NAME,
        includeBeta: Boolean = false
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        runCatching {
            val endpoint = if (includeBeta) BuildConfig.UPDATES_LIST_API_URL else BuildConfig.UPDATES_API_URL
            val (code, bodyText) = fetchText(endpoint, "application/vnd.github+json")

            if (code == 404) {
                return@withContext UpdateCheckResult.NoReleasesYet
            }
            if (code !in 200..299) {
                return@withContext UpdateCheckResult.Error("HTTP $code")
            }

            val obj = pickTargetRelease(bodyText, includeBeta)
                ?: return@withContext UpdateCheckResult.NoReleasesYet

            val tagName = obj["tag_name"]?.jsonPrimitive?.content.orEmpty()
            val cleanVersion = tagName.removePrefix("v").removePrefix("V")
            if (!SemVerParser.isNewer(cleanVersion, currentVersion)) {
                return@withContext UpdateCheckResult.UpToDate(currentVersion)
            }

            val releaseBody = obj["body"]?.jsonPrimitive?.content.orEmpty()
            val htmlUrl = obj["html_url"]?.jsonPrimitive?.content ?: BuildConfig.RELEASES_PAGE_URL
            val publishedAt = obj["published_at"]?.jsonPrimitive?.content.orEmpty().take(10)
            val isForce = releaseBody.contains("[REQUIRED]", ignoreCase = true)

            val assets = obj["assets"]?.jsonArray
                .orEmpty()
                .mapNotNull { runCatching { it.jsonObject }.getOrNull() }

            val apkAsset = selectBestApkAsset(assets)
            val apkFileName = apkAsset?.get("name")?.jsonPrimitive?.content
            val rawApkUrl = apkAsset?.get("browser_download_url")?.jsonPrimitive?.content
            val safeApkUrl = rawApkUrl?.takeIf { isAllowedDownloadUrl(it) }
            val apkSize = apkAsset?.get("size")?.jsonPrimitive?.longOrNull ?: 0L

            // 1) Try parsing SHA256 directly from release body
            val shaRegex = Regex("SHA256[:\\s]+([a-fA-F0-9]{64})")
            var parsedSha = shaRegex.find(releaseBody)?.groupValues?.getOrNull(1)?.lowercase()

            // 2) Fallback: fetch SHA256SUMS.txt asset from the same verified release
            if (parsedSha == null) {
                val sumsAsset = assets.firstOrNull {
                    it["name"]?.jsonPrimitive?.content.equals("SHA256SUMS.txt", ignoreCase = true)
                }
                val sumsUrl = sumsAsset?.get("browser_download_url")?.jsonPrimitive?.content
                if (sumsUrl != null && isAllowedDownloadUrl(sumsUrl)) {
                    runCatching {
                        val (sCode, sBody) = fetchText(sumsUrl, "text/plain")
                        if (sCode in 200..299) {
                            parsedSha = parseSha256ForAsset(sBody, apkFileName)
                        }
                    }
                }
            }

            UpdateCheckResult.UpdateAvailable(
                UpdateInfo(
                    versionTag = tagName,
                    versionName = cleanVersion,
                    changelog = releaseBody.replace("[REQUIRED]", "", ignoreCase = true).trim(),
                    apkUrl = safeApkUrl,
                    apkFileName = apkFileName,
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
