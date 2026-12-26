package com.dynasty.ringsizer.core.remoteconfig.domain.model

import com.dynasty.ringsizer.core.common.sizing.SizingConfig
import timber.log.Timber

data class RemoteConfigValues(
    val calibratedErrorMm: Double = DEFAULT_CALIBRATED_ERROR_MM,
    val estimatedErrorMm: Double = DEFAULT_ESTIMATED_ERROR_MM,
    val usualMinDiameterMm: Double = DEFAULT_USUAL_MIN_DIAMETER_MM,
    val usualMaxDiameterMm: Double = DEFAULT_USUAL_MAX_DIAMETER_MM,
    val usualMinCircumferenceMm: Double = DEFAULT_USUAL_MIN_CIRCUMFERENCE_MM,
    val usualMaxCircumferenceMm: Double = DEFAULT_USUAL_MAX_CIRCUMFERENCE_MM,
    val enableGiftMode: Boolean = DEFAULT_ENABLE_GIFT_MODE,
    val enablePaperStrip: Boolean = DEFAULT_ENABLE_PAPER_STRIP,
    val enablePdfExport: Boolean = DEFAULT_ENABLE_PDF_EXPORT,
    val feedbackEmail: String = DEFAULT_FEEDBACK_EMAIL,
    val privacyPolicyUrl: String = DEFAULT_PRIVACY_POLICY_URL,
    val termsAndConditionsUrl: String = DEFAULT_TERMS_AND_CONDITIONS_URL
) {

    companion object {
        const val DEFAULT_CALIBRATED_ERROR_MM = 0.3
        const val DEFAULT_ESTIMATED_ERROR_MM = 1.0
        const val DEFAULT_USUAL_MIN_DIAMETER_MM = 12.4
        const val DEFAULT_USUAL_MAX_DIAMETER_MM = 24.0
        const val DEFAULT_USUAL_MIN_CIRCUMFERENCE_MM = 39.0
        const val DEFAULT_USUAL_MAX_CIRCUMFERENCE_MM = 76.0
        const val DEFAULT_ENABLE_GIFT_MODE = true
        const val DEFAULT_ENABLE_PAPER_STRIP = true
        const val DEFAULT_ENABLE_PDF_EXPORT = true
        const val DEFAULT_FEEDBACK_EMAIL = "zainshahid4950@gmail.com"
        const val DEFAULT_PRIVACY_POLICY_URL = "https://ringsizer.blogspot.com/2026/12/privacy-policy.html"
        const val DEFAULT_TERMS_AND_CONDITIONS_URL = "https://ringsizer.blogspot.com/2026/12/terms-and-conditions.html"

        val DEFAULT = RemoteConfigValues()
    }
}

fun RemoteConfigValues.toSizingConfig(): SizingConfig = runCatching {
    SizingConfig(
        calibratedErrorMm = calibratedErrorMm,
        estimatedErrorMm = estimatedErrorMm,
        usualMinDiameterMm = usualMinDiameterMm,
        usualMaxDiameterMm = usualMaxDiameterMm,
        usualMinCircumferenceMm = usualMinCircumferenceMm,
        usualMaxCircumferenceMm = usualMaxCircumferenceMm
    )
}.getOrElse { e ->
    Timber.tag("RemoteConfig")
        .w(e, "Invalid sizing values from Remote Config; falling back to defaults")
    SizingConfig.DEFAULT
}