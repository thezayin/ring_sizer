package com.dynasty.ringsizer.features.settings.presentation.about.state

data class AboutState(
    val isInitialized: Boolean = false,
    val privacyPolicyUrl: String = "",
    val termsAndConditionsUrl: String = "",
    val feedbackEmail: String = "",
    val appVersion: String = "",
    val showLicencesDialog: Boolean = false,
    val showAccuracyDialog: Boolean = false
) {
    val hasPrivacyUrl: Boolean
        get() = privacyPolicyUrl.isNotBlank()

    val hasTermsUrl: Boolean
        get() = termsAndConditionsUrl.isNotBlank()

    val hasFeedbackEmail: Boolean
        get() = feedbackEmail.isNotBlank()
}