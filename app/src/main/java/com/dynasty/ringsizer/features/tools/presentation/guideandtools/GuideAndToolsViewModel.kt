package com.dynasty.ringsizer.features.tools.presentation.guideandtools

import androidx.lifecycle.ViewModel
import com.dynasty.ringsizer.core.analytics.domain.model.AnalyticsEvent
import com.dynasty.ringsizer.core.analytics.domain.repository.Analytics
import com.dynasty.ringsizer.features.tools.presentation.guideandtools.state.GuideAndToolsState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class GuideAndToolsViewModel(
    private val analytics: Analytics
) : ViewModel() {

    private val _uiState = MutableStateFlow(GuideAndToolsState(isInitialized = true))
    val uiState = _uiState.asStateFlow()

    fun onScreenShown() {
        analytics.logEvent(AnalyticsEvent.ScreenView("guide_and_tools"))
    }
}