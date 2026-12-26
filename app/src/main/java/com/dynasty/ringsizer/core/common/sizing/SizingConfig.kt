package com.dynasty.ringsizer.core.common.sizing

/**
 * Single source of truth for every number the sizing engine needs:
 * error margins and the valid ranges for both measuring methods.
 *
 * - Diameter values are used by the "match a ring" method.
 * - Circumference values are used by the "paper strip" method.
 *
 * Two ranges exist for each measure:
 * - `usual*` — the threshold at which an "unlikely reading" is flagged.
 * - `slider*` — the track bounds of the slider, deliberately wider than
 *   `usual*` so the user can overshoot and see the dialog.
 *
 * Remote Config overrides these values at app start. [DEFAULT] is used
 * until the first Remote Config fetch completes.
 */
data class SizingConfig(
    val calibratedErrorMm: Double = DEFAULT_CALIBRATED_ERROR_MM,
    val estimatedErrorMm: Double = DEFAULT_ESTIMATED_ERROR_MM,
    val usualMinDiameterMm: Double = DEFAULT_USUAL_MIN_DIAMETER_MM,
    val usualMaxDiameterMm: Double = DEFAULT_USUAL_MAX_DIAMETER_MM,
    val sliderMinDiameterMm: Double = DEFAULT_SLIDER_MIN_DIAMETER_MM,
    val sliderMaxDiameterMm: Double = DEFAULT_SLIDER_MAX_DIAMETER_MM,
    val usualMinCircumferenceMm: Double = DEFAULT_USUAL_MIN_CIRCUMFERENCE_MM,
    val usualMaxCircumferenceMm: Double = DEFAULT_USUAL_MAX_CIRCUMFERENCE_MM,
    val sliderMinCircumferenceMm: Double = DEFAULT_SLIDER_MIN_CIRCUMFERENCE_MM,
    val sliderMaxCircumferenceMm: Double = DEFAULT_SLIDER_MAX_CIRCUMFERENCE_MM
) {
    init {
        require(calibratedErrorMm > 0.0) { "calibratedErrorMm must be > 0" }
        require(estimatedErrorMm > 0.0) { "estimatedErrorMm must be > 0" }
        require(estimatedErrorMm >= calibratedErrorMm) {
            "estimatedErrorMm ($estimatedErrorMm) must be >= calibratedErrorMm ($calibratedErrorMm)"
        }
        require(sliderMinDiameterMm <= usualMinDiameterMm) {
            "sliderMinDiameterMm ($sliderMinDiameterMm) must be <= usualMinDiameterMm ($usualMinDiameterMm)"
        }
        require(usualMinDiameterMm < usualMaxDiameterMm) {
            "usualMinDiameterMm ($usualMinDiameterMm) must be < usualMaxDiameterMm ($usualMaxDiameterMm)"
        }
        require(usualMaxDiameterMm <= sliderMaxDiameterMm) {
            "usualMaxDiameterMm ($usualMaxDiameterMm) must be <= sliderMaxDiameterMm ($sliderMaxDiameterMm)"
        }
        require(sliderMinCircumferenceMm <= usualMinCircumferenceMm) {
            "sliderMinCircumferenceMm ($sliderMinCircumferenceMm) must be <= usualMinCircumferenceMm ($usualMinCircumferenceMm)"
        }
        require(usualMinCircumferenceMm < usualMaxCircumferenceMm) {
            "usualMinCircumferenceMm ($usualMinCircumferenceMm) must be < usualMaxCircumferenceMm ($usualMaxCircumferenceMm)"
        }
        require(usualMaxCircumferenceMm <= sliderMaxCircumferenceMm) {
            "usualMaxCircumferenceMm ($usualMaxCircumferenceMm) must be <= sliderMaxCircumferenceMm ($sliderMaxCircumferenceMm)"
        }
    }

    companion object {
        const val DEFAULT_CALIBRATED_ERROR_MM = 0.3
        const val DEFAULT_ESTIMATED_ERROR_MM = 1.0
        const val DEFAULT_USUAL_MIN_DIAMETER_MM = 12.4
        const val DEFAULT_USUAL_MAX_DIAMETER_MM = 24.0
        const val DEFAULT_SLIDER_MIN_DIAMETER_MM = 10.0
        const val DEFAULT_SLIDER_MAX_DIAMETER_MM = 27.0
        const val DEFAULT_USUAL_MIN_CIRCUMFERENCE_MM = 39.0
        const val DEFAULT_USUAL_MAX_CIRCUMFERENCE_MM = 76.0
        const val DEFAULT_SLIDER_MIN_CIRCUMFERENCE_MM = 32.0
        const val DEFAULT_SLIDER_MAX_CIRCUMFERENCE_MM = 90.0

        val DEFAULT = SizingConfig()
    }
}