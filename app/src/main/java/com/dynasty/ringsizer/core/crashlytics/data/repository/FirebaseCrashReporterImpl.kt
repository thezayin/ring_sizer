package com.dynasty.ringsizer.core.crashlytics.data.repository

import com.dynasty.ringsizer.core.crashlytics.domain.repository.CrashReporter
import com.google.firebase.crashlytics.FirebaseCrashlytics

/**
 * Thin wrapper over FirebaseCrashlytics.
 *
 * This class deliberately does NOT call [Timber] — the [com.dynasty.ringsizer.core.crashlytics.data.CrashlyticsTree]
 * is the sole bridge from Timber logs to Crashlytics. Calling Timber here
 * would re-trigger the tree and recurse forever.
 */
class FirebaseCrashReporterImpl : CrashReporter {

    private val crashlytics: FirebaseCrashlytics = FirebaseCrashlytics.getInstance()

    override fun log(message: String) {
        crashlytics.log(message)
    }

    override fun recordException(throwable: Throwable) {
        crashlytics.recordException(throwable)
    }

    override fun setCustomKey(key: String, value: String) {
        crashlytics.setCustomKey(key, value)
    }

    override fun setCustomKey(key: String, value: Boolean) {
        crashlytics.setCustomKey(key, value)
    }

    override fun setCustomKey(key: String, value: Int) {
        crashlytics.setCustomKey(key, value)
    }

    override fun setCustomKey(key: String, value: Double) {
        crashlytics.setCustomKey(key, value)
    }
}