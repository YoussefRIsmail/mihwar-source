/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 * Contact / WhatsApp: +20 101 958 4594 | Email: yousefzaky25@outlook.com
 * Unauthorized copying, modification, or redistribution is strictly prohibited.
 */

package com.youssefreda.mihwar.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.youssefreda.mihwar.domain.AppLanguage
import com.youssefreda.mihwar.domain.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "mihwar_prefs")

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.AR,
    /** ISO day of week: 6 = Saturday (default), 7 = Sunday, 1 = Monday */
    val weekStartDayIso: Int = 6,
    val showHijriDate: Boolean = true,
    val hijriOffsetDays: Int = 0,
    val notificationsEnabled: Boolean = true,
    val defaultReminderLeadMinutes: Int = 10,
    val quietHoursStartMinute: Int = 23 * 60,
    val quietHoursEndMinute: Int = 5 * 60,
    val autoCheckUpdates: Boolean = true,
    val includeBetaUpdates: Boolean = false,
    val lastUpdateCheckMs: Long = 0L,
    val skippedVersion: String = ""
)

class PreferencesManager(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val WEEK_START_ISO = intPreferencesKey("week_start_iso")
        val SHOW_HIJRI = booleanPreferencesKey("show_hijri")
        val HIJRI_OFFSET = intPreferencesKey("hijri_offset")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val REMINDER_LEAD = intPreferencesKey("reminder_lead")
        val QUIET_START = intPreferencesKey("quiet_start")
        val QUIET_END = intPreferencesKey("quiet_end")
        val AUTO_CHECK_UPDATES = booleanPreferencesKey("auto_check_updates")
        val INCLUDE_BETA = booleanPreferencesKey("include_beta")
        val LAST_UPDATE_CHECK_MS = longPreferencesKey("last_update_check_ms")
        val SKIPPED_VERSION = stringPreferencesKey("skipped_version")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            themeMode = prefs[Keys.THEME_MODE]?.let {
                runCatching { ThemeMode.valueOf(it) }.getOrNull()
            } ?: ThemeMode.SYSTEM,
            language = prefs[Keys.LANGUAGE]?.let {
                runCatching { AppLanguage.valueOf(it) }.getOrNull()
            } ?: AppLanguage.AR,
            weekStartDayIso = prefs[Keys.WEEK_START_ISO] ?: 6,
            showHijriDate = prefs[Keys.SHOW_HIJRI] ?: true,
            hijriOffsetDays = (prefs[Keys.HIJRI_OFFSET] ?: 0).coerceIn(-2, 2),
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            defaultReminderLeadMinutes = prefs[Keys.REMINDER_LEAD] ?: 10,
            quietHoursStartMinute = prefs[Keys.QUIET_START] ?: (23 * 60),
            quietHoursEndMinute = prefs[Keys.QUIET_END] ?: (5 * 60),
            autoCheckUpdates = prefs[Keys.AUTO_CHECK_UPDATES] ?: true,
            includeBetaUpdates = prefs[Keys.INCLUDE_BETA] ?: false,
            lastUpdateCheckMs = prefs[Keys.LAST_UPDATE_CHECK_MS] ?: 0L,
            skippedVersion = prefs[Keys.SKIPPED_VERSION] ?: ""
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setWeekStartDay(isoDay: Int) {
        context.dataStore.edit { it[Keys.WEEK_START_ISO] = isoDay }
    }

    suspend fun setShowHijri(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_HIJRI] = show }
    }

    suspend fun setHijriOffset(offset: Int) {
        context.dataStore.edit { it[Keys.HIJRI_OFFSET] = offset.coerceIn(-2, 2) }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setDefaultReminderLead(minutes: Int) {
        context.dataStore.edit { it[Keys.REMINDER_LEAD] = minutes }
    }

    suspend fun setAutoCheckUpdates(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_CHECK_UPDATES] = enabled }
    }

    suspend fun setIncludeBetaUpdates(include: Boolean) {
        context.dataStore.edit { it[Keys.INCLUDE_BETA] = include }
    }

    suspend fun setLastUpdateCheckMs(timestampMs: Long) {
        context.dataStore.edit { it[Keys.LAST_UPDATE_CHECK_MS] = timestampMs }
    }

    suspend fun setSkippedVersion(version: String) {
        context.dataStore.edit { it[Keys.SKIPPED_VERSION] = version }
    }
}
