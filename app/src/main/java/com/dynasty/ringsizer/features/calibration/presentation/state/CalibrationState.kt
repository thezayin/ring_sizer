package com.dynasty.ringsizer.features.calibration.presentation.state

import com.dynasty.ringsizer.core.common.sizing.CalibrationReference

data class CalibrationState(
    val isInitialized: Boolean = false,
    val isCalibrated: Boolean = false,
    val isSaving: Boolean = false,
    val isError: Boolean = false,
    val selectedReference: CalibrationReference = CalibrationReference.PAYMENT_CARD,
    val customWidthInput: String = "85.6",
    val isCustomWidthInInches: Boolean = false,
    val objectWidthPx: Float = 0f,
    val initialObjectWidthPx: Float = 0f,
    val screenWidthPx: Int = 0,
    val screenDensityDpi: Int = 0,
    val fallbackXdpi: Float = 0f,
    val initialPxPerMm: Double = 0.0,
    val hasAdjusted: Boolean = false,
    val showScaleWarningDialog: Boolean = false,
    val showResetDialog: Boolean = false
) {
    val activeReferenceMm: Double
        get() {
            if (selectedReference == CalibrationReference.KNOWN_OBJECT) {
                val typed = customWidthInput.toDoubleOrNull()?.takeIf { it > 0.0 } ?: 0.0
                return if (isCustomWidthInInches) typed * 25.4 else typed
            }
            return selectedReference.widthMm
        }

    val pxPerMm: Double
        get() = if (activeReferenceMm > 0.0 && objectWidthPx > 0f) {
            objectWidthPx / activeReferenceMm
        } else {
            0.0
        }

    val verificationLinePx: Float
        get() = (50.0 * pxPerMm).toFloat()

    val isScaleUnusual: Boolean
        get() = pxPerMm > 0.0 && (pxPerMm < 6.0 || pxPerMm > 26.0)

    val canSave: Boolean
        get() = hasAdjusted && activeReferenceMm > 0.0 && objectWidthPx > 0f && !isSaving
}