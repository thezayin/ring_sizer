package com.dynasty.ringsizer.features.home.presentation.event

sealed interface HomeEvents {
    data object ShowError : HomeEvents
    data object HideError : HomeEvents
    data object Retry : HomeEvents
}