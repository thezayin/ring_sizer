package com.dynasty.ringsizer.core.common.export

import com.dynasty.ringsizer.core.common.sizing.BandWidth
import com.dynasty.ringsizer.core.common.sizing.MeasureMethod
import kotlinx.serialization.Serializable

@Serializable
data class InlineResultData(
    val diameterMm: Double,
    val isCalibrated: Boolean,
    val method: MeasureMethod,
    val accuracyMm: Double,
    val bandWidth: BandWidth = BandWidth.NARROW
)