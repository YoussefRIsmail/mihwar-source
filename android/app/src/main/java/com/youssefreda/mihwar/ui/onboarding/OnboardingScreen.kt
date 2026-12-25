/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 * Contact / WhatsApp: +20 101 958 4594 | Email: yousefzaky25@outlook.com
 * Unauthorized copying, modification, or redistribution is strictly prohibited.
 */

package com.youssefreda.mihwar.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.youssefreda.mihwar.data.prefs.FeatureModuleKey
import com.youssefreda.mihwar.domain.AppLanguage
import com.youssefreda.mihwar.ui.MihwarViewModel
import com.youssefreda.mihwar.ui.settings.isModuleEnabled
import com.youssefreda.mihwar.ui.theme.MihwarMotion

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    viewModel: MihwarViewModel,
    onFinish: () -> Unit
) {
    val context = LocalContext.current
    val prefs by viewModel.prefs.collectAsState()
    val isArabic = prefs.language == AppLanguage.AR
    var step by remember { mutableIntStateOf(0) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onFinish) {
                    Text(if (isArabic) "تخطي" else "Skip")
                }
            }

            AnimatedContent(
                targetState = step,
                modifier = Modifier.weight(1f),
                transitionSpec = {
                    val dir = if (targetState > initialState) 1 else -1
                    (slideInHorizontally(MihwarMotion.slideSpring) { it * dir / 3 } + fadeIn(MihwarMotion.standardSpring()))
                        .togetherWith(
                            slideOutHorizontally(MihwarMotion.slideSpring) { -it * dir / 3 } + fadeOut(MihwarMotion.standardSpring())
                        )
                },
                label = "onboardingStep"
            ) { currentStep ->
                if (currentStep == 0) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (isArabic) "مِحْوَر" else "Mihwar",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (isArabic) {
                                "يومك على مساره.. وحياتك على محورها"
                            } else {
                                "Your day on track. Your life centered."
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.height(24.dp))

                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = if (isArabic) "اختر اللغة" else "Language",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    AppLanguage.entries.forEach { lang ->
                                        FilterChip(
                                            selected = prefs.language == lang,
                                            onClick = { viewModel.setLanguage(lang) },
                                            label = { Text(if (isArabic) lang.labelAr else lang.labelEn) }
                                        )
                                    }
                                }

                                Text(
                                    text = if (isArabic) "بداية الأسبوع" else "Week starts on",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(
                                        6 to (if (isArabic) "السبت" else "Saturday"),
                                        7 to (if (isArabic) "الأحد" else "Sunday"),
                                        1 to (if (isArabic) "الإثنين" else "Monday")
                                    ).forEach { (iso, label) ->
                                        FilterChip(
                                            selected = prefs.weekStartDayIso == iso,
                                            onClick = { viewModel.setWeekStartDay(iso) },
                                            label = { Text(label) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (isArabic) "خصّص مساحتك الهادئة" else "Tailor your calm workspace",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isArabic) {
                                "فعّل فقط الوحدات التي تناسبك. يمكنك تغييرها لاحقاً من الإعدادات."
                            } else {
                                "Enable only the modules you need. You can change them anytime in Settings."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        FeatureModuleKey.entries.take(6).forEach { key ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isArabic) key.labelAr else key.labelEn,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Switch(
                                        checked = isModuleEnabled(prefs.modules, key),
                                        onCheckedChange = { viewModel.setModuleEnabled(key, it) }
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = { viewModel.signInWithGoogle(context) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                if (isArabic) {
                                    "متابعة عبر Google للمزامنة بين الأجهزة (اختياري)"
                                } else {
                                    "Continue with Google for sync (optional)"
                                }
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (step > 0) {
                    OutlinedButton(
                        onClick = { step = 0 },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (isArabic) "رجوع" else "Back")
                    }
                }
                Button(
                    onClick = { if (step == 0) step = 1 else onFinish() },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        if (step == 0) {
                            if (isArabic) "التالي" else "Next"
                        } else {
                            if (isArabic) "ابدأ الآن" else "Get Started"
                        }
                    )
                }
            }
        }
    }
}
