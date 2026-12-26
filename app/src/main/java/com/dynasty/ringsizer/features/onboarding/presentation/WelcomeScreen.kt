package com.dynasty.ringsizer.features.onboarding.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.dynasty.ringsizer.features.onboarding.presentation.components.OnboardingScreenContent
import org.koin.androidx.compose.koinViewModel

@Composable
fun WelcomeScreen(
    onNavigateToCalibration: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    val viewModel: WelcomeViewModel = koinViewModel()

    LaunchedEffect(Unit) {
        viewModel.onScreenShown()
    }

    OnboardingScreenContent(
        onGetStartedClick = { viewModel.onCalibrateNowClick(onNext = onNavigateToCalibration) },
        onSkipClick = { viewModel.onSkipClick(onNext = onNavigateToHome) }
    )
}