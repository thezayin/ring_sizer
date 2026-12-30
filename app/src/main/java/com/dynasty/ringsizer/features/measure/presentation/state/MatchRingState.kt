package com.dynasty.ringsizer.features.measure.presentation.state

import com.dynasty.ringsizer.core.common.sizing.RingSizingMath
import com.dynasty.ringsizer.core.common.sizing.SizingConfig

data class MatchRingState(
    val isInitialized: Boolean = false,
    val isCalibrated: Boolean = false,
    val pxPerMm: Double = 0.0,
    val diameterMm: Double = RingSizingMath.DEFAULT_DIAMETER_MM,
    val showUnlikelyDialog: Boolean = false,
    val showKeypad: Boolean = false,
    val showScreenChangedDialog: Boolean = false,
    val pendingDensityChange: Int = 0,
    val sizingConfig: SizingConfig = SizingConfig.DEFAULT
) {
    val circleDiameterPx: Float
        get() = (diameterMm * pxPerMm).toFloat()

    val accuracyMm: Double
        get() = if (isCalibrated) sizingConfig.calibratedErrorMm
        else sizingConfig.estimatedErrorMm

    val isUnlikelyReading: Boolean
        get() = diameterMm < sizingConfig.usualMinDiameterMm ||
                diameterMm > sizingConfig.usualMaxDiameterMm

    val sliderMin: Double
        get() = sizingConfig.sliderMinDiameterMm

    val sliderMax: Double
        get() = sizingConfig.sliderMaxDiameterMm

    companion object {
        const val STEP_MM = 0.1
        const val HAPTIC_STEP_MM = 0.5
    }
}