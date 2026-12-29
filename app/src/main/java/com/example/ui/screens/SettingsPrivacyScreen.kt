package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ads.AdConfig
import com.example.localization.UiStrings
import com.example.prefs.AppLanguage
import com.example.prefs.AppPrefsState
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldTint

@Composable
fun SettingsPrivacyScreen(
    prefs: AppPrefsState,
    strings: UiStrings,
    onLanguageSelected: (AppLanguage) -> Unit,
    onTogglePersonalizedAds: (Boolean) -> Unit,
    onResetConsent: () -> Unit,
    onClearAnalytics: () -> Unit,
    onClearCrashLogs: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isEn = prefs.language == AppLanguage.EN
    val stats = prefs.analytics

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(strings.settingsTitle, style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = if (isEn) {
                        "Free, ad-supported business model • Zero subscriptions • Local privacy"
                    } else {
                        "تطبيق مجاني مدعوم بالإعلانات • بدون اشتراكات • خصوصية محلية"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Language Switcher (Arabic RTL / English LTR)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Outlined.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(strings.languageLabel, style = MaterialTheme.typography.titleMedium)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = prefs.language == lang,
                                onClick = { onLanguageSelected(lang) },
                                label = { Text(lang.label) },
                                modifier = Modifier.testTag("lang_chip_${lang.code}"),
                            )
                        }
                    }
                }
            }
        }

        // Privacy & AdMob Consent Controls
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Outlined.PrivacyTip, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(strings.privacyTitle, style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = if (isEn) {
                            "Core QR scanning, generation, and history never leave your device. AdMob only receives ad requests using official TEST unit IDs during development."
                        } else {
                            "توليد ومسح وسجل رموز QR لا تغادر جهازك أبدًا. نستخدم حاليًا معرفات Google AdMob التجريبية الرسمية فقط أثناء التطوير."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (isEn) "Personalized Ads" else "إعلانات مخصصة",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                if (prefs.personalizedAdsAllowed) {
                                    if (isEn) "Enabled by user choice" else "مفعّلة بموافقتك"
                                } else {
                                    if (isEn) "Non-personalized ads only (npa=1)" else "إعلانات غير مخصصة فقط (npa=1)"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = prefs.personalizedAdsAllowed,
                            onCheckedChange = onTogglePersonalizedAds,
                            modifier = Modifier.testTag("personalized_ads_switch"),
                        )
                    }
                    TextButton(onClick = onResetConsent) {
                        Text(if (isEn) "Show Privacy Consent Dialog Again" else "إعادة عرض نافذة موافقة الخصوصية")
                    }
                }
            }
        }

        // Phase 3: Privacy-Friendly Local Analytics (with transparent reporting scope)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Outlined.Analytics, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(strings.analyticsTitle, style = MaterialTheme.typography.titleMedium)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        LocalStatTile(
                            label = if (isEn) "Generated" else "تم إنشاؤه",
                            value = "${stats.qrGeneratedCount}",
                            modifier = Modifier.weight(1f),
                        )
                        LocalStatTile(
                            label = if (isEn) "Scanned" else "تم مسحه",
                            value = "${stats.scansCompletedCount}",
                            modifier = Modifier.weight(1f),
                        )
                        LocalStatTile(
                            label = if (isEn) "Exports" else "تصدير",
                            value = "${stats.exportsCompletedCount}",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        LocalStatTile(
                            label = if (isEn) "DAU Today" else "نشط اليوم",
                            value = if (stats.isActiveToday) "1" else "0",
                            modifier = Modifier.weight(1f),
                        )
                        LocalStatTile(
                            label = if (isEn) "30d Active" else "أيام 30 يوم",
                            value = "${stats.monthlyActiveDaysCount}",
                            modifier = Modifier.weight(1f),
                        )
                        LocalStatTile(
                            label = if (isEn) "Ad Impr." else "ظهور إعلان",
                            value = "${stats.adImpressionsCount}",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val d7Text = when {
                            !stats.d7RetentionEligible -> if (isEn) "Day ${stats.daysSinceFirstSeen}/7" else "يوم ${stats.daysSinceFirstSeen}/7"
                            stats.d7Retained -> if (isEn) "Retained" else "عاد ✓"
                            else -> if (isEn) "Not yet" else "لا"
                        }
                        val d30Text = when {
                            !stats.d30RetentionEligible -> if (isEn) "Day ${stats.daysSinceFirstSeen}/30" else "يوم ${stats.daysSinceFirstSeen}/30"
                            stats.d30Retained -> if (isEn) "Retained" else "عاد ✓"
                            else -> if (isEn) "Not yet" else "لا"
                        }
                        LocalStatTile(
                            label = if (isEn) "D7 Retention" else "احتفاظ D7",
                            value = d7Text,
                            modifier = Modifier.weight(1f),
                        )
                        LocalStatTile(
                            label = if (isEn) "D30 Retention" else "احتفاظ D30",
                            value = d30Text,
                            modifier = Modifier.weight(1f),
                        )
                        LocalStatTile(
                            label = if (isEn) "Region" else "الدولة",
                            value = stats.deviceCountryCode,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Text(
                        text = if (isEn) {
                            "Estimated ad revenue by country & multi-user DAU/MAU cohorts are NOT simulated locally. Real revenue-by-country reports come from your Google AdMob dashboard after publishing."
                        } else {
                            "لا يتم اختلاق أرقام أرباح وهمية محليًا. تقارير الإيرادات التقديرية حسب الدولة وإجمالي DAU/MAU عبر جميع المستخدمين تظهر رسميًا داخل لوحة Google AdMob بعد النشر."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedButton(
                        onClick = onClearAnalytics,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(if (isEn) "Reset Local Counters" else "تصفير الإحصائيات المحلية")
                    }
                }
            }
        }

        // Local Crash Logger Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Outlined.BugReport, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(strings.crashSectionTitle, style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = if (stats.crashLog.crashCount == 0) {
                            if (isEn) "0 recorded crashes on this device." else "0 أعطال مسجّلة على هذا الجهاز."
                        } else {
                            val summary = stats.crashLog.lastCrashSummary.orEmpty()
                            if (isEn) {
                                "Crashes recorded: ${stats.crashLog.crashCount}\nLast: $summary"
                            } else {
                                "عدد الأعطال المسجّلة: ${stats.crashLog.crashCount}\nالأخير: $summary"
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (stats.crashLog.crashCount > 0) {
                        TextButton(onClick = onClearCrashLogs) {
                            Text(if (isEn) "Clear Crash Log" else "مسح سجل الأعطال")
                        }
                    }
                }
            }
        }

        // AdMob Account Setup & Test Mode Guide
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = GoldTint,
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Outlined.Campaign, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(22.dp))
                        Text(strings.admobSetupTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = if (isEn) {
                            "• Current Mode: TEST ONLY (${AdConfig.TEST_APP_ID})\n• Before live ads: Create an AdMob account, link your Google Play listing, verify app ownership & host app-ads.txt.\n• Privacy: Publish a Privacy Policy URL, complete Google Play Data Safety form, and enable Google UMP consent for EEA/UK users.\n• Note: Zero billing account is required to earn from AdMob. Replace test IDs in AdConfig.kt only after approval."
                        } else {
                            "• الوضع الحالي: تجريبي رسمي فقط (${AdConfig.TEST_APP_ID})\n• قبل تفعيل الإعلانات الحقيقية: أنشئ حساب Google AdMob، اربط التطبيق بمتجر Google Play، وثّق ملكية التطبيق وأضف ملف app-ads.txt.\n• الخصوصية: انشر رابط سياسة خصوصية، املأ نموذج Data Safety في Google Play، وفعّل UMP لمستخدمي أوروبا وبريطانيا.\n• ملاحظة: لا يلزم أي حساب فوترة مدفوع للربح من AdMob. استبدل المعرفات التجريبية داخل AdConfig.kt بعد الموافقة فقط."
                        },
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun LocalStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
