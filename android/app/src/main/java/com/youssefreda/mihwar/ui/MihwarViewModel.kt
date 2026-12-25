/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 * Contact / WhatsApp: +20 101 958 4594 | Email: yousefzaky25@outlook.com
 * Unauthorized copying, modification, or redistribution is strictly prohibited.
 */

package com.youssefreda.mihwar.ui

import android.app.Application
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.youssefreda.mihwar.BuildConfig
import com.youssefreda.mihwar.MihwarApp
import com.youssefreda.mihwar.data.MihwarRepository
import com.youssefreda.mihwar.data.backup.BackupManager
import com.youssefreda.mihwar.data.backup.MihwarBackupPayload
import com.youssefreda.mihwar.data.local.DailyCompletionEntity
import com.youssefreda.mihwar.data.local.GoalEntity
import com.youssefreda.mihwar.data.local.MilestoneEntity
import com.youssefreda.mihwar.data.local.TaskEntity
import com.youssefreda.mihwar.data.prefs.UserPreferences
import com.youssefreda.mihwar.domain.AppLanguage
import com.youssefreda.mihwar.domain.RecurrenceType
import com.youssefreda.mihwar.domain.TaskCategory
import com.youssefreda.mihwar.domain.ThemeMode
import com.youssefreda.mihwar.notifications.AlarmScheduler
import com.youssefreda.mihwar.update.DownloadState
import com.youssefreda.mihwar.update.UpdateCheckResult
import com.youssefreda.mihwar.update.UpdateChecker
import com.youssefreda.mihwar.update.UpdateDownloader
import com.youssefreda.mihwar.update.UpdateInfo
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class UpdateUiState(
    val isChecking: Boolean = false,
    val statusMessageAr: String? = null,
    val statusMessageEn: String? = null,
    val availableUpdate: UpdateInfo? = null,
    val downloadState: DownloadState = DownloadState.Idle
)

class MihwarViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as MihwarApp
    val repository = app.repository
    val preferencesManager = app.preferencesManager

    val prefs: StateFlow<UserPreferences> = preferencesManager.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserPreferences())

    val activeTasks: StateFlow<List<TaskEntity>> = repository.activeTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val goals: StateFlow<List<GoalEntity>> = repository.goals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val milestones: StateFlow<List<MilestoneEntity>> = repository.milestones
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    private val _updateUiState = MutableStateFlow(UpdateUiState())
    val updateUiState: StateFlow<UpdateUiState> = _updateUiState.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _pendingRestore = MutableStateFlow<MihwarBackupPayload?>(null)
    val pendingRestore: StateFlow<MihwarBackupPayload?> = _pendingRestore.asStateFlow()

    init {
        autoCheckForUpdatesIfDue()
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun setSelectedDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun observeCompletionsForDate(date: LocalDate) = repository.observeCompletionsForDate(date)

    fun observeCompletionsInRange(start: LocalDate, end: LocalDate) =
        repository.observeCompletionsInRange(start, end)

    fun observeReflection(date: LocalDate) = repository.observeReflection(date)

    fun addOrUpdateTask(
        id: Long = 0L,
        title: String,
        note: String = "",
        category: TaskCategory,
        recurrenceType: RecurrenceType,
        weekdays: Set<Int>,
        oneOffDate: LocalDate,
        startMinute: Int?,
        durationMinutes: Int,
        isPriority: Boolean,
        linkedMilestoneId: Long? = null
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val task = TaskEntity(
                id = id,
                title = title.trim(),
                note = note.trim(),
                category = category.name,
                recurrenceType = recurrenceType.name,
                weekdaysCsv = weekdays.sorted().joinToString(","),
                oneOffDate = if (recurrenceType == RecurrenceType.ONE_OFF) oneOffDate.toString() else null,
                startMinute = startMinute,
                durationMinutes = durationMinutes.coerceAtLeast(5),
                isPriority = isPriority,
                anchorEpochDay = oneOffDate.toEpochDay(),
                linkedMilestoneId = linkedMilestoneId
            )
            repository.saveTask(task)
            rescheduleAlarms()
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            AlarmScheduler.cancelTaskAlarm(app, task.id)
            repository.deleteTask(task)
        }
    }

    fun toggleTaskCompleted(taskId: Long, date: LocalDate, completed: Boolean) {
        viewModelScope.launch {
            repository.setTaskCompleted(taskId, date, completed)
        }
    }

    fun overrideTaskForDate(
        taskId: Long,
        date: LocalDate,
        newTitle: String?,
        newStartMinute: Int?,
        skipForDay: Boolean = false
    ) {
        viewModelScope.launch {
            repository.overrideTaskForDate(taskId, date, newTitle, newStartMinute, skipForDay)
        }
    }

    fun duplicateTaskToDay(task: TaskEntity, targetIsoDay: Int) {
        viewModelScope.launch {
            val existingDays = MihwarRepository.parseWeekdays(task.weekdaysCsv).toMutableSet()
            if (task.recurrenceType == RecurrenceType.ONE_OFF.name) {
                existingDays.add(targetIsoDay)
                repository.saveTask(
                    task.copy(
                        id = 0L,
                        recurrenceType = RecurrenceType.WEEKLY.name,
                        weekdaysCsv = existingDays.sorted().joinToString(","),
                        oneOffDate = null
                    )
                )
            } else {
                existingDays.add(targetIsoDay)
                repository.saveTask(task.copy(weekdaysCsv = existingDays.sorted().joinToString(",")))
            }
            rescheduleAlarms()
        }
    }

    fun moveTaskToDay(task: TaskEntity, fromIsoDay: Int, toIsoDay: Int) {
        viewModelScope.launch {
            val updatedDays = MihwarRepository.parseWeekdays(task.weekdaysCsv).toMutableSet()
            updatedDays.remove(fromIsoDay)
            updatedDays.add(toIsoDay)
            repository.saveTask(task.copy(weekdaysCsv = updatedDays.sorted().joinToString(",")))
            rescheduleAlarms()
        }
    }

    fun saveReflection(date: LocalDate, content: String) {
        viewModelScope.launch {
            repository.saveReflection(date, content)
            val isAr = prefs.value.language == AppLanguage.AR
            _toastMessage.value = if (isAr) "تم حفظ تأمل اليوم" else "Reflection saved"
        }
    }

    fun saveGoal(trackName: String, title: String, description: String, status: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.saveGoal(
                GoalEntity(
                    trackName = trackName.trim().ifEmpty { "عام" },
                    title = title.trim(),
                    description = description.trim(),
                    status = status
                )
            )
        }
    }

    fun updateGoal(goal: GoalEntity) {
        viewModelScope.launch { repository.saveGoal(goal) }
    }

    fun deleteGoal(goal: GoalEntity) {
        viewModelScope.launch { repository.deleteGoal(goal) }
    }

    fun addMilestone(goalId: Long, title: String, targetCount: Int) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.saveMilestone(
                MilestoneEntity(
                    goalId = goalId,
                    title = title.trim(),
                    targetCount = targetCount.coerceAtLeast(1)
                )
            )
        }
    }

    fun toggleMilestoneStep(milestone: MilestoneEntity) {
        viewModelScope.launch {
            val next = if (milestone.isDone) 0 else (milestone.currentCount + 1).coerceAtMost(milestone.targetCount)
            repository.saveMilestone(
                milestone.copy(
                    currentCount = next,
                    isDone = next >= milestone.targetCount
                )
            )
        }
    }

    fun deleteMilestone(milestone: MilestoneEntity) {
        viewModelScope.launch { repository.deleteMilestone(milestone) }
    }

    // Preferences
    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { preferencesManager.setThemeMode(mode) }
    fun setLanguage(language: AppLanguage) = viewModelScope.launch { preferencesManager.setLanguage(language) }
    fun setWeekStartDay(isoDay: Int) = viewModelScope.launch { preferencesManager.setWeekStartDay(isoDay) }
    fun setShowHijri(show: Boolean) = viewModelScope.launch { preferencesManager.setShowHijri(show) }
    fun setHijriOffset(offset: Int) = viewModelScope.launch { preferencesManager.setHijriOffset(offset) }
    fun setNotificationsEnabled(enabled: Boolean) = viewModelScope.launch {
        preferencesManager.setNotificationsEnabled(enabled)
        rescheduleAlarms()
    }
    fun setDefaultReminderLead(minutes: Int) = viewModelScope.launch {
        preferencesManager.setDefaultReminderLead(minutes)
        rescheduleAlarms()
    }
    fun setAutoCheckUpdates(enabled: Boolean) = viewModelScope.launch {
        preferencesManager.setAutoCheckUpdates(enabled)
    }
    fun setIncludeBetaUpdates(include: Boolean) = viewModelScope.launch {
        preferencesManager.setIncludeBetaUpdates(include)
    }

    private suspend fun rescheduleAlarms() {
        val currentPrefs = preferencesManager.preferencesFlow.first()
        val tasks = repository.getActiveTasksSync()
        AlarmScheduler.scheduleAllUpcoming(
            context = app,
            tasks = tasks,
            defaultLeadMinutes = currentPrefs.defaultReminderLeadMinutes,
            enabled = currentPrefs.notificationsEnabled
        )
    }

    // Backup & Wipe
    suspend fun buildBackupJson(): String = repository.exportBackupJson()

    fun parseBackupForPreview(rawJson: String) {
        BackupManager.decodeAndValidate(rawJson)
            .onSuccess { _pendingRestore.value = it }
            .onFailure {
                val isAr = prefs.value.language == AppLanguage.AR
                _toastMessage.value = if (isAr) {
                    "ملف النسخة الاحتياطية غير صالح: ${it.message}"
                } else {
                    "Invalid backup file: ${it.message}"
                }
            }
    }

    fun confirmRestoreBackup() {
        val payload = _pendingRestore.value ?: return
        viewModelScope.launch {
            repository.restoreFromBackup(payload)
            _pendingRestore.value = null
            rescheduleAlarms()
            val isAr = prefs.value.language == AppLanguage.AR
            _toastMessage.value = if (isAr) "تمت استعادة البيانات بنجاح" else "Backup restored successfully"
        }
    }

    fun cancelRestorePreview() {
        _pendingRestore.value = null
    }

    fun wipeAllData() {
        viewModelScope.launch {
            repository.wipeAllData()
            val isAr = prefs.value.language == AppLanguage.AR
            _toastMessage.value = if (isAr) "تم حذف جميع البيانات المحلية" else "All local data wiped"
        }
    }

    // In-App Update System
    private fun isNetworkAvailable(): Boolean {
        val cm = app.getSystemService(ConnectivityManager::class.java) ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun autoCheckForUpdatesIfDue() {
        viewModelScope.launch {
            val currentPrefs = preferencesManager.preferencesFlow.first()
            if (!currentPrefs.autoCheckUpdates || !isNetworkAvailable()) return@launch
            val twentyFourHoursMs = 24L * 60L * 60L * 1000L
            val now = System.currentTimeMillis()
            if (now - currentPrefs.lastUpdateCheckMs < twentyFourHoursMs) return@launch

            performUpdateCheck(isManual = false, includeBeta = currentPrefs.includeBetaUpdates, skipped = currentPrefs.skippedVersion)
        }
    }

    fun checkUpdatesManually() {
        viewModelScope.launch {
            val currentPrefs = preferencesManager.preferencesFlow.first()
            if (!isNetworkAvailable()) {
                _updateUiState.value = _updateUiState.value.copy(
                    isChecking = false,
                    statusMessageAr = "لا يوجد اتصال بالإنترنت حالياً",
                    statusMessageEn = "No internet connection available"
                )
                return@launch
            }
            performUpdateCheck(isManual = true, includeBeta = currentPrefs.includeBetaUpdates, skipped = "")
        }
    }

    private suspend fun performUpdateCheck(isManual: Boolean, includeBeta: Boolean, skipped: String) {
        _updateUiState.value = _updateUiState.value.copy(isChecking = true)
        when (val result = UpdateChecker.checkForUpdates(includeBeta = includeBeta)) {
            is UpdateCheckResult.UpdateAvailable -> {
                preferencesManager.setLastUpdateCheckMs(System.currentTimeMillis())
                val info = result.info
                if (!isManual && !info.isForceUpdate && skipped == info.versionTag) {
                    _updateUiState.value = _updateUiState.value.copy(isChecking = false)
                } else {
                    _updateUiState.value = UpdateUiState(
                        isChecking = false,
                        availableUpdate = info,
                        statusMessageAr = "يتوفر إصدار جديد: ${info.versionTag}",
                        statusMessageEn = "Update available: ${info.versionTag}",
                        downloadState = DownloadState.Idle
                    )
                }
            }
            is UpdateCheckResult.UpToDate -> {
                preferencesManager.setLastUpdateCheckMs(System.currentTimeMillis())
                _updateUiState.value = _updateUiState.value.copy(
                    isChecking = false,
                    statusMessageAr = "أنت على أحدث إصدار (v${result.currentVersion})",
                    statusMessageEn = "You are on the latest version (v${result.currentVersion})"
                )
            }
            is UpdateCheckResult.Error -> {
                _updateUiState.value = _updateUiState.value.copy(
                    isChecking = false,
                    statusMessageAr = if (isManual) "تعذّر التحقق: ${result.message}" else null,
                    statusMessageEn = if (isManual) "Check failed: ${result.message}" else null
                )
            }
        }
    }

    fun startUpdateDownload() {
        val info = _updateUiState.value.availableUpdate ?: return
        if (!UpdateDownloader.canRequestPackageInstalls(app)) {
            _updateUiState.value = _updateUiState.value.copy(
                downloadState = DownloadState.NeedsInstallPermission
            )
            return
        }
        viewModelScope.launch {
            _updateUiState.value = _updateUiState.value.copy(
                downloadState = DownloadState.Downloading(0, 0, info.apkSizeBytes)
            )
            UpdateDownloader.downloadAndVerifyApk(
                context = app,
                info = info,
                onProgress = { progress ->
                    _updateUiState.value = _updateUiState.value.copy(downloadState = progress)
                }
            ).onSuccess { apkFile ->
                _updateUiState.value = _updateUiState.value.copy(downloadState = DownloadState.ReadyToInstall)
                runCatching {
                    UpdateDownloader.launchInstaller(app, apkFile)
                }.onFailure { err ->
                    _updateUiState.value = _updateUiState.value.copy(
                        downloadState = DownloadState.Failed(err.localizedMessage ?: "Installer error")
                    )
                }
            }.onFailure { err ->
                _updateUiState.value = _updateUiState.value.copy(
                    downloadState = DownloadState.Failed(err.localizedMessage ?: "Download error")
                )
            }
        }
    }

    fun openInstallPermissionSettings() {
        UpdateDownloader.openInstallPermissionSettings(app)
    }

    fun dismissUpdateDialog() {
        _updateUiState.value = _updateUiState.value.copy(
            availableUpdate = null,
            downloadState = DownloadState.Idle
        )
    }

    fun skipUpdateVersion() {
        val tag = _updateUiState.value.availableUpdate?.versionTag.orEmpty()
        viewModelScope.launch {
            if (tag.isNotBlank()) preferencesManager.setSkippedVersion(tag)
            dismissUpdateDialog()
        }
    }
}
