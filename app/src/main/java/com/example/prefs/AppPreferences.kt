package com.example.prefs

import android.content.Context
import com.example.analytics.CrashLogState
import com.example.analytics.CrashReporter
import java.util.Locale

enum class AppLanguage(val code: String, val label: String) {
    AR("ar", "العربية"),
    EN("en", "English"),
}

data class LocalAnalyticsStats(
    val qrGeneratedCount: Int = 0,
    val scansCompletedCount: Int = 0,
    val exportsCompletedCount: Int = 0,
    val rewardedBonusesCount: Int = 0,
    val adImpressionsCount: Int = 0,
    val isActiveToday: Boolean = false,
    val monthlyActiveDaysCount: Int = 0,
    val firstSeenEpochDay: Long = 0L,
    val daysSinceFirstSeen: Int = 0,
    val d7RetentionEligible: Boolean = false,
    val d7Retained: Boolean = false,
    val d30RetentionEligible: Boolean = false,
    val d30Retained: Boolean = false,
    val deviceCountryCode: String = "EG",
    val crashLog: CrashLogState = CrashLogState(),
)

data class AppPrefsState(
    val language: AppLanguage = AppLanguage.AR,
    val consentDecided: Boolean = false,
    val personalizedAdsAllowed: Boolean = false,
    val analytics: LocalAnalyticsStats = LocalAnalyticsStats(),
)

/**
 * Privacy-friendly on-device preferences & aggregate usage metrics.
 * Zero personal data, zero device identifiers, zero cloud transmission.
 *
 * Note on multi-user reporting:
 * Single-device metrics track local activity days (DAU/MAU proxy), D7/D30 retention
 * milestones, QR generations, successful scans, ad impressions, and local crashes.
 * Cross-user DAU/MAU, aggregate cohort retention, and real estimated ad revenue by
 * country MUST come from Google AdMob / Play Console reporting dashboards.
 */
class AppPreferences(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(todayEpochDay: Long = currentEpochDay()): AppPrefsState {
        val langCode = prefs.getString(KEY_LANG, AppLanguage.AR.code)
        val firstSeen = prefs.getLong(KEY_FIRST_SEEN_DAY, 0L)
        val activeDays = readActiveDays()
        val rolling30 = activeDays.count { day -> day in (todayEpochDay - 29L)..todayEpochDay }
        val daysElapsed = if (firstSeen > 0L) (todayEpochDay - firstSeen).coerceAtLeast(0L).toInt() else 0
        val d7Eligible = firstSeen > 0L && daysElapsed >= 7
        val d7Retained = d7Eligible && activeDays.any { it >= firstSeen + 7L }
        val d30Eligible = firstSeen > 0L && daysElapsed >= 30
        val d30Retained = d30Eligible && activeDays.any { it >= firstSeen + 30L }
        val country = Locale.getDefault().country.uppercase(Locale.US).ifBlank { "UNKNOWN" }

        return AppPrefsState(
            language = AppLanguage.entries.find { it.code == langCode } ?: AppLanguage.AR,
            consentDecided = prefs.getBoolean(KEY_CONSENT_DECIDED, false),
            personalizedAdsAllowed = prefs.getBoolean(KEY_PERSONALIZED_ADS, false),
            analytics = LocalAnalyticsStats(
                qrGeneratedCount = prefs.getInt(KEY_GEN_COUNT, 0),
                scansCompletedCount = prefs.getInt(KEY_SCAN_COUNT, 0),
                exportsCompletedCount = prefs.getInt(KEY_EXPORT_COUNT, 0),
                rewardedBonusesCount = prefs.getInt(KEY_REWARD_COUNT, 0),
                adImpressionsCount = prefs.getInt(KEY_AD_IMPRESSIONS, 0),
                isActiveToday = activeDays.contains(todayEpochDay),
                monthlyActiveDaysCount = rolling30,
                firstSeenEpochDay = firstSeen,
                daysSinceFirstSeen = daysElapsed,
                d7RetentionEligible = d7Eligible,
                d7Retained = d7Retained,
                d30RetentionEligible = d30Eligible,
                d30Retained = d30Retained,
                deviceCountryCode = country,
                crashLog = CrashReporter.readState(appContext),
            ),
        )
    }

    fun recordActiveDay(epochDay: Long = currentEpochDay()) {
        val firstSeen = prefs.getLong(KEY_FIRST_SEEN_DAY, 0L)
        val days = readActiveDays().toMutableSet()
        days.add(epochDay)
        // Retain only the last 90 days locally to keep preferences tiny
        val pruned = days.filter { it >= epochDay - 90L }.sorted()
        val editor = prefs.edit()
        if (firstSeen == 0L || epochDay < firstSeen) {
            editor.putLong(KEY_FIRST_SEEN_DAY, epochDay)
        }
        editor.putString(KEY_ACTIVE_DAYS, pruned.joinToString(","))
        editor.apply()
    }

    fun setLanguage(lang: AppLanguage) {
        prefs.edit().putString(KEY_LANG, lang.code).apply()
    }

    fun setConsent(personalizedAds: Boolean) {
        prefs.edit()
            .putBoolean(KEY_CONSENT_DECIDED, true)
            .putBoolean(KEY_PERSONALIZED_ADS, personalizedAds)
            .apply()
    }

    fun resetConsent() {
        prefs.edit()
            .putBoolean(KEY_CONSENT_DECIDED, false)
            .putBoolean(KEY_PERSONALIZED_ADS, false)
            .apply()
    }

    fun incrementGenerated() = bump(KEY_GEN_COUNT)
    fun incrementScans() = bump(KEY_SCAN_COUNT)
    fun incrementExports() = bump(KEY_EXPORT_COUNT)
    fun incrementRewardedBonus() = bump(KEY_REWARD_COUNT)
    fun incrementAdImpressions() = bump(KEY_AD_IMPRESSIONS)

    fun clearAnalytics() {
        prefs.edit()
            .putInt(KEY_GEN_COUNT, 0)
            .putInt(KEY_SCAN_COUNT, 0)
            .putInt(KEY_EXPORT_COUNT, 0)
            .putInt(KEY_REWARD_COUNT, 0)
            .putInt(KEY_AD_IMPRESSIONS, 0)
            .putString(KEY_ACTIVE_DAYS, "")
            .putLong(KEY_FIRST_SEEN_DAY, 0L)
            .apply()
    }

    fun clearCrashLogs() {
        CrashReporter.clear(appContext)
    }

    private fun readActiveDays(): Set<Long> {
        val raw = prefs.getString(KEY_ACTIVE_DAYS, "").orEmpty()
        if (raw.isBlank()) return emptySet()
        return raw.split(",")
            .mapNotNull { it.trim().toLongOrNull() }
            .toSet()
    }

    private fun bump(key: String) {
        prefs.edit().putInt(key, prefs.getInt(key, 0) + 1).apply()
    }

    companion object {
        private const val PREFS_NAME = "qr_art_ai_prefs"
        private const val KEY_LANG = "app_lang"
        private const val KEY_CONSENT_DECIDED = "consent_decided"
        private const val KEY_PERSONALIZED_ADS = "personalized_ads"
        private const val KEY_GEN_COUNT = "stat_gen"
        private const val KEY_SCAN_COUNT = "stat_scan"
        private const val KEY_EXPORT_COUNT = "stat_export"
        private const val KEY_REWARD_COUNT = "stat_reward"
        private const val KEY_AD_IMPRESSIONS = "stat_ad_impressions"
        private const val KEY_FIRST_SEEN_DAY = "stat_first_seen_day"
        private const val KEY_ACTIVE_DAYS = "stat_active_days"

        fun currentEpochDay(nowMs: Long = System.currentTimeMillis()): Long = nowMs / 86_400_000L
    }
}
