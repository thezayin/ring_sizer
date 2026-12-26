package com.dynasty.ringsizer.core.crashlytics.data

import com.dynasty.ringsizer.core.database.dao.SavedSizeDao
import com.dynasty.ringsizer.core.datastore.domain.model.AppSettings
import com.dynasty.ringsizer.core.datastore.domain.model.CalibrationData
import com.dynasty.ringsizer.core.datastore.domain.repository.PreferencesRepository
import com.dynasty.ringsizer.core.crashlytics.domain.repository.CrashReporter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Keeps Crashlytics custom keys in sync with the app state.
 *
 * Static keys (version, build type) are set once in [start].
 * Dynamic keys mirror the analytics user properties so every
 * crash report carries the same context as every analytics event.
 *
 * All keys use lowercase string values for consistency with the
 * Firebase dashboards.
 */
class CrashContextSynchronizer(
    private val crashReporter: CrashReporter,
    private val preferencesRepository: PreferencesRepository,
    private val savedSizeDao: SavedSizeDao,
    private val appVersion: String,
    private val buildType: String
) {

    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var job: Job? = null

    fun start() {
        if (job != null) return

        // Static keys — set once, never change during the process lifetime.
        crashReporter.setCustomKey(KEY_APP_VERSION, appVersion)
        crashReporter.setCustomKey(KEY_BUILD_TYPE, buildType)

        // Dynamic keys — observed from repositories.
        job = scope.launch {
            runCatching {
                combine(
                    preferencesRepository.settings,
                    preferencesRepository.calibration,
                    savedSizeDao.observeCount()
                ) { settings, calibration, savedCount ->
                    Context(settings, calibration, savedCount)
                }.collect { context ->
                    applyDynamicKeys(context)
                }
            }.onFailure { e ->
                Timber.tag("CrashContext").w(e, "Failed to sync crash context")
            }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
    }

    private fun applyDynamicKeys(context: Context) {
        crashReporter.setCustomKey(
            KEY_CALIBRATION_STATUS,
            if (context.calibration.isCalibrated) "calibrated" else "estimated"
        )
        crashReporter.setCustomKey(
            KEY_DEFAULT_SIZE_SYSTEM,
            context.settings.defaultSizeSystem.name.lowercase()
        )
        crashReporter.setCustomKey(
            KEY_MEASUREMENT_UNIT,
            context.settings.units.name.lowercase()
        )
        crashReporter.setCustomKey(
            KEY_THEME_MODE,
            context.settings.themeMode.name.lowercase()
        )
        crashReporter.setCustomKey(
            KEY_SAVED_SIZE_BUCKET,
            bucketize(context.savedCount)
        )
    }

    private fun bucketize(count: Int): String = when {
        count <= 0 -> "0"
        count <= 3 -> "1-3"
        count <= 10 -> "4-10"
        else -> "11+"
    }

    private data class Context(
        val settings: AppSettings,
        val calibration: CalibrationData,
        val savedCount: Int
    )

    companion object {
        private const val KEY_APP_VERSION = "app_version"
        private const val KEY_BUILD_TYPE = "build_type"
        private const val KEY_CALIBRATION_STATUS = "calibration_status"
        private const val KEY_DEFAULT_SIZE_SYSTEM = "default_size_system"
        private const val KEY_MEASUREMENT_UNIT = "measurement_unit"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_SAVED_SIZE_BUCKET = "saved_size_bucket"
    }
}