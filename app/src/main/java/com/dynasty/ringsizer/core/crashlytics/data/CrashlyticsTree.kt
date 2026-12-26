package com.dynasty.ringsizer.core.crashlytics.data

import android.util.Log
import com.dynasty.ringsizer.core.crashlytics.domain.repository.CrashReporter
import timber.log.Timber

/**
 * A [Timber.Tree] that forwards WARN and above to Crashlytics.
 *
 * INFO and DEBUG are dropped here — they still reach logcat through
 * [Timber.DebugTree] in debug builds. Anything at WARN, ERROR or ASSERT
 * is logged as a breadcrumb, and any attached [Throwable] is recorded
 * as a non-fatal exception.
 */
class CrashlyticsTree(
    private val crashReporter: CrashReporter
) : Timber.Tree() {

    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        if (priority < Log.WARN) return

        val entry = if (tag.isNullOrBlank()) message else "[$tag] $message"
        crashReporter.log(entry)
        t?.let { crashReporter.recordException(it) }
    }
}