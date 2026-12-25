/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 * Contact / WhatsApp: +20 101 958 4594 | Email: yousefzaky25@outlook.com
 * Unauthorized copying, modification, or redistribution is strictly prohibited.
 */

package com.youssefreda.mihwar

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.content.ContextCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.youssefreda.mihwar.domain.AppLanguage
import com.youssefreda.mihwar.ui.MihwarViewModel
import com.youssefreda.mihwar.ui.goals.GoalsScreen
import com.youssefreda.mihwar.ui.insights.InsightsScreen
import com.youssefreda.mihwar.ui.navigation.MihwarDestination
import com.youssefreda.mihwar.ui.settings.SettingsScreen
import com.youssefreda.mihwar.ui.theme.MihwarTheme
import com.youssefreda.mihwar.ui.today.TodayScreen
import com.youssefreda.mihwar.ui.week.WeekScreen
import com.youssefreda.mihwar.update.UpdateDialog
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: MihwarViewModel by viewModels()

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* graceful */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        setContent {
            val prefs by viewModel.prefs.collectAsState()
            val updateState by viewModel.updateUiState.collectAsState()
            val toastMessage by viewModel.toastMessage.collectAsState()
            val pendingRestore by viewModel.pendingRestore.collectAsState()

            val isArabic = prefs.language == AppLanguage.AR
            val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
            val scope = rememberCoroutineScope()
            val snackbarHostState = remember { SnackbarHostState() }

            val exportLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.CreateDocument("application/json")
            ) { uri ->
                if (uri != null) {
                    scope.launch {
                        runCatching {
                            val json = viewModel.buildBackupJson()
                            contentResolver.openOutputStream(uri)?.use { out ->
                                out.write(json.toByteArray(Charsets.UTF_8))
                            }
                        }.onSuccess {
                            snackbarHostState.showSnackbar(
                                if (isArabic) "تم تصدير النسخة الاحتياطية بنجاح" else "Backup exported"
                            )
                        }.onFailure {
                            snackbarHostState.showSnackbar(
                                if (isArabic) "تعذّر التصدير" else "Export failed"
                            )
                        }
                    }
                }
            }

            val importLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocument()
            ) { uri ->
                if (uri != null) {
                    runCatching {
                        contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    }.onSuccess { raw ->
                        if (!raw.isNullOrBlank()) viewModel.parseBackupForPreview(raw)
                    }.onFailure {
                        Toast.makeText(
                            this,
                            if (isArabic) "تعذّرت قراءة الملف" else "Could not read file",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }

            LaunchedEffect(toastMessage) {
                toastMessage?.let { msg ->
                    snackbarHostState.showSnackbar(msg)
                    viewModel.clearToast()
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                MihwarTheme(themeMode = prefs.themeMode) {
                    val navController = rememberNavController()
                    val backStackEntry by navController.currentBackStackEntryAsState()
                    val currentRoute = backStackEntry?.destination?.route

                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        containerColor = MaterialTheme.colorScheme.background,
                        bottomBar = {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                MihwarDestination.entries.forEach { dest ->
                                    NavigationBarItem(
                                        selected = currentRoute == dest.route,
                                        onClick = {
                                            navController.navigate(dest.route) {
                                                popUpTo(MihwarDestination.TODAY.route) { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = { Icon(dest.icon, contentDescription = null) },
                                        label = { Text(if (isArabic) dest.labelAr else dest.labelEn) }
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = MihwarDestination.TODAY.route,
                            modifier = Modifier.padding(innerPadding)
                        ) {
                            composable(MihwarDestination.TODAY.route) { TodayScreen(viewModel) }
                            composable(MihwarDestination.WEEK.route) { WeekScreen(viewModel) }
                            composable(MihwarDestination.INSIGHTS.route) { InsightsScreen(viewModel) }
                            composable(MihwarDestination.GOALS.route) { GoalsScreen(viewModel) }
                            composable(MihwarDestination.SETTINGS.route) {
                                SettingsScreen(
                                    viewModel = viewModel,
                                    onExportBackup = {
                                        exportLauncher.launch("mihwar-backup-v1.json")
                                    },
                                    onImportBackup = {
                                        importLauncher.launch(arrayOf("application/json", "text/plain"))
                                    }
                                )
                            }
                        }
                    }

                    // Backup Restore Preview Dialog
                    pendingRestore?.let { payload ->
                        AlertDialog(
                            onDismissRequest = { viewModel.cancelRestorePreview() },
                            title = { Text(if (isArabic) "معاينة النسخة الاحتياطية" else "Backup Preview") },
                            text = {
                                Text(
                                    if (isArabic) {
                                        "الإصدار: ${payload.schemaVersion}\n" +
                                            "المهام: ${payload.tasks.size}\n" +
                                            "الأهداف: ${payload.goals.size}\n" +
                                            "المراحل: ${payload.milestones.size}\n" +
                                            "التأملات: ${payload.reflections.size}\n\n" +
                                            "هل تريد استبدال البيانات الحالية بهذه النسخة؟"
                                    } else {
                                        "Schema: v${payload.schemaVersion}\n" +
                                            "Tasks: ${payload.tasks.size}\n" +
                                            "Goals: ${payload.goals.size}\n" +
                                            "Milestones: ${payload.milestones.size}\n" +
                                            "Reflections: ${payload.reflections.size}\n\n" +
                                            "Replace current data with this backup?"
                                    }
                                )
                            },
                            confirmButton = {
                                Button(onClick = { viewModel.confirmRestoreBackup() }) {
                                    Text(if (isArabic) "استعادة" else "Restore")
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { viewModel.cancelRestorePreview() }) {
                                    Text(if (isArabic) "إلغاء" else "Cancel")
                                }
                            }
                        )
                    }

                    // In-App Update Prompt Dialog
                    updateState.availableUpdate?.let { info ->
                        UpdateDialog(
                            info = info,
                            downloadState = updateState.downloadState,
                            isArabic = isArabic,
                            onUpdateNow = { viewModel.startUpdateDownload() },
                            onOpenPermissionSettings = { viewModel.openInstallPermissionSettings() },
                            onLater = { viewModel.dismissUpdateDialog() },
                            onSkipVersion = { viewModel.skipUpdateVersion() }
                        )
                    }
                }
            }
        }
    }
}
