/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 * Contact / WhatsApp: +20 101 958 4594 | Email: yousefzaky25@outlook.com
 * Unauthorized copying, modification, or redistribution is strictly prohibited.
 */

package com.youssefreda.mihwar

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.youssefreda.mihwar.domain.AppLanguage
import com.youssefreda.mihwar.ui.MihwarViewModel
import com.youssefreda.mihwar.ui.goals.GoalsScreen
import com.youssefreda.mihwar.ui.insights.InsightsScreen
import com.youssefreda.mihwar.ui.navigation.MihwarDestination
import com.youssefreda.mihwar.ui.onboarding.OnboardingScreen
import com.youssefreda.mihwar.ui.owner.OwnerStatsScreen
import com.youssefreda.mihwar.ui.settings.FeaturesScreen
import com.youssefreda.mihwar.ui.settings.SettingsScreen
import com.youssefreda.mihwar.ui.theme.MihwarMotion
import com.youssefreda.mihwar.ui.theme.MihwarTheme
import com.youssefreda.mihwar.ui.today.TodayScreen
import com.youssefreda.mihwar.ui.week.WeekScreen
import com.youssefreda.mihwar.update.UpdateDialog
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: MihwarViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        // Note: Per v1.1.0 Permission Timing Rule, notification permission is NOT
        // requested aggressively on launch.

        setContent {
            val prefs by viewModel.prefs.collectAsState()
            val updateState by viewModel.updateUiState.collectAsState()
            val toastMessage by viewModel.toastMessage.collectAsState()
            val pendingRestore by viewModel.pendingRestore.collectAsState()
            val pendingDriveConsent by viewModel.pendingDriveConsent.collectAsState()

            val isArabic = prefs.language == AppLanguage.AR
            val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
            val scope = rememberCoroutineScope()
            val snackbarHostState = remember { SnackbarHostState() }
            val isDark = when (prefs.themeMode) {
                com.youssefreda.mihwar.domain.ThemeMode.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
                com.youssefreda.mihwar.domain.ThemeMode.LIGHT -> false
                com.youssefreda.mihwar.domain.ThemeMode.DARK -> true
            }
            val localizedContext = remember(prefs.language) {
                val locale = java.util.Locale(prefs.language.code)
                java.util.Locale.setDefault(locale)
                val config = android.content.res.Configuration(resources.configuration)
                config.setLocale(locale)
                config.setLayoutDirection(locale)
                createConfigurationContext(config)
            }

            val driveConsentLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartIntentSenderForResult()
            ) { result ->
                viewModel.clearPendingDriveConsent()
                if (result.resultCode == Activity.RESULT_OK) {
                    viewModel.syncNowToDrive()
                }
            }

            LaunchedEffect(pendingDriveConsent) {
                pendingDriveConsent?.let { sender ->
                    driveConsentLauncher.launch(IntentSenderRequest.Builder(sender).build())
                }
            }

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

            CompositionLocalProvider(
                LocalLayoutDirection provides layoutDirection,
                androidx.compose.ui.platform.LocalConfiguration provides localizedContext.resources.configuration
            ) {
                MihwarTheme(themeMode = prefs.themeMode) {
                    if (!prefs.onboardingCompleted) {
                        OnboardingScreen(
                            viewModel = viewModel,
                            onFinish = { viewModel.setOnboardingCompleted(true) }
                        )
                    } else {
                        val navController = rememberNavController()
                        val backStackEntry by navController.currentBackStackEntryAsState()
                        val currentRoute = backStackEntry?.destination?.route
                        val showBottomBar = currentRoute != "features" && currentRoute != "owner_stats"

                        val navItemColors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                            selectedIconColor = if (isDark) androidx.compose.ui.graphics.Color(0xFF14B8A6) else androidx.compose.ui.graphics.Color(0xFF0F766E),
                            selectedTextColor = if (isDark) androidx.compose.ui.graphics.Color(0xFF14B8A6) else androidx.compose.ui.graphics.Color(0xFF0F766E),
                            indicatorColor = if (isDark) androidx.compose.ui.graphics.Color(0xFF143532) else androidx.compose.ui.graphics.Color(0xFFD9F2EE),
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Scaffold(
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            containerColor = MaterialTheme.colorScheme.background,
                            bottomBar = {
                                if (showBottomBar) {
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
                                                label = { Text(if (isArabic) dest.labelAr else dest.labelEn) },
                                                colors = navItemColors
                                            )
                                        }
                                    }
                                }
                            }
                        ) { innerPadding ->
                            NavHost(
                                navController = navController,
                                startDestination = MihwarDestination.TODAY.route,
                                modifier = Modifier.padding(innerPadding),
                                enterTransition = { fadeIn(MihwarMotion.standardSpring()) },
                                exitTransition = { fadeOut(MihwarMotion.standardSpring()) }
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
                                        },
                                        onOpenFeatures = { navController.navigate("features") },
                                        onOpenOwnerStats = { navController.navigate("owner_stats") }
                                    )
                                }
                                composable("features") {
                                    FeaturesScreen(
                                        viewModel = viewModel,
                                        onBack = { navController.popBackStack() }
                                    )
                                }
                                composable("owner_stats") {
                                    OwnerStatsScreen(
                                        viewModel = viewModel,
                                        onBack = { navController.popBackStack() }
                                    )
                                }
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
