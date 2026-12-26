package com.dynasty.ringsizer.features.settings.presentation.about

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dynasty.ringsizer.features.settings.presentation.about.components.AboutScreenContent
import org.koin.androidx.compose.koinViewModel
import timber.log.Timber

@Composable
fun AboutScreen(
    onBackClick: () -> Unit
) {
    val viewModel: AboutViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current

    LaunchedEffect(Unit) {
        viewModel.initialize()
    }

    AboutScreenContent(
        versionName = state.appVersion,
        onBackClick = onBackClick,
        onPrivacyPolicyClick = {
            viewModel.onPrivacyClick()
            openUrl(uriHandler, state.privacyPolicyUrl, "privacy")
        },
        onTermsClick = {
            viewModel.onTermsClick()
            openUrl(uriHandler, state.termsAndConditionsUrl, "terms")
        },
        onRateAppClick = viewModel::onAccuracyClick,
        onContactClick = {
            viewModel.onFeedbackClick()
            if (state.feedbackEmail.isNotBlank()) {
                openUrl(uriHandler, "mailto:${state.feedbackEmail}", "feedback")
            }
        }
    )
}

private fun openUrl(uriHandler: UriHandler, url: String, tag: String) {
    if (url.isBlank()) return
    runCatching { uriHandler.openUri(url) }
        .onFailure { e ->
            Timber.tag("About").w(e, "Failed to open %s URL", tag)
        }
}