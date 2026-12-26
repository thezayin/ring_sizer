package com.dynasty.ringsizer.features.onboarding.presentation.event

sealed interface WelcomeEvents {
    data object ShowLoading : WelcomeEvents
    data object HideLoading : WelcomeEvents
    data object ShowError : WelcomeEvents
    data object HideError : WelcomeEvents
}