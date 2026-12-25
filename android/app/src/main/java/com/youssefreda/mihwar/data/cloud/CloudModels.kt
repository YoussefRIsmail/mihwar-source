/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 * Contact / WhatsApp: +20 101 958 4594 | Email: yousefzaky25@outlook.com
 * Unauthorized copying, modification, or redistribution is strictly prohibited.
 */

package com.youssefreda.mihwar.data.cloud

import com.youssefreda.mihwar.BuildConfig

data class CloudUser(
    val uid: String,
    val email: String,
    val isEmailVerified: Boolean,
    val displayName: String? = null
) {
    val isOwner: Boolean
        get() = isEmailVerified && email.equals(BuildConfig.OWNER_EMAIL, ignoreCase = true)
}

data class RecentUserEntry(
    val uid: String,
    val email: String,
    val appVersion: String,
    val deviceLang: String,
    val lastSeenAtMs: Long
)

data class OwnerStats(
    val totalUsers: Long,
    val recentUsers: List<RecentUserEntry> = emptyList()
)

sealed interface SyncState {
    data object Idle : SyncState
    data object Syncing : SyncState
    data class Success(val syncedAtMs: Long) : SyncState
    data class Error(val message: String) : SyncState
}
