package com.dynasty.ringsizer.features.onboarding.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dynasty.ringsizer.core.analytics.domain.model.AnalyticsEvent
import com.dynasty.ringsizer.core.analytics.domain.repository.Analytics
import com.dynasty.ringsizer.features.onboarding.domain.usecase.CompleteWelcomeUseCase
import com.dynasty.ringsizer.features.onboarding.presentation.event.WelcomeEvents
import com.dynasty.ringsizer.features.onboarding.presentation.state.WelcomeState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber

class WelcomeViewModel(
    private val completeWelcomeUseCase: CompleteWelcomeUseCase,
    private val analytics: Analytics
) : ViewModel() {

    private val _welcomeUiState = MutableStateFlow(WelcomeState())
    val welcomeUiState = _welcomeUiState.asStateFlow()

    private fun handleEvent(event: WelcomeEvents) {
        when (event) {
            WelcomeEvents.ShowLoading -> _welcomeUiState.update { it.copy(isLoading = true) }
            WelcomeEvents.HideLoading -> _welcomeUiState.update { it.copy(isLoading = false) }
            WelcomeEvents.ShowError -> _welcomeUiState.update { it.copy(isError = true) }
            WelcomeEvents.HideError -> _welcomeUiState.update { it.copy(isError = false) }
        }
    }

    fun onScreenShown() {
        analytics.logEvent(AnalyticsEvent.ScreenView("welcome"))
    }

    fun onCalibrateNowClick(onNext: () -> Unit) {
        analytics.logEvent(AnalyticsEvent.WelcomeGetStarted)
        saveAndContinue(onNext)
    }

    fun onSkipClick(onNext: () -> Unit) {
        analytics.logEvent(AnalyticsEvent.WelcomeSkip)
        saveAndContinue(onNext)
    }

    fun hideErrorDialog() {
        handleEvent(WelcomeEvents.HideError)
    }

    private fun saveAndContinue(onNext: () -> Unit) {
        if (_welcomeUiState.value.isLoading) return

        viewModelScope.launch {
            handleEvent(WelcomeEvents.ShowLoading)
            try {
                completeWelcomeUseCase()
                handleEvent(WelcomeEvents.HideLoading)
                onNext()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.tag("WelcomeViewModel").e(e, "Failed to complete onboarding")
                handleEvent(WelcomeEvents.HideLoading)
                handleEvent(WelcomeEvents.ShowError)
            }
        }
    }
}