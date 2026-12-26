package com.dynasty.ringsizer.features.onboarding.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.designsystem.components.PrimaryButton
import com.dynasty.ringsizer.core.designsystem.theme.ringSizerColors
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreenContent(
    onGetStartedClick: () -> Unit,
    onSkipClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = MaterialTheme.ringSizerColors
    val ink = MaterialTheme.colorScheme.onBackground
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    val pageCount = 3
    val pagerState = rememberPagerState(pageCount = { pageCount })
    val scope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == pageCount - 1

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp, vertical = 20.dp)
        ) {
            // Top bar with skip button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                if (!isLastPage) {
                    TextButton(onClick = onSkipClick) {
                        Text(
                            text = stringResource(R.string.welcome_skip),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = muted
                        )
                    }
                }
            }

            // Pager content
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { page ->
                OnboardingPage(page = page)
            }

            // Dots
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                OnboardingDots(
                    pageCount = pageCount,
                    currentPage = pagerState.currentPage
                )
            }

            // Bottom CTA
            PrimaryButton(
                text = stringResource(
                    if (isLastPage) R.string.welcome_get_started
                    else R.string.welcome_next
                ),
                onClick = {
                    if (isLastPage) {
                        onGetStartedClick()
                    } else {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun OnboardingPage(page: Int) {
    val extended = MaterialTheme.ringSizerColors
    val ink = MaterialTheme.colorScheme.onBackground
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    val (badgeText, badgeBg, badgeTint, titleRes, bodyRes) = when (page) {
        0 -> OnboardingPageMeta(
            badge = "Accurate",
            badgeBg = extended.goldSoft,
            badgeTint = extended.goldDeep,
            titleRes = R.string.welcome_title_1,
            bodyRes = R.string.welcome_body_1
        )
        1 -> OnboardingPageMeta(
            badge = "Calibrated",
            badgeBg = extended.emeraldSoft,
            badgeTint = extended.emerald,
            titleRes = R.string.welcome_title_2,
            bodyRes = R.string.welcome_body_2
        )
        else -> OnboardingPageMeta(
            badge = "Two ways",
            badgeBg = extended.indigoSoft,
            badgeTint = extended.indigo,
            titleRes = R.string.welcome_title_3,
            bodyRes = R.string.welcome_body_3
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Luminous visual card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp),
            shape = RoundedCornerShape(28.dp),
            color = extended.card,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shadowElevation = 2.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                when (page) {
                                    0 -> extended.goldGlow
                                    1 -> extended.emeraldSoft
                                    else -> extended.indigoSoft
                                },
                                Color.Transparent
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                when (page) {
                    0 -> {
                        Canvas(modifier = Modifier.size(136.dp)) {
                            val r = size.minDimension * 0.40f
                            drawCircle(
                                color = extended.gold.copy(alpha = 0.22f),
                                radius = r + 10.dp.toPx(),
                                style = Stroke(width = 6.dp.toPx())
                            )
                            drawCircle(
                                color = extended.gold,
                                radius = r,
                                style = Stroke(width = 3.2.dp.toPx())
                            )
                            drawLine(
                                color = extended.goldDeep.copy(alpha = 0.45f),
                                start = Offset(center.x - r, center.y),
                                end = Offset(center.x + r, center.y),
                                strokeWidth = 1.5.dp.toPx()
                            )
                        }
                    }
                    1 -> {
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(RoundedCornerShape(28.dp))
                                .background(extended.emeraldSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_calibration_done),
                                contentDescription = null,
                                tint = extended.emerald,
                                modifier = Modifier.size(48.dp)
                            )
                        }
                    }
                    else -> {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(extended.goldSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.size(34.dp)) {
                                    drawCircle(
                                        color = extended.gold,
                                        radius = size.minDimension * 0.38f,
                                        style = Stroke(width = 2.6.dp.toPx())
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(extended.indigoSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_measure_strip),
                                    contentDescription = null,
                                    tint = extended.indigo,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(100.dp))
                .background(badgeBg)
                .padding(horizontal = 12.dp, vertical = 5.dp)
        ) {
            Text(
                text = badgeText,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = badgeTint
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = stringResource(titleRes),
            fontSize = 28.sp,
            lineHeight = 33.sp,
            fontWeight = FontWeight.Light,
            letterSpacing = (-0.6).sp,
            color = ink,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = stringResource(bodyRes),
            fontSize = 15.sp,
            lineHeight = 22.sp,
            color = muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
    }
}

private data class OnboardingPageMeta(
    val badge: String,
    val badgeBg: Color,
    val badgeTint: Color,
    val titleRes: Int,
    val bodyRes: Int
)