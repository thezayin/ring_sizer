package com.dynasty.ringsizer.features.tools.presentation.widthguide

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dynasty.ringsizer.core.analytics.domain.model.AnalyticsEvent
import com.dynasty.ringsizer.core.analytics.domain.repository.Analytics
import com.dynasty.ringsizer.core.common.sizing.RingSizeTable
import com.dynasty.ringsizer.core.common.sizing.RingSizingMath
import com.dynasty.ringsizer.features.tools.domain.usecase.GetLastDiameterUseCase
import com.dynasty.ringsizer.features.tools.presentation.widthguide.state.WidthGuideState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class WidthGuideViewModel(
    private val getLastDiameterUseCase: GetLastDiameterUseCase,
    private val analytics: Analytics
) : ViewModel() {

    private val _uiState = MutableStateFlow(WidthGuideState())
    val uiState = _uiState.asStateFlow()

    private var analyticsJob: Job? = null

    fun initialize() {
        if (_uiState.value.isInitialized) return

        viewModelScope.launch {
            val lastDiameter = runCatching { getLastDiameterUseCase() }
                .getOrDefault(RingSizingMath.DEFAULT_DIAMETER_MM)
            val baseUsRaw = RingSizingMath.diameterToUsRaw(lastDiameter)
            val baseUs = RingSizingMath.roundToQuarter(baseUsRaw)
                .coerceIn(RingSizeTable.MIN_US, RingSizeTable.MAX_US)

            _uiState.update {
                it.copy(
                    isInitialized = true,
                    baseUsSize = baseUs
                )
            }

            analytics.logEvent(AnalyticsEvent.ScreenView("width_guide"))
        }
    }

    fun onWidthChanged(newWidthMm: Double) {
        val rounded = (newWidthMm * 2.0).roundToInt() / 2.0
        val clamped = rounded.coerceIn(
            WidthGuideState.MIN_WIDTH_MM,
            WidthGuideState.MAX_WIDTH_MM
        )
        val state = _uiState.value
        if (clamped == state.widthMm) return

        _uiState.update { it.copy(widthMm = clamped) }

        analyticsJob?.cancel()
        analyticsJob = viewModelScope.launch {
            delay(ANALYTICS_DEBOUNCE_MS)
            analytics.logEvent(
                AnalyticsEvent.WidthGuideAdjusted(
                    widthMm = clamped,
                    baseUsSize = RingSizingMath.formatFraction(state.baseUsSize)
                )
            )
        }
    }

    fun onStep(deltaMm: Double) {
        onWidthChanged(_uiState.value.widthMm + deltaMm)
    }

    companion object {
        private const val ANALYTICS_DEBOUNCE_MS = 400L
    }
}