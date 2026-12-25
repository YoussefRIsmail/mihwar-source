/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 * Contact / WhatsApp: +20 101 958 4594 | Email: yousefzaky25@outlook.com
 * Unauthorized copying, modification, or redistribution is strictly prohibited.
 */

package com.youssefreda.mihwar.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.youssefreda.mihwar.data.prefs.FeatureModuleKey
import com.youssefreda.mihwar.data.prefs.FeatureModules
import com.youssefreda.mihwar.domain.AppLanguage
import com.youssefreda.mihwar.ui.MihwarViewModel

@Composable
fun FeaturesScreen(
    viewModel: MihwarViewModel,
    onBack: () -> Unit
) {
    val prefs by viewModel.prefs.collectAsState()
    val isArabic = prefs.language == AppLanguage.AR
    val haptics = LocalHapticFeedback.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                }
                Column {
                    Text(
                        text = if (isArabic) "إدارة الوحدات والمزايا" else "Customize Features",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isArabic) {
                            "إخفاء أي ميزة لا يحذف بياناتك المحفوظة."
                        } else {
                            "Hiding a module never deletes your saved data."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        items(FeatureModuleKey.entries) { key ->
            val enabled = isModuleEnabled(prefs.modules, key)
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) key.labelAr else key.labelEn,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (isArabic) key.descAr else key.descEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = enabled,
                        onCheckedChange = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.setModuleEnabled(key, it)
                        }
                    )
                }
            }
        }
    }
}

fun isModuleEnabled(modules: FeatureModules, key: FeatureModuleKey): Boolean = when (key) {
    FeatureModuleKey.BIG_3 -> modules.big3Enabled
    FeatureModuleKey.TIME_BLOCKING -> modules.timeBlockingEnabled
    FeatureModuleKey.HIJRI_CALENDAR -> modules.hijriCalendarEnabled
    FeatureModuleKey.HABITS_STREAKS -> modules.habitsStreaksEnabled
    FeatureModuleKey.LIFE_CATEGORIES -> modules.lifeCategoriesEnabled
    FeatureModuleKey.SMART_CARRYOVER -> modules.smartCarryoverEnabled
    FeatureModuleKey.FOCUS_TIMER -> modules.focusTimerEnabled
    FeatureModuleKey.BRAIN_DUMP -> modules.brainDumpEnabled
    FeatureModuleKey.EVENING_REFLECTION -> modules.eveningReflectionEnabled
}
