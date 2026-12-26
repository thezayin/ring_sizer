package com.dynasty.ringsizer.core.remoteconfig.data.repository

import com.dynasty.ringsizer.BuildConfig
import com.dynasty.ringsizer.core.common.sizing.SizingConfig
import com.dynasty.ringsizer.core.remoteconfig.domain.model.RemoteConfigValues
import com.dynasty.ringsizer.core.remoteconfig.domain.model.toSizingConfig
import com.dynasty.ringsizer.core.remoteconfig.domain.repository.RemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import timber.log.Timber

class FirebaseRemoteConfigImpl : RemoteConfig {

    private val remoteConfig: FirebaseRemoteConfig = FirebaseRemoteConfig.getInstance()

    private val _values = MutableStateFlow(RemoteConfigValues.DEFAULT)
    override val values: StateFlow<RemoteConfigValues> = _values.asStateFlow()

    private val _sizingConfig = MutableStateFlow(SizingConfig.DEFAULT)
    override val sizingConfig: StateFlow<SizingConfig> = _sizingConfig.asStateFlow()

    init {
        val settings = FirebaseRemoteConfigSettings.Builder()
            .setMinimumFetchIntervalInSeconds(
                if (BuildConfig.DEBUG) 0L else DEFAULT_FETCH_INTERVAL_SECONDS
            )
            .build()

        remoteConfig.setConfigSettingsAsync(settings)
        remoteConfig.setDefaultsAsync(DEFAULTS)

        publish(RemoteConfigValues.DEFAULT)
    }

    override suspend fun fetchAndActivate(): Boolean {
        return try {
            val activated = remoteConfig.fetchAndActivate().await()
            publish(readValues())
            Timber.tag("RemoteConfig")
                .d("fetchAndActivate=%s values=%s", activated, _values.value)
            activated
        } catch (e: Exception) {
            Timber.tag("RemoteConfig")
                .w(e, "Failed to fetch remote config; keeping current values")
            false
        }
    }

    private fun publish(newValues: RemoteConfigValues) {
        _values.value = newValues
        _sizingConfig.value = newValues.toSizingConfig()
    }

    private fun readValues(): RemoteConfigValues {
        val calibratedError = getDouble(
            KEY_CALIBRATED_ERROR_MM,
            RemoteConfigValues.DEFAULT_CALIBRATED_ERROR_MM
        )
        val estimatedError = getDouble(
            KEY_ESTIMATED_ERROR_MM,
            RemoteConfigValues.DEFAULT_ESTIMATED_ERROR_MM
        )
        val usualMinDiameter = getDouble(
            KEY_USUAL_MIN_DIAMETER_MM,
            RemoteConfigValues.DEFAULT_USUAL_MIN_DIAMETER_MM
        )
        val usualMaxDiameter = getDouble(
            KEY_USUAL_MAX_DIAMETER_MM,
            RemoteConfigValues.DEFAULT_USUAL_MAX_DIAMETER_MM
        )
        val usualMinCircumference = getDouble(
            KEY_USUAL_MIN_CIRCUMFERENCE_MM,
            RemoteConfigValues.DEFAULT_USUAL_MIN_CIRCUMFERENCE_MM
        )
        val usualMaxCircumference = getDouble(
            KEY_USUAL_MAX_CIRCUMFERENCE_MM,
            RemoteConfigValues.DEFAULT_USUAL_MAX_CIRCUMFERENCE_MM
        )
        val enableGiftMode = getBoolean(
            KEY_ENABLE_GIFT_MODE,
            RemoteConfigValues.DEFAULT_ENABLE_GIFT_MODE
        )
        val enablePaperStrip = getBoolean(
            KEY_ENABLE_PAPER_STRIP,
            RemoteConfigValues.DEFAULT_ENABLE_PAPER_STRIP
        )
        val enablePdfExport = getBoolean(
            KEY_ENABLE_PDF_EXPORT,
            RemoteConfigValues.DEFAULT_ENABLE_PDF_EXPORT
        )
        val feedbackEmail = runCatching {
            remoteConfig.getString(KEY_FEEDBACK_EMAIL)
        }.getOrNull().orEmpty()
        val privacyPolicyUrl = runCatching {
            remoteConfig.getString(KEY_PRIVACY_POLICY_URL)
        }.getOrNull().orEmpty()
        val termsAndConditionsUrl = runCatching {
            remoteConfig.getString(KEY_TERMS_AND_CONDITIONS_URL)
        }.getOrNull().orEmpty()

        return RemoteConfigValues(
            calibratedErrorMm = calibratedError,
            estimatedErrorMm = estimatedError,
            usualMinDiameterMm = usualMinDiameter,
            usualMaxDiameterMm = usualMaxDiameter,
            usualMinCircumferenceMm = usualMinCircumference,
            usualMaxCircumferenceMm = usualMaxCircumference,
            enableGiftMode = enableGiftMode,
            enablePaperStrip = enablePaperStrip,
            enablePdfExport = enablePdfExport,
            feedbackEmail = feedbackEmail,
            privacyPolicyUrl = privacyPolicyUrl,
            termsAndConditionsUrl = termsAndConditionsUrl
        )
    }

    private fun getBoolean(key: String, default: Boolean): Boolean {
        return runCatching { remoteConfig.getBoolean(key) }.getOrDefault(default)
    }

    private fun getDouble(key: String, default: Double): Double {
        return runCatching { remoteConfig.getDouble(key) }.getOrDefault(default)
    }

    companion object {
        private const val DEFAULT_FETCH_INTERVAL_SECONDS = 3600L

        const val KEY_CALIBRATED_ERROR_MM = "calibrated_error_mm"
        const val KEY_ESTIMATED_ERROR_MM = "estimated_error_mm"
        const val KEY_USUAL_MIN_DIAMETER_MM = "usual_min_diameter_mm"
        const val KEY_USUAL_MAX_DIAMETER_MM = "usual_max_diameter_mm"
        const val KEY_USUAL_MIN_CIRCUMFERENCE_MM = "usual_min_circumference_mm"
        const val KEY_USUAL_MAX_CIRCUMFERENCE_MM = "usual_max_circumference_mm"
        const val KEY_ENABLE_GIFT_MODE = "enable_gift_mode"
        const val KEY_ENABLE_PAPER_STRIP = "enable_paper_strip"
        const val KEY_ENABLE_PDF_EXPORT = "enable_pdf_export"
        const val KEY_FEEDBACK_EMAIL = "feedback_email"
        const val KEY_PRIVACY_POLICY_URL = "privacy_policy_url"
        const val KEY_TERMS_AND_CONDITIONS_URL = "terms_and_conditions_url"

        private val DEFAULTS: Map<String, Any> = mapOf(
            KEY_CALIBRATED_ERROR_MM to RemoteConfigValues.DEFAULT_CALIBRATED_ERROR_MM,
            KEY_ESTIMATED_ERROR_MM to RemoteConfigValues.DEFAULT_ESTIMATED_ERROR_MM,
            KEY_USUAL_MIN_DIAMETER_MM to RemoteConfigValues.DEFAULT_USUAL_MIN_DIAMETER_MM,
            KEY_USUAL_MAX_DIAMETER_MM to RemoteConfigValues.DEFAULT_USUAL_MAX_DIAMETER_MM,
            KEY_USUAL_MIN_CIRCUMFERENCE_MM to RemoteConfigValues.DEFAULT_USUAL_MIN_CIRCUMFERENCE_MM,
            KEY_USUAL_MAX_CIRCUMFERENCE_MM to RemoteConfigValues.DEFAULT_USUAL_MAX_CIRCUMFERENCE_MM,
            KEY_ENABLE_GIFT_MODE to RemoteConfigValues.DEFAULT_ENABLE_GIFT_MODE,
            KEY_ENABLE_PAPER_STRIP to RemoteConfigValues.DEFAULT_ENABLE_PAPER_STRIP,
            KEY_ENABLE_PDF_EXPORT to RemoteConfigValues.DEFAULT_ENABLE_PDF_EXPORT,
            KEY_FEEDBACK_EMAIL to RemoteConfigValues.DEFAULT_FEEDBACK_EMAIL,
            KEY_PRIVACY_POLICY_URL to RemoteConfigValues.DEFAULT_PRIVACY_POLICY_URL,
            KEY_TERMS_AND_CONDITIONS_URL to RemoteConfigValues.DEFAULT_TERMS_AND_CONDITIONS_URL
        )
    }
}