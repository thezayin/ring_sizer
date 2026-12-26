package com.dynasty.ringsizer.features.home.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.designsystem.theme.ringSizerColors

enum class MeasureCardIcon { RING, STRIP }

@Composable
fun HomeMeasureCard(
    title: String,
    description: String,
    iconType: MeasureCardIcon,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = MaterialTheme.ringSizerColors
    val ink = MaterialTheme.colorScheme.onBackground

    val (badgeBg, badgeTint) = when (iconType) {
        MeasureCardIcon.RING -> extended.goldSoft to extended.gold
        MeasureCardIcon.STRIP -> extended.indigoSoft to extended.indigo
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = extended.card,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 84.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                when (iconType) {
                    MeasureCardIcon.RING -> {
                        Canvas(modifier = Modifier.size(24.dp)) {
                            drawCircle(
                                color = badgeTint,
                                radius = size.minDimension * 0.36f,
                                style = Stroke(width = 2.dp.toPx())
                            )
                            drawCircle(
                                color = badgeTint,
                                radius = size.minDimension * 0.16f,
                                style = Stroke(width = 1.6.dp.toPx())
                            )
                        }
                    }

                    MeasureCardIcon.STRIP -> {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_measure_strip),
                            contentDescription = null,
                            tint = badgeTint,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 16.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.2).sp,
                    color = ink
                )
                Text(
                    text = description,
                    fontSize = 13.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_arrow_right),
                    contentDescription = null,
                    tint = ink,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}