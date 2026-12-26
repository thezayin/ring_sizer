package com.dynasty.ringsizer.features.tools.presentation.widthguide.state

import com.dynasty.ringsizer.core.common.sizing.BandWidth
import com.dynasty.ringsizer.core.common.sizing.RingSizingMath

data class WidthGuideState(
    val isInitialized: Boolean = false,
    val widthMm: Double = DEFAULT_WIDTH_MM,
    val baseUsSize: Double = DEFAULT_BASE_US
) {
    val bandWidth: BandWidth
        get() = when {
            widthMm < MEDIUM_MIN_MM -> BandWidth.NARROW
            widthMm < WIDE_MIN_MM -> BandWidth.MEDIUM
            else -> BandWidth.WIDE
        }

    val baseUsLabel: String
        get() = RingSizingMath.formatFraction(baseUsSize)

    val suggestedUsLabel: String
        get() = RingSizingMath.suggestedUsForBandWidth(baseUsSize, bandWidth)

    companion object {
        const val MIN_WIDTH_MM = 2.0
        const val MAX_WIDTH_MM = 8.0
        const val STEP_MM = 0.5
        const val DEFAULT_WIDTH_MM = 6.0
        const val DEFAULT_BASE_US = 7.0

        private const val MEDIUM_MIN_MM = 6.0
        private const val WIDE_MIN_MM = 8.0
    }
}