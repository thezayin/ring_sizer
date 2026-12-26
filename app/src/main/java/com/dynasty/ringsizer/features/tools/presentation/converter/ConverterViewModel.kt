package com.dynasty.ringsizer.features.tools.presentation.converter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dynasty.ringsizer.core.analytics.domain.model.AnalyticsEvent
import com.dynasty.ringsizer.core.analytics.domain.repository.Analytics
import com.dynasty.ringsizer.core.common.sizing.RingSizeTable
import com.dynasty.ringsizer.core.common.sizing.RingSizingMath
import com.dynasty.ringsizer.core.common.sizing.SizeSystem
import com.dynasty.ringsizer.features.tools.domain.usecase.GetDefaultSizeSystemUseCase
import com.dynasty.ringsizer.features.tools.presentation.converter.event.ConverterEvents
import com.dynasty.ringsizer.features.tools.presentation.converter.state.ConverterState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ConverterViewModel(
    private val getDefaultSizeSystemUseCase: GetDefaultSizeSystemUseCase,
    private val analytics: Analytics
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConverterState())
    val uiState = _uiState.asStateFlow()

    private fun handleEvent(event: ConverterEvents) {
        when (event) {
            is ConverterEvents.SystemSelected -> handleSystemSelected(event.system)
            is ConverterEvents.Step -> handleStep(event.deltaUs)
            ConverterEvents.CopyClick -> handleCopyClick()
            ConverterEvents.SnackbarShown -> _uiState.update {
                it.copy(showCopiedSnackbar = false)
            }
            ConverterEvents.FullChartClick -> handleFullChartClick()
            ConverterEvents.FullChartDismiss -> _uiState.update {
                it.copy(showFullChart = false)
            }
        }
    }

    fun initialize() {
        if (_uiState.value.isInitialized) return

        viewModelScope.launch {
            val defaultSystem = runCatching { getDefaultSizeSystemUseCase() }
                .getOrDefault(SizeSystem.US)
            val usSize = DEFAULT_US_SIZE
            val conversion = RingSizingMath.convertFromUs(usSize)

            _uiState.update {
                it.copy(
                    isInitialized = true,
                    selectedSystem = defaultSystem,
                    usSize = usSize,
                    conversion = conversion
                )
            }

            analytics.logEvent(AnalyticsEvent.ScreenView("converter"))
        }
    }

    fun onSystemSelected(system: SizeSystem) =
        handleEvent(ConverterEvents.SystemSelected(system))

    fun onStep(deltaUs: Double) = handleEvent(ConverterEvents.Step(deltaUs))

    fun onCopyClick() = handleEvent(ConverterEvents.CopyClick)

    fun onSnackbarShown() = handleEvent(ConverterEvents.SnackbarShown)

    fun onFullChartClick() = handleEvent(ConverterEvents.FullChartClick)

    fun onFullChartDismiss() = handleEvent(ConverterEvents.FullChartDismiss)

    private fun handleSystemSelected(system: SizeSystem) {
        val current = _uiState.value.selectedSystem
        if (current == system) return

        analytics.logEvent(
            AnalyticsEvent.ConverterSystemSelected(system = system.name.lowercase())
        )
        _uiState.update { it.copy(selectedSystem = system) }
    }

    private fun handleStep(deltaUs: Double) {
        val state = _uiState.value
        val newUs = (state.usSize + deltaUs)
            .coerceIn(RingSizeTable.MIN_US, RingSizeTable.MAX_US)
        if (newUs == state.usSize) return

        val conversion = RingSizingMath.convertFromUs(newUs)
        _uiState.update {
            it.copy(usSize = newUs, conversion = conversion)
        }
    }

    private fun handleCopyClick() {
        analytics.logEvent(
            AnalyticsEvent.ConverterCopied(
                system = _uiState.value.selectedSystem.name.lowercase()
            )
        )
        _uiState.update { it.copy(showCopiedSnackbar = true) }
    }

    private fun handleFullChartClick() {
        analytics.logEvent(AnalyticsEvent.ConverterFullChartOpened)
        _uiState.update { it.copy(showFullChart = true) }
    }

    companion object {
        private const val DEFAULT_US_SIZE = 7.0
    }
}