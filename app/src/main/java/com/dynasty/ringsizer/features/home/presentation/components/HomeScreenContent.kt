package com.dynasty.ringsizer.features.home.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.common.sizing.SizingConfig
import com.dynasty.ringsizer.features.home.domain.model.HomeSnapshot

@Composable
fun HomeScreenContent(
    isError: Boolean,
    snapshot: HomeSnapshot?,
    sizingConfig: SizingConfig,
    onDismissError: () -> Unit,
    onRetry: () -> Unit,
    onSettingsClick: () -> Unit,
    onCalibrateClick: () -> Unit,
    onHeroClick: (String) -> Unit,
    onMatchRingClick: () -> Unit,
    onPaperStripClick: (skipSteps: Boolean) -> Unit,
    onSavedSizesClick: () -> Unit,
    onGiftModeClick: () -> Unit,
    onGuideClick: () -> Unit,
    modifier: Modifier = Modifier,
    enableGiftMode: Boolean = true,
    enablePaperStrip: Boolean = true
) {
    if (isError) {
        AlertDialog(
            onDismissRequest = onDismissError,
            title = { Text(text = stringResource(R.string.home_error_title)) },
            text = { Text(text = stringResource(R.string.home_error_fallback)) },
            confirmButton = {
                TextButton(onClick = onRetry) {
                    Text(
                        text = stringResource(R.string.home_error_retry),
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Medium
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissError) {
                    Text(text = stringResource(R.string.home_error_dismiss))
                }
            }
        )
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        if (snapshot == null) {
            return@Surface
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            HomeTopBar(onSettingsClick = onSettingsClick)

            if (!snapshot.isCalibrated) {
                HomeCalibrationBanner(
                    hasSavedSize = snapshot.hasSavedSize,
                    onCalibrateClick = onCalibrateClick
                )
            }

            HomeHeroCard(
                snapshot = snapshot,
                sizingConfig = sizingConfig,
                onClick = { snapshot.savedSizeId?.let(onHeroClick) }
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.home_section_measure)
                        .uppercase(LocalLocale.current.platformLocale),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.8.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                HomeMeasureCard(
                    title = stringResource(R.string.home_measure_match_title),
                    description = stringResource(R.string.home_measure_match_desc),
                    iconType = MeasureCardIcon.RING,
                    onClick = onMatchRingClick
                )
                if (enablePaperStrip) {
                    HomeMeasureCard(
                        title = stringResource(R.string.home_measure_strip_title),
                        description = stringResource(R.string.home_measure_strip_desc),
                        iconType = MeasureCardIcon.STRIP,
                        onClick = { onPaperStripClick(snapshot.skipPaperStripSteps) }
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HomeLinkTile(
                    label = stringResource(R.string.home_link_saved),
                    iconType = HomeTileIcon.SAVED,
                    onClick = onSavedSizesClick,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                if (enableGiftMode) {
                    HomeLinkTile(
                        label = stringResource(R.string.home_link_gift),
                        iconType = HomeTileIcon.GIFT,
                        onClick = onGiftModeClick,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
                HomeLinkTile(
                    label = stringResource(R.string.home_link_guide),
                    iconType = HomeTileIcon.GUIDE,
                    onClick = onGuideClick,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}