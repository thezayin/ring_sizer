package com.dynasty.ringsizer.features.measure.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dynasty.ringsizer.core.analytics.domain.model.AnalyticsEvent
import com.dynasty.ringsizer.core.analytics.domain.repository.Analytics
import com.dynasty.ringsizer.core.remoteconfig.domain.repository.RemoteConfig
import com.dynasty.ringsizer.features.measure.domain.usecase.ObserveMeasureCalibrationUseCase
import com.dynasty.ringsizer.features.measure.domain.usecase.SkipPaperStripStepsUseCase
import com.dynasty.ringsizer.features.measure.presentation.event.PaperStripEvents
import com.dynasty.ringsizer.features.measure.presentation.state.PaperStripState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber

class PaperStripViewModel(
    private val observeCalibrationUseCase: ObserveMeasureCalibrationUseCase,
    private val skipPaperStripStepsUseCase: SkipPaperStripStepsUseCase,
    private val remoteConfig: RemoteConfig,
    private val analytics: Analytics
) : ViewModel() {

    private val _uiState = MutableStateFlow(PaperStripState())
    val uiState = _uiState.asStateFlow()

    private var sliderLogged = false
    private var stepperLogged = false

    private fun handleEvent(event: PaperStripEvents) {
        when (event) {
            is PaperStripEvents.CalibrationLoaded -> _uiState.update {
                it.copy(
                    isInitialized = true,
                    pxPerMm = event.pxPerMm,
                    isCalibrated = event.isCalibrated,
                    sizingConfig = event.sizingConfig
                )
            }

            is PaperStripEvents.CircumferenceChanged -> _uiState.update { state ->
                state.copy(
                    circumferenceMm = event.circumferenceMm.coerceIn(
                        state.sizingConfig.sliderMinCircumferenceMm,
                        state.sizingConfig.sliderMaxCircumferenceMm
                    )
                )
            }

            is PaperStripEvents.DontShowStepsChanged -> _uiState.update {
                it.copy(dontShowStepsAgain = event.checked)
            }

            is PaperStripEvents.SkipStepsLoaded -> _uiState.update {
                it.copy(dontShowStepsAgain = event.skip)
            }

            PaperStripEvents.ShowUnlikelyDialog -> _uiState.update {
                it.copy(showUnlikelyDialog = true)
            }
            PaperStripEvents.HideUnlikelyDialog -> _uiState.update {
                it.copy(showUnlikelyDialog = false)
            }
        }
    }

    fun onMeasureScreenShown() {
        analytics.logEvent(AnalyticsEvent.ScreenView("paper_strip_measure"))
    }

    fun onStepsScreenShown() {
        analytics.logEvent(AnalyticsEvent.ScreenView("paper_strip_steps"))
    }

    fun onHowToOpened() {
        analytics.logEvent(AnalyticsEvent.StripHowToOpened)
    }

    fun onStepsReadyClick() {
        analytics.logEvent(AnalyticsEvent.StripStepsCompleted)
    }

    fun initialize(fallbackYdpi: Float) {
        if (_uiState.value.isInitialized) return
        viewModelScope.launch {
            val saved = runCatching { observeCalibrationUseCase().first() }.getOrNull()
            val fallbackPxPerMm = (fallbackYdpi / 25.4f).toDouble().coerceAtLeast(1.0)
            val effectivePxPerMm = saved?.pxPerMm?.takeIf { it > 0.0 } ?: fallbackPxPerMm
            handleEvent(
                PaperStripEvents.CalibrationLoaded(
                    pxPerMm = effectivePxPerMm,
                    isCalibrated = saved?.isCalibrated == true,
                    sizingConfig = remoteConfig.sizingConfig.value
                )
            )
        }
    }

    fun loadSkipStepsSetting() {
        viewModelScope.launch {
            runCatching { skipPaperStripStepsUseCase.get() }
                .onSuccess { skip ->
                    handleEvent(PaperStripEvents.SkipStepsLoaded(skip))
                }
                .onFailure { e ->
                    Timber.tag("PaperStripViewModel").w(e, "Failed to load skip steps setting")
                }
        }
    }

    fun onCircumferenceChanged(circumferenceMm: Double) {
        if (!sliderLogged) {
            sliderLogged = true
            analytics.logEvent(AnalyticsEvent.MeasureStripAdjusted(adjustMethod = "slider"))
        }
        handleEvent(PaperStripEvents.CircumferenceChanged(circumferenceMm))
    }

    fun onStep(deltaMm: Double) {
        if (!stepperLogged) {
            stepperLogged = true
            analytics.logEvent(AnalyticsEvent.MeasureStripAdjusted(adjustMethod = "stepper"))
        }
        handleEvent(PaperStripEvents.CircumferenceChanged(_uiState.value.circumferenceMm + deltaMm))
    }

    fun onDontShowStepsChanged(checked: Boolean) {
        analytics.logEvent(AnalyticsEvent.StripStepsSkippedToggled(skipEnabled = checked))
        handleEvent(PaperStripEvents.DontShowStepsChanged(checked))
        viewModelScope.launch {
            runCatching { skipPaperStripStepsUseCase.set(checked) }
                .onFailure { e ->
                    Timber.tag("PaperStripViewModel").w(e, "Failed to persist skip steps")
                }
        }
    }

    fun onSeeResultClick(onProceed: (diameterMm: Double, isCalibrated: Boolean) -> Unit) {
        val state = _uiState.value
        if (state.isUnlikelyReading) {
            analytics.logEvent(
                AnalyticsEvent.UnlikelyReadingDialogShown(
                    method = "paper_strip",
                    diameterMm = state.diameterMm
                )
            )
            handleEvent(PaperStripEvents.ShowUnlikelyDialog)
        } else {
            proceed(onProceed)
        }
    }

    fun onShowAnyway(onProceed: (diameterMm: Double, isCalibrated: Boolean) -> Unit) {
        analytics.logEvent(AnalyticsEvent.UnlikelyReadingAction(action = "show_anyway"))
        handleEvent(PaperStripEvents.HideUnlikelyDialog)
        proceed(onProceed)
    }

    fun onDismissUnlikelyDialog() {
        analytics.logEvent(AnalyticsEvent.UnlikelyReadingAction(action = "measure_again"))
        handleEvent(PaperStripEvents.HideUnlikelyDialog)
    }

    private fun proceed(onProceed: (diameterMm: Double, isCalibrated: Boolean) -> Unit) {
        val state = _uiState.value
        analytics.logEvent(
            AnalyticsEvent.MeasureStripCompleted(
                lengthMm = state.circumferenceMm,
                diameterMm = state.diameterMm,
                isCalibrated = state.isCalibrated
            )
        )
        onProceed(state.diameterMm, state.isCalibrated)
    }
}