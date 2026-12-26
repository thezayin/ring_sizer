package com.dynasty.ringsizer.features.settings.presentation.about

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dynasty.ringsizer.BuildConfig
import com.dynasty.ringsizer.core.analytics.domain.model.AnalyticsEvent
import com.dynasty.ringsizer.core.analytics.domain.repository.Analytics
import com.dynasty.ringsizer.core.remoteconfig.domain.repository.RemoteConfig
import com.dynasty.ringsizer.features.settings.presentation.about.state.AboutState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AboutViewModel(
    private val remoteConfig: RemoteConfig,
    private val analytics: Analytics
) : ViewModel() {

    private val _uiState = MutableStateFlow(AboutState())
    val uiState = _uiState.asStateFlow()

    fun initialize() {
        if (_uiState.value.isInitialized) return

        viewModelScope.launch {
            remoteConfig.values.collect { values ->
                _uiState.update {
                    it.copy(
                        isInitialized = true,
                        privacyPolicyUrl = values.privacyPolicyUrl,
                        termsAndConditionsUrl = values.termsAndConditionsUrl,
                        feedbackEmail = values.feedbackEmail,
                        appVersion = BuildConfig.VERSION_NAME
                    )
                }
            }
        }

        analytics.logEvent(AnalyticsEvent.ScreenView("about"))
    }

    fun onPrivacyClick() {
        analytics.logEvent(AnalyticsEvent.AboutLinkOpened(item = "privacy"))
    }

    fun onTermsClick() {
        analytics.logEvent(AnalyticsEvent.AboutLinkOpened(item = "terms"))
    }

    fun onLicencesClick() {
        analytics.logEvent(AnalyticsEvent.AboutLinkOpened(item = "licences"))
        _uiState.update { it.copy(showLicencesDialog = true) }
    }

    fun onAccuracyClick() {
        analytics.logEvent(AnalyticsEvent.AboutLinkOpened(item = "accuracy"))
        _uiState.update { it.copy(showAccuracyDialog = true) }
    }

    fun onFeedbackClick() {
        analytics.logEvent(AnalyticsEvent.AboutLinkOpened(item = "feedback"))
    }
}