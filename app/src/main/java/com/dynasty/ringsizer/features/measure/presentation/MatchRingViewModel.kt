package com.dynasty.ringsizer.features.measure.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dynasty.ringsizer.core.analytics.domain.model.AnalyticsEvent
import com.dynasty.ringsizer.core.analytics.domain.repository.Analytics
import com.dynasty.ringsizer.core.common.sizing.RingSizingMath
import com.dynasty.ringsizer.core.datastore.domain.repository.PreferencesRepository
import com.dynasty.ringsizer.core.remoteconfig.domain.repository.RemoteConfig
import com.dynasty.ringsizer.features.measure.domain.usecase.LastDiameterUseCase
import com.dynasty.ringsizer.features.measure.domain.usecase.ObserveMeasureCalibrationUseCase
import com.dynasty.ringsizer.features.measure.presentation.event.MatchRingEvents
import com.dynasty.ringsizer.features.measure.presentation.state.MatchRingState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber

class MatchRingViewModel(
    private val observeCalibrationUseCase: ObserveMeasureCalibrationUseCase,
    private val lastDiameterUseCase: LastDiameterUseCase,
    private val remoteConfig: RemoteConfig,
    private val preferencesRepository: PreferencesRepository,
    private val analytics: Analytics
) : ViewModel() {

    private val _uiState = MutableStateFlow(MatchRingState())
    val uiState = _uiState.asStateFlow()

    private var sliderLogged = false
    private var stepperLogged = false
    private var pinchLogged = false

    private fun handleEvent(event: MatchRingEvents) {
        when (event) {
            is MatchRingEvents.CalibrationLoaded -> _uiState.update {
                it.copy(
                    isInitialized = true,
                    pxPerMm = event.pxPerMm,
                    isCalibrated = event.isCalibrated,
                    diameterMm = event.lastDiameterMm.coerceIn(
                        event.sizingConfig.sliderMinDiameterMm,
                        event.sizingConfig.sliderMaxDiameterMm
                    ),
                    sizingConfig = event.sizingConfig
                )
            }

            is MatchRingEvents.DiameterChanged -> _uiState.update { state ->
                state.copy(
                    diameterMm = event.diameterMm.coerceIn(
                        state.sizingConfig.sliderMinDiameterMm,
                        state.sizingConfig.sliderMaxDiameterMm
                    )
                )
            }

            is MatchRingEvents.PinchZoom -> _uiState.update { state ->
                val newDiameter = state.diameterMm * event.zoomFactor
                state.copy(
                    diameterMm = newDiameter.coerceIn(
                        state.sizingConfig.sliderMinDiameterMm,
                        state.sizingConfig.sliderMaxDiameterMm
                    )
                )
            }

            MatchRingEvents.ShowUnlikelyDialog -> _uiState.update {
                it.copy(showUnlikelyDialog = true)
            }
            MatchRingEvents.HideUnlikelyDialog -> _uiState.update {
                it.copy(showUnlikelyDialog = false)
            }
            MatchRingEvents.ShowKeypad -> _uiState.update { it.copy(showKeypad = true) }
            MatchRingEvents.HideKeypad -> _uiState.update { it.copy(showKeypad = false) }
            is MatchRingEvents.KeypadConfirmed -> _uiState.update { state ->
                state.copy(
                    diameterMm = event.diameterMm.coerceIn(
                        state.sizingConfig.sliderMinDiameterMm,
                        state.sizingConfig.sliderMaxDiameterMm
                    ),
                    showKeypad = false
                )
            }

            is MatchRingEvents.ScreenChangedDetected -> _uiState.update {
                it.copy(
                    showScreenChangedDialog = true,
                    pendingDensityChange = event.newDensity
                )
            }
            MatchRingEvents.ScreenChangedDismiss -> handleScreenChangedDismiss()
            MatchRingEvents.ScreenChangedCalibrate -> handleScreenChangedCalibrate()
        }
    }

    fun onScreenShown() {
        analytics.logEvent(AnalyticsEvent.ScreenView("match_ring"))
    }

    fun initialize(fallbackXdpi: Float, currentDensityDpi: Int) {
        if (_uiState.value.isInitialized) return
        viewModelScope.launch {
            val saved = runCatching { observeCalibrationUseCase().first() }.getOrNull()
            val lastDiameter = runCatching { lastDiameterUseCase.get() }
                .getOrDefault(RingSizingMath.DEFAULT_DIAMETER_MM)
            val fallbackPxPerMm = (fallbackXdpi / 25.4f).toDouble().coerceAtLeast(1.0)
            val effectivePxPerMm = saved?.pxPerMm?.takeIf { it > 0.0 } ?: fallbackPxPerMm

            handleEvent(
                MatchRingEvents.CalibrationLoaded(
                    pxPerMm = effectivePxPerMm,
                    isCalibrated = saved?.isCalibrated == true,
                    lastDiameterMm = lastDiameter,
                    sizingConfig = remoteConfig.sizingConfig.value
                )
            )

            if (saved != null && saved.isCalibrated && saved.screenDensityDpi > 0 &&
                saved.screenDensityDpi != currentDensityDpi
            ) {
                val warned = runCatching {
                    preferencesRepository.getScreenChangeWarnedDensity()
                }.getOrDefault(0)
                if (warned != currentDensityDpi) {
                    analytics.logEvent(AnalyticsEvent.ScreenConfigChangedDetected)
                    handleEvent(MatchRingEvents.ScreenChangedDetected(currentDensityDpi))
                }
            }
        }
    }

    fun onDiameterChanged(diameterMm: Double) {
        if (!sliderLogged) {
            sliderLogged = true
            analytics.logEvent(AnalyticsEvent.MeasureRingAdjusted(adjustMethod = "slider"))
        }
        handleEvent(MatchRingEvents.DiameterChanged(diameterMm))
    }

    fun onStep(deltaMm: Double) {
        if (!stepperLogged) {
            stepperLogged = true
            analytics.logEvent(AnalyticsEvent.MeasureRingAdjusted(adjustMethod = "stepper"))
        }
        handleEvent(MatchRingEvents.DiameterChanged(_uiState.value.diameterMm + deltaMm))
    }

    fun onPinch(zoomFactor: Float) {
        if (!pinchLogged) {
            pinchLogged = true
            analytics.logEvent(AnalyticsEvent.MeasureRingAdjusted(adjustMethod = "pinch"))
        }
        handleEvent(MatchRingEvents.PinchZoom(zoomFactor))
    }

    fun onKeypadOpen() = handleEvent(MatchRingEvents.ShowKeypad)
    fun onKeypadDismiss() = handleEvent(MatchRingEvents.HideKeypad)

    fun onKeypadConfirm(value: String) {
        val parsed = value.toDoubleOrNull() ?: return
        if (parsed <= 0.0) return
        handleEvent(MatchRingEvents.KeypadConfirmed(parsed))
    }

    fun onSeeResultClick(onProceed: (diameterMm: Double, isCalibrated: Boolean) -> Unit) {
        val state = _uiState.value
        if (state.isUnlikelyReading) {
            analytics.logEvent(
                AnalyticsEvent.UnlikelyReadingDialogShown(
                    method = "match_ring",
                    diameterMm = state.diameterMm
                )
            )
            handleEvent(MatchRingEvents.ShowUnlikelyDialog)
        } else {
            proceed(onProceed)
        }
    }

    fun onShowAnyway(onProceed: (diameterMm: Double, isCalibrated: Boolean) -> Unit) {
        analytics.logEvent(AnalyticsEvent.UnlikelyReadingAction(action = "show_anyway"))
        handleEvent(MatchRingEvents.HideUnlikelyDialog)
        proceed(onProceed)
    }

    fun onDismissUnlikelyDialog() {
        analytics.logEvent(AnalyticsEvent.UnlikelyReadingAction(action = "measure_again"))
        handleEvent(MatchRingEvents.HideUnlikelyDialog)
    }

    fun onScreenChangedDismiss() = handleEvent(MatchRingEvents.ScreenChangedDismiss)
    fun onScreenChangedCalibrate() = handleEvent(MatchRingEvents.ScreenChangedCalibrate)

    private fun handleScreenChangedDismiss() {
        val density = _uiState.value.pendingDensityChange
        viewModelScope.launch {
            runCatching { preferencesRepository.setScreenChangeWarnedDensity(density) }
                .onFailure { e ->
                    Timber.tag("MatchRingVM").w(e, "Failed to store warned density")
                }
        }
        _uiState.update { it.copy(showScreenChangedDialog = false, pendingDensityChange = 0) }
    }

    private fun handleScreenChangedCalibrate() {
        _uiState.update { it.copy(showScreenChangedDialog = false, pendingDensityChange = 0) }
    }

    private fun proceed(onProceed: (diameterMm: Double, isCalibrated: Boolean) -> Unit) {
        val state = _uiState.value
        analytics.logEvent(
            AnalyticsEvent.MeasureRingCompleted(
                diameterMm = state.diameterMm,
                isCalibrated = state.isCalibrated,
                isGiftMode = false
            )
        )
        viewModelScope.launch {
            runCatching { lastDiameterUseCase.save(state.diameterMm) }
                .onFailure { e ->
                    Timber.tag("MatchRingVM").w(e, "Failed to persist last diameter")
                }
        }
        onProceed(state.diameterMm, state.isCalibrated)
    }
}