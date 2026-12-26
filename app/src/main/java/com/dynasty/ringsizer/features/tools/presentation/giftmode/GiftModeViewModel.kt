package com.dynasty.ringsizer.features.tools.presentation.giftmode

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dynasty.ringsizer.core.analytics.domain.model.AnalyticsEvent
import com.dynasty.ringsizer.core.analytics.domain.repository.Analytics
import com.dynasty.ringsizer.features.tools.domain.usecase.ObservePeopleUseCase
import com.dynasty.ringsizer.features.tools.presentation.giftmode.event.GiftModeEvents
import com.dynasty.ringsizer.features.tools.presentation.giftmode.state.GiftModeState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber

class GiftModeViewModel(
    private val observePeopleUseCase: ObservePeopleUseCase,
    private val analytics: Analytics
) : ViewModel() {

    private val _uiState = MutableStateFlow(GiftModeState())
    val uiState = _uiState.asStateFlow()

    init {
        observePeople()
    }

    private fun observePeople() {
        viewModelScope.launch {
            observePeopleUseCase()
                .catch { e ->
                    if (e is CancellationException) throw e
                    Timber.tag("GiftModeVM").e(e, "Failed to observe people")
                }
                .collect { people ->
                    _uiState.update {
                        it.copy(
                            isInitialized = true,
                            people = people,
                            // If previously-selected person was deleted, fall back to "Someone new"
                            selectedForId = it.selectedForId?.takeIf { id ->
                                people.any { p -> p.id == id }
                            }
                        )
                    }
                }
        }
    }

    private fun handleEvent(event: GiftModeEvents) {
        when (event) {
            GiftModeEvents.ShowForPicker -> _uiState.update { it.copy(showForPicker = true) }
            GiftModeEvents.HideForPicker -> _uiState.update { it.copy(showForPicker = false) }
            is GiftModeEvents.ForSelected -> _uiState.update {
                it.copy(selectedForId = event.personId, showForPicker = false)
            }
        }
    }

    fun onScreenShown() {
        analytics.logEvent(AnalyticsEvent.ScreenView("gift_mode"))
        analytics.logEvent(AnalyticsEvent.GiftModeOpened)
    }

    fun onShowForPicker() = handleEvent(GiftModeEvents.ShowForPicker)
    fun onHideForPicker() = handleEvent(GiftModeEvents.HideForPicker)
    fun onForSelected(personId: String?) = handleEvent(GiftModeEvents.ForSelected(personId))

    fun onMeasureRingClick() {
        analytics.logEvent(
            AnalyticsEvent.GiftModeAction(
                action = "measure_ring",
                target = _uiState.value.analyticsTarget
            )
        )
    }

    fun onSecretGuideClick() {
        analytics.logEvent(
            AnalyticsEvent.GiftModeAction(
                action = "secret_guide",
                target = _uiState.value.analyticsTarget
            )
        )
    }
}