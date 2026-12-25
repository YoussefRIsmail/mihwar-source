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
import com.youssefreda.mihwar.domain.AppTheme
import com.youssefreda.mihwar.domain.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "mihwar_prefs")

data class FeatureModules(
    val big3Enabled: Boolean = true,
    val timeBlockingEnabled: Boolean = true,
    val hijriCalendarEnabled: Boolean = true,
    val habitsStreaksEnabled: Boolean = true,
    val lifeCategoriesEnabled: Boolean = true,
    val smartCarryoverEnabled: Boolean = false,
    val focusTimerEnabled: Boolean = false,
    val brainDumpEnabled: Boolean = false,
    val eveningReflectionEnabled: Boolean = false
)

enum class FeatureModuleKey(
    val labelAr: String,
    val labelEn: String,
    val descAr: String,
    val descEn: String
) {
    BIG_3("أهم 3 أولويات اليوم", "Today's Big 3 Priorities", "إبراز أهم 3 مهام ذات أولوية أعلى اليوم", "Highlights up to 3 starred must-do tasks at top of Today"),
    TIME_BLOCKING("البلوكات الزمنية", "Time Blocking", "جدولة الأوقات مع كشف التعارضات الزمنية", "Hourly slots with overlap/conflict detection"),
    HIJRI_CALENDAR("التاريخ الهجري", "Hijri Calendar (±2 days)", "عرض التاريخ الهجري بجانب الميلادي", "Dual Gregorian/Hijri header display"),
    HABITS_STREAKS("العادات والسلاسل", "Habits & Streaks", "حساب نسب الاستمرارية والسلاسل اليومية", "Consistency percentages & streak badges"),
    LIFE_CATEGORIES("مجالات الحياة", "Life Categories", "توزيع المهام بين عبادة وعمل وصحة وتعلم وشخصي", "Balance breakdown across life categories"),
    SMART_CARRYOVER("ترحيل متبقيات أمس", "Smart Carryover", "جمع مهام أمس غير المكتملة في بطاقة مراجعة سريعة", "Gathers unfinished tasks from yesterday into a one-tap card"),
    FOCUS_TIMER("مؤقت التركيز (Pomodoro)", "Focus Timer", "مؤقت هادئ مدمج داخل أي مهمة مع تمديد +5 د", "Built-in calm timer inside tasks with +5m extend"),
    BRAIN_DUMP("صندوق الأفكار السريع", "Brain Dump Inbox", "تدوين سريع للأفكار لفرزها لاحقاً", "Instant friction-free idea/task capture"),
    EVENING_REFLECTION("مراجعة المساء السريعة", "Evening Reflection", "ملاحظة يومية من سطر واحد محفوظة في السجل", "Collapsible 1-line daily reflection note")
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val appTheme: AppTheme = AppTheme.CLASSIC,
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
    val skippedVersion: String = "",
    val onboardingCompleted: Boolean = false,
    val cloudSyncEnabled: Boolean = false,
    val lastCloudSyncMs: Long = 0L,
    val lastAuthPingMs: Long = 0L,
    val modules: FeatureModules = FeatureModules()
)

class PreferencesManager(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val APP_THEME = stringPreferencesKey("app_theme")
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
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val CLOUD_SYNC_ENABLED = booleanPreferencesKey("cloud_sync_enabled")
        val LAST_CLOUD_SYNC_MS = longPreferencesKey("last_cloud_sync_ms")
        val LAST_AUTH_PING_MS = longPreferencesKey("last_auth_ping_ms")

        // Modular Feature Toggle Keys
        val MOD_BIG_3 = booleanPreferencesKey("mod_big_3")
        val MOD_TIME_BLOCKING = booleanPreferencesKey("mod_time_blocking")
        val MOD_HIJRI = booleanPreferencesKey("mod_hijri")
        val MOD_HABITS = booleanPreferencesKey("mod_habits")
        val MOD_CATEGORIES = booleanPreferencesKey("mod_categories")
        val MOD_CARRYOVER = booleanPreferencesKey("mod_carryover")
        val MOD_FOCUS_TIMER = booleanPreferencesKey("mod_focus_timer")
        val MOD_BRAIN_DUMP = booleanPreferencesKey("mod_brain_dump")
        val MOD_REFLECTION = booleanPreferencesKey("mod_reflection")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            themeMode = prefs[Keys.THEME_MODE]?.let {
                runCatching { ThemeMode.valueOf(it) }.getOrNull()
            } ?: ThemeMode.SYSTEM,
            appTheme = prefs[Keys.APP_THEME]?.let {
                runCatching { AppTheme.valueOf(it) }.getOrNull()
            } ?: AppTheme.CLASSIC,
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
            skippedVersion = prefs[Keys.SKIPPED_VERSION] ?: "",
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            cloudSyncEnabled = prefs[Keys.CLOUD_SYNC_ENABLED] ?: false,
            lastCloudSyncMs = prefs[Keys.LAST_CLOUD_SYNC_MS] ?: 0L,
            lastAuthPingMs = prefs[Keys.LAST_AUTH_PING_MS] ?: 0L,
            modules = FeatureModules(
                big3Enabled = prefs[Keys.MOD_BIG_3] ?: true,
                timeBlockingEnabled = prefs[Keys.MOD_TIME_BLOCKING] ?: true,
                hijriCalendarEnabled = prefs[Keys.MOD_HIJRI] ?: true,
                habitsStreaksEnabled = prefs[Keys.MOD_HABITS] ?: true,
                lifeCategoriesEnabled = prefs[Keys.MOD_CATEGORIES] ?: true,
                smartCarryoverEnabled = prefs[Keys.MOD_CARRYOVER] ?: false,
                focusTimerEnabled = prefs[Keys.MOD_FOCUS_TIMER] ?: false,
                brainDumpEnabled = prefs[Keys.MOD_BRAIN_DUMP] ?: false,
                eveningReflectionEnabled = prefs[Keys.MOD_REFLECTION] ?: false
            )
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAppTheme(theme: AppTheme) {
        context.dataStore.edit { it[Keys.APP_THEME] = theme.name }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setWeekStartDay(isoDay: Int) {
        context.dataStore.edit { it[Keys.WEEK_START_ISO] = isoDay }
    }

    suspend fun setShowHijri(show: Boolean) {
        context.dataStore.edit {
            it[Keys.SHOW_HIJRI] = show
            it[Keys.MOD_HIJRI] = show
        }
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

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setCloudSyncEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CLOUD_SYNC_ENABLED] = enabled }
    }

    suspend fun setLastCloudSyncMs(timestampMs: Long) {
        context.dataStore.edit { it[Keys.LAST_CLOUD_SYNC_MS] = timestampMs }
    }

    suspend fun setLastAuthPingMs(timestampMs: Long) {
        context.dataStore.edit { it[Keys.LAST_AUTH_PING_MS] = timestampMs }
    }

    suspend fun setModuleEnabled(key: FeatureModuleKey, enabled: Boolean) {
        context.dataStore.edit {
            when (key) {
                FeatureModuleKey.BIG_3 -> it[Keys.MOD_BIG_3] = enabled
                FeatureModuleKey.TIME_BLOCKING -> it[Keys.MOD_TIME_BLOCKING] = enabled
                FeatureModuleKey.HIJRI_CALENDAR -> {
                    it[Keys.MOD_HIJRI] = enabled
                    it[Keys.SHOW_HIJRI] = enabled
                }
                FeatureModuleKey.HABITS_STREAKS -> it[Keys.MOD_HABITS] = enabled
                FeatureModuleKey.LIFE_CATEGORIES -> it[Keys.MOD_CATEGORIES] = enabled
                FeatureModuleKey.SMART_CARRYOVER -> it[Keys.MOD_CARRYOVER] = enabled
                FeatureModuleKey.FOCUS_TIMER -> it[Keys.MOD_FOCUS_TIMER] = enabled
                FeatureModuleKey.BRAIN_DUMP -> it[Keys.MOD_BRAIN_DUMP] = enabled
                FeatureModuleKey.EVENING_REFLECTION -> it[Keys.MOD_REFLECTION] = enabled
            }
        }
    }
}
