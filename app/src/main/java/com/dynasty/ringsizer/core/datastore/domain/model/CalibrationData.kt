package com.dynasty.ringsizer.core.datastore.domain.model

import com.dynasty.ringsizer.core.common.sizing.CalibrationReference

data class CalibrationData(
    val pxPerMm: Double? = null,
    val referenceType: CalibrationReference = CalibrationReference.PAYMENT_CARD,
    val referenceSizeMm: Double = CalibrationReference.PAYMENT_CARD.widthMm,
    val calibratedAtMillis: Long? = null,
    val screenWidthPx: Int = 0,
    val screenDensityDpi: Int = 0
) {
    val isCalibrated: Boolean
        get() = pxPerMm != null && pxPerMm > 0.0
}