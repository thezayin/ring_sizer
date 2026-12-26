package com.dynasty.ringsizer.features.home.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.common.sizing.SizingConfig
import com.dynasty.ringsizer.core.designsystem.theme.ringSizerColors
import com.dynasty.ringsizer.features.home.domain.model.HomeSnapshot
import java.util.Locale

@Composable
fun HomeHeroCard(
    snapshot: HomeSnapshot,
    sizingConfig: SizingConfig,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(26.dp)
    val border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    val extended = MaterialTheme.ringSizerColors

    val cardBrush = Brush.linearGradient(
        colors = listOf(
            extended.card,
            extended.card,
            extended.goldSoft
        ),
        start = Offset(0f, 0f),
        end = Offset(900f, 900f)
    )

    val content: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardBrush)
        ) {
            HomeHeroCardBody(snapshot = snapshot, sizingConfig = sizingConfig)
        }
    }

    if (snapshot.hasSavedSize) {
        Surface(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = Color.Transparent,
            shadowElevation = 2.dp,
            border = border
        ) {
            content()
        }
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = Color.Transparent,
            shadowElevation = 2.dp,
            border = border
        ) {
            content()
        }
    }
}

@Composable
private fun HomeHeroCardBody(
    snapshot: HomeSnapshot,
    sizingConfig: SizingConfig
) {
    val extended = MaterialTheme.ringSizerColors
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val heroFontSize = with(LocalDensity.current) { 74.dp.toSp() }
    val heroLineHeight = with(LocalDensity.current) { 76.dp.toSp() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
    ) {
        if (snapshot.hasSavedSize) {
            Icon(
                painter = painterResource(id = R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = extended.goldDeep,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(20.dp)
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (snapshot.hasSavedSize) {
                val accValue = snapshot.accuracyValueMm ?: if (snapshot.isSizeCalibrated) {
                    sizingConfig.calibratedErrorMm
                } else {
                    sizingConfig.estimatedErrorMm
                }
                val formattedAcc = String.format(Locale.getDefault(), "%.1f", accValue)

                val pillBg = if (snapshot.isSizeCalibrated) {
                    extended.emeraldSoft
                } else {
                    MaterialTheme.colorScheme.surface
                }
                val pillContent = if (snapshot.isSizeCalibrated) {
                    extended.emerald
                } else {
                    muted
                }

                // Top status pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(pillBg)
                        .padding(horizontal = 11.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(pillContent)
                    )
                    Text(
                        text = stringResource(
                            if (snapshot.isSizeCalibrated) {
                                R.string.home_hero_calibrated_fmt
                            } else {
                                R.string.home_hero_estimated_fmt
                            },
                            formattedAcc
                        ),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = pillContent
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        val headerRes = if (snapshot.isMe) {
                            R.string.home_hero_your_size
                        } else {
                            R.string.home_hero_latest_size
                        }
                        Text(
                            text = stringResource(headerRes),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = muted
                        )
                        Text(
                            text = snapshot.sizeDisplayLabel.orEmpty(),
                            fontSize = heroFontSize,
                            lineHeight = heroLineHeight,
                            fontWeight = FontWeight.Light,
                            letterSpacing = (-3).sp,
                            maxLines = 1,
                            softWrap = false,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        val systemFull = stringResource(snapshot.defaultSizeSystem.fullNameRes)
                        val person = snapshot.personName?.takeIf { it.isNotBlank() }
                        val subtitle = if (person != null) {
                            stringResource(R.string.home_hero_sub_fmt, systemFull, person)
                        } else {
                            systemFull
                        }
                        Text(
                            text = subtitle,
                            fontSize = 14.sp,
                            color = muted
                        )
                    }

                    GlowingRingEmblem(
                        gold = extended.gold,
                        goldGlow = extended.goldGlow,
                        modifier = Modifier.size(102.dp)
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(100.dp))
                                .background(extended.goldSoft)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.home_hero_welcome),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = extended.goldDeep
                            )
                        }
                        Text(
                            text = stringResource(R.string.home_hero_welcome_title),
                            fontSize = 28.sp,
                            lineHeight = 32.sp,
                            fontWeight = FontWeight.Light,
                            letterSpacing = (-0.6).sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = stringResource(R.string.home_hero_welcome_sub),
                            fontSize = 14.sp,
                            color = muted
                        )
                    }

                    GlowingRingEmblem(
                        gold = extended.gold,
                        goldGlow = extended.goldGlow,
                        modifier = Modifier.size(96.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun GlowingRingEmblem(
    gold: Color,
    goldGlow: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.36f

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(goldGlow, Color.Transparent),
                center = Offset(cx, cy),
                radius = size.minDimension * 0.50f
            ),
            radius = size.minDimension * 0.50f,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = gold.copy(alpha = 0.24f),
            radius = r + 7.dp.toPx(),
            center = Offset(cx, cy),
            style = Stroke(width = 1.4.dp.toPx())
        )
        drawCircle(
            color = gold,
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = 3.2.dp.toPx())
        )
    }
}