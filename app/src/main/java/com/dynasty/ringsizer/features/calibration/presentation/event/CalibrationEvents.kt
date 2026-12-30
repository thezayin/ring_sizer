package com.dynasty.ringsizer.features.calibration.presentation.event

import com.dynasty.ringsizer.core.common.sizing.CalibrationReference

sealed interface CalibrationEvents {
    data class Initialized(
        val referenceType: CalibrationReference,
        val referenceSizeMm: Double,
        val currentWidthPx: Float,
        val screenWidthPx: Int,
        val screenDensityDpi: Int,
        val fallbackXdpi: Float,
        val initialPxPerMm: Double,
        val isCalibrated: Boolean
    ) : CalibrationEvents

    data class ReferenceSelected(val reference: CalibrationReference) : CalibrationEvents
    data class CustomWidthChanged(val text: String) : CalibrationEvents
    data object ObjectWidthUnitToggled : CalibrationEvents
    data class ObjectWidthPxChanged(val widthPx: Float) : CalibrationEvents
    data object ResetAdjustment : CalibrationEvents

    data object ShowSaving : CalibrationEvents
    data object HideSaving : CalibrationEvents
    data object ShowError : CalibrationEvents
    data object HideError : CalibrationEvents
    data object ShowScaleWarningDialog : CalibrationEvents
    data object HideScaleWarningDialog : CalibrationEvents

    data object ResetClick : CalibrationEvents
    data object ResetConfirm : CalibrationEvents
    data object ResetDismiss : CalibrationEvents
}