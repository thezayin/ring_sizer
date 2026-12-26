package com.dynasty.ringsizer.features.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dynasty.ringsizer.core.analytics.domain.model.AnalyticsEvent
import com.dynasty.ringsizer.core.analytics.domain.repository.Analytics
import com.dynasty.ringsizer.core.remoteconfig.domain.repository.RemoteConfig
import com.dynasty.ringsizer.features.home.domain.model.HomeSnapshot
import com.dynasty.ringsizer.features.home.domain.usecase.ObserveHomeSnapshotUseCase
import com.dynasty.ringsizer.features.home.presentation.event.HomeEvents
import com.dynasty.ringsizer.features.home.presentation.state.HomeState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber

class HomeViewModel(
    private val observeHomeSnapshotUseCase: ObserveHomeSnapshotUseCase,
    private val remoteConfig: RemoteConfig,
    private val analytics: Analytics
) : ViewModel() {

    private val _homeUiState = MutableStateFlow(HomeState())
    val homeUiState = _homeUiState.asStateFlow()

    private var observeJob: Job? = null

    init {
        observeData()
    }

    private fun observeData() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            combine(
                observeHomeSnapshotUseCase(),
                remoteConfig.sizingConfig,
                remoteConfig.values
            ) { snapshot, config, values -> Triple(snapshot, config, values) }
                .catch { e ->
                    if (e is CancellationException) throw e
                    Timber.tag("HomeViewModel").e(e, "Failed to observe home data")
                    handleEvent(HomeEvents.ShowError)
                    _homeUiState.update { current ->
                        current.copy(
                            snapshot = current.snapshot ?: HomeSnapshot()
                        )
                    }
                }
                .collect { (snapshot, config, values) ->
                    _homeUiState.update {
                        it.copy(
                            snapshot = snapshot,
                            sizingConfig = config,
                            enableGiftMode = values.enableGiftMode,
                            enablePaperStrip = values.enablePaperStrip,
                            isError = false
                        )
                    }
                }
        }
    }

    private fun handleEvent(event: HomeEvents) {
        when (event) {
            HomeEvents.ShowError -> _homeUiState.update { it.copy(isError = true) }
            HomeEvents.HideError -> _homeUiState.update { it.copy(isError = false) }
            HomeEvents.Retry -> {
                _homeUiState.update { it.copy(isError = false) }
                observeData()
            }
        }
    }

    fun onScreenShown() {
        analytics.logEvent(AnalyticsEvent.ScreenView("home"))
    }

    fun onMethodSelected(method: String) {
        analytics.logEvent(AnalyticsEvent.HomeMethodSelected(method))
    }

    fun hideErrorDialog() {
        handleEvent(HomeEvents.HideError)
    }

    fun onRetry() {
        handleEvent(HomeEvents.Retry)
    }
}