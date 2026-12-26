package com.dynasty.ringsizer.core.datastore.data

import android.content.Context
import com.dynasty.ringsizer.core.analytics.domain.model.AnalyticsEvent
import com.dynasty.ringsizer.core.analytics.domain.repository.Analytics
import com.dynasty.ringsizer.core.datastore.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.first
import timber.log.Timber

/**
 * Runs at app start. If the device's display density has changed since
 * calibration was saved, the calibration is cleared and the next Home
 * visit shows the "Not calibrated" banner.
 *
 * Only [screenDensityDpi] is compared — screen width changes on rotation
 * but px/mm is orientation-independent, so rotation is not a change.
 */
class ScreenConfigChangeDetector(
    private val context: Context,
    private val preferencesRepository: PreferencesRepository,
    private val analytics: Analytics
) {
    suspend fun detectAndClearIfChanged() {
        val calibration = runCatching { preferencesRepository.calibration.first() }
            .getOrNull() ?: return

        if (!calibration.isCalibrated) return
        if (calibration.screenDensityDpi == 0) return  // older calibration without density

        val currentDensity = context.resources.displayMetrics.densityDpi
        if (currentDensity != calibration.screenDensityDpi) {
            Timber.tag("ScreenConfig").d(
                "Density changed %d → %d, clearing calibration",
                calibration.screenDensityDpi,
                currentDensity
            )
            preferencesRepository.clearCalibration()
            analytics.logEvent(AnalyticsEvent.ScreenConfigChangedDetected)
        }
    }
}