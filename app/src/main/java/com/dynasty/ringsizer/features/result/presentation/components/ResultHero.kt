package com.dynasty.ringsizer.features.result.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.common.sizing.RingSizeConversion
import com.dynasty.ringsizer.core.common.sizing.SizeSystem
import com.dynasty.ringsizer.core.designsystem.theme.ringSizerColors

@Composable
fun ResultHero(
    conversion: RingSizeConversion,
    selectedSystem: SizeSystem,
    likelyRange: Pair<String, String>?,
    modifier: Modifier = Modifier
) {
    val extended = MaterialTheme.ringSizerColors
    val displayLabel = when (selectedSystem) {
        SizeSystem.US -> conversion.usLabel
        SizeSystem.UK -> conversion.ukLabel
        SizeSystem.EU -> conversion.euLabel
        SizeSystem.JP -> conversion.jpLabel
    }
    val heroFontSize = if (displayLabel.length > 3) 48.sp else 68.sp

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(196.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(188.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(extended.goldGlow, Color.Transparent),
                        center = Offset(cx, cy),
                        radius = size.minDimension * 0.50f
                    ),
                    radius = size.minDimension * 0.50f,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = extended.gold.copy(alpha = 0.22f),
                    radius = size.minDimension * 0.46f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.5.dp.toPx())
                )
                drawCircle(
                    color = extended.gold,
                    radius = size.minDimension * 0.41f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 3.dp.toPx())
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 24.dp)
            ) {
                Text(
                    text = displayLabel,
                    fontSize = heroFontSize,
                    lineHeight = heroFontSize,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-2.6).sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(selectedSystem.fullNameRes),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = extended.goldDeep
                )
            }
        }

        if (likelyRange != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(100.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = stringResource(
                        R.string.result_range_fmt,
                        likelyRange.first,
                        likelyRange.second
                    ),
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}