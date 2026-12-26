package com.dynasty.ringsizer.features.settings.presentation.about.event

sealed interface AboutEvents {
    data object PrivacyClick : AboutEvents
    data object TermsClick : AboutEvents
    data object LicencesClick : AboutEvents
    data object AccuracyClick : AboutEvents
    data object FeedbackClick : AboutEvents
    data object LicencesDismiss : AboutEvents
    data object AccuracyDismiss : AboutEvents
}