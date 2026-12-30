package com.dynasty.ringsizer.features.measure.presentation.event

import com.dynasty.ringsizer.core.common.sizing.SizingConfig

sealed interface MatchRingEvents {
    data class CalibrationLoaded(
        val pxPerMm: Double,
        val isCalibrated: Boolean,
        val lastDiameterMm: Double,
        val sizingConfig: SizingConfig
    ) : MatchRingEvents

    data class DiameterChanged(val diameterMm: Double) : MatchRingEvents
    data class PinchZoom(val zoomFactor: Float) : MatchRingEvents

    data object ShowUnlikelyDialog : MatchRingEvents
    data object HideUnlikelyDialog : MatchRingEvents
    data object ShowKeypad : MatchRingEvents
    data object HideKeypad : MatchRingEvents
    data class KeypadConfirmed(val diameterMm: Double) : MatchRingEvents

    data class ScreenChangedDetected(val newDensity: Int) : MatchRingEvents
    data object ScreenChangedDismiss : MatchRingEvents
    data object ScreenChangedCalibrate : MatchRingEvents
}