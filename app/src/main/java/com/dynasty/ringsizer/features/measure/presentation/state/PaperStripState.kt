package com.dynasty.ringsizer.features.measure.presentation.state

import com.dynasty.ringsizer.core.common.sizing.RingSizingMath
import com.dynasty.ringsizer.core.common.sizing.SizingConfig

data class PaperStripState(
    val isInitialized: Boolean = false,
    val isCalibrated: Boolean = false,
    val pxPerMm: Double = 0.0,
    val circumferenceMm: Double = 54.4,
    val dontShowStepsAgain: Boolean = false,
    val showUnlikelyDialog: Boolean = false,
    val showScreenChangedDialog: Boolean = false,
    val pendingDensityChange: Int = 0,
    val sizingConfig: SizingConfig = SizingConfig.DEFAULT
) {
    val diameterMm: Double
        get() = RingSizingMath.stripLengthToDiameterMm(circumferenceMm)

    val markerOffsetPx: Float
        get() = (circumferenceMm * pxPerMm).toFloat()

    val accuracyMm: Double
        get() = if (isCalibrated) sizingConfig.calibratedErrorMm
        else sizingConfig.estimatedErrorMm

    val isUnlikelyReading: Boolean
        get() = circumferenceMm < sizingConfig.usualMinCircumferenceMm ||
                circumferenceMm > sizingConfig.usualMaxCircumferenceMm

    val sliderMin: Double
        get() = sizingConfig.sliderMinCircumferenceMm

    val sliderMax: Double
        get() = sizingConfig.sliderMaxCircumferenceMm

    companion object {
        const val STEP_MM = 0.1
        const val HAPTIC_STEP_MM = 1.0
        const val RULER_MAX_MM = 120
    }
}