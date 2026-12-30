package com.dynasty.ringsizer.features.measure.presentation.event

import com.dynasty.ringsizer.core.common.sizing.SizingConfig

sealed interface PaperStripEvents {
    data class CalibrationLoaded(
        val pxPerMm: Double,
        val isCalibrated: Boolean,
        val sizingConfig: SizingConfig
    ) : PaperStripEvents

    data class CircumferenceChanged(val circumferenceMm: Double) : PaperStripEvents
    data class DontShowStepsChanged(val checked: Boolean) : PaperStripEvents
    data class SkipStepsLoaded(val skip: Boolean) : PaperStripEvents
    data object ShowUnlikelyDialog : PaperStripEvents
    data object HideUnlikelyDialog : PaperStripEvents

    data class ScreenChangedDetected(val newDensity: Int) : PaperStripEvents
    data object ScreenChangedDismiss : PaperStripEvents
    data object ScreenChangedCalibrate : PaperStripEvents
}