package com.dynasty.ringsizer.features.measure.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.designsystem.components.AppTopBar
import com.dynasty.ringsizer.core.designsystem.components.PrimaryButton
import com.dynasty.ringsizer.core.designsystem.theme.ringSizerColors

@Composable
fun PaperStripStepsScreenContent(
    skipNextTime: Boolean,
    onBackClick: () -> Unit,
    onSkipNextTimeChanged: (Boolean) -> Unit,
    onContinueClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = MaterialTheme.ringSizerColors
    val ink = MaterialTheme.colorScheme.onBackground
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    val steps = listOf(
        R.string.measure_strip_step_1_title to R.string.measure_strip_step_1_body,
        R.string.measure_strip_step_2_title to R.string.measure_strip_step_2_body,
        R.string.measure_strip_step_3_title to R.string.measure_strip_step_3_body
    )

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 22.dp, end = 22.dp, bottom = 24.dp)
        ) {
            AppTopBar(
                title = stringResource(R.string.measure_strip_title),
                onBackClick = onBackClick
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.measure_strip_steps_heading),
                    fontSize = 26.sp,
                    lineHeight = 31.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-0.5).sp,
                    color = ink
                )
                Text(
                    text = stringResource(R.string.measure_strip_steps_sub),
                    fontSize = 14.sp,
                    lineHeight = 20.5.sp,
                    color = muted,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                steps.forEachIndexed { index, (titleRes, bodyRes) ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = extended.card,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(extended.indigoSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = extended.indigo
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = stringResource(titleRes),
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ink
                                )
                                Text(
                                    text = stringResource(bodyRes),
                                    fontSize = 13.5.sp,
                                    lineHeight = 19.5.sp,
                                    color = muted
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.measure_strip_skip_steps),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = ink,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = skipNextTime,
                            onCheckedChange = onSkipNextTimeChanged,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = extended.card,
                                checkedTrackColor = extended.indigo,
                                uncheckedThumbColor = muted,
                                uncheckedTrackColor = MaterialTheme.colorScheme.outline
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            PrimaryButton(
                text = stringResource(R.string.measure_strip_ready),
                onClick = onContinueClick
            )
        }
    }
}