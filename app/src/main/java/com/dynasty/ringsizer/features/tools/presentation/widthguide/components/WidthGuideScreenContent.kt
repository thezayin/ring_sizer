package com.dynasty.ringsizer.features.tools.presentation.widthguide.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.features.tools.presentation.widthguide.state.WidthGuideState

@Composable
fun WidthGuideScreenContent(
    state: WidthGuideState,
    onBackClick: () -> Unit,
    onWidthChanged: (Double) -> Unit,
    onStep: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        if (!state.isInitialized) return@Scaffold

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            WidthGuideTopBar(onBackClick = onBackClick)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 24.dp)
            ) {
                Text(
                    text = stringResource(R.string.width_guide_body),
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    WidthGuidePreview(
                        widthMm = state.widthMm,
                        suggestedUsLabel = state.suggestedUsLabel
                    )
                }

                WidthGuideSlider(
                    widthMm = state.widthMm,
                    onWidthChanged = onWidthChanged,
                    onStep = onStep
                )

                WidthGuideDetails(
                    yourSizeLabel = stringResource(
                        R.string.width_guide_us_size_fmt,
                        state.baseUsLabel
                    ),
                    suggestedSizeLabel = stringResource(
                        R.string.width_guide_us_size_fmt,
                        state.suggestedUsLabel
                    ),
                    modifier = Modifier.padding(top = 8.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.width_guide_note),
                    fontSize = 13.sp,
                    lineHeight = 19.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}