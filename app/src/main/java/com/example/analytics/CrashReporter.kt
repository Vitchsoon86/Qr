package com.example.analytics

import android.content.Context
import java.util.concurrent.atomic.AtomicBoolean

data class CrashLogState(
    val crashCount: Int = 0,
    val lastCrashTimestampMs: Long = 0L,
    val lastCrashSummary: String? = null,
)

/**
 * Privacy-conscious local crash logger.
 * Records ONLY anonymized exception class, top stack frame, and timestamp locally.
 * Zero personal data, zero QR payloads, zero network transmission.
 */
object CrashReporter {
    private const val PREFS_NAME = "qr_art_ai_crash_log"
    private const val KEY_CRASH_COUNT = "crash_count"
    private const val KEY_LAST_TS = "last_crash_ts"
    private const val KEY_LAST_SUMMARY = "last_crash_summary"

    private val installed = AtomicBoolean(false)

    fun install(context: Context) {
        if (!installed.compareAndSet(false, true)) return
        val appContext = context.applicationContext
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching {
                recordCrash(appContext, throwable, thread.name)
            }
            previousHandler?.uncaughtException(thread, throwable)
        }
    }

    fun recordCrash(
        context: Context,
        throwable: Throwable,
        threadName: String = Thread.currentThread().name,
        nowMs: Long = System.currentTimeMillis(),
    ) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val topFrame = throwable.stackTrace.firstOrNull()?.let { frame ->
            "${frame.className.substringAfterLast('.')}.${frame.methodName}:${frame.lineNumber}"
        } ?: "unknown"
        val summary = "${throwable.javaClass.simpleName} at $topFrame (thread=$threadName)"
        val nextCount = prefs.getInt(KEY_CRASH_COUNT, 0) + 1
        prefs.edit()
            .putInt(KEY_CRASH_COUNT, nextCount)
            .putLong(KEY_LAST_TS, nowMs)
            .putString(KEY_LAST_SUMMARY, summary)
            .commit()
    }

    fun readState(context: Context): CrashLogState {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return CrashLogState(
            crashCount = prefs.getInt(KEY_CRASH_COUNT, 0),
            lastCrashTimestampMs = prefs.getLong(KEY_LAST_TS, 0L),
            lastCrashSummary = prefs.getString(KEY_LAST_SUMMARY, null),
        )
    }

    fun clear(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
    }
}
