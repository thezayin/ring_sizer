package com.dynasty.ringsizer.features.tools.presentation.converter.event

import com.dynasty.ringsizer.core.common.sizing.SizeSystem

sealed interface ConverterEvents {
    data class SystemSelected(val system: SizeSystem) : ConverterEvents
    data class Step(val deltaUs: Double) : ConverterEvents
    data object CopyClick : ConverterEvents
    data object SnackbarShown : ConverterEvents
    data object FullChartClick : ConverterEvents
    data object FullChartDismiss : ConverterEvents
}