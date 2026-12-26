package com.dynasty.ringsizer.features.calibration.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dynasty.ringsizer.core.common.sizing.CalibrationReference
import com.dynasty.ringsizer.core.remoteconfig.domain.repository.RemoteConfig
import com.dynasty.ringsizer.features.calibration.presentation.components.CalibrationDoneScreenContent
import org.koin.compose.koinInject

@Composable
fun CalibrationDoneScreen(
    reference: CalibrationReference,
    pxPerMm: Double,
    onContinueClick: () -> Unit,
    onRecalibrateClick: () -> Unit
) {
    val remoteConfig: RemoteConfig = koinInject()
    val sizingConfig by remoteConfig.sizingConfig.collectAsStateWithLifecycle()

    CalibrationDoneScreenContent(
        reference = reference,
        pxPerMm = pxPerMm,
        onContinueClick = onContinueClick,
        onRecalibrateClick = onRecalibrateClick,
        accuracyMm = sizingConfig.calibratedErrorMm
    )
}