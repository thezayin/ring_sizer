package com.dynasty.ringsizer.features.calibration.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.designsystem.theme.ringSizerColors
import java.util.Locale

@Composable
fun CalibrationVerificationBar(
    verificationLinePx: Float,
    pxPerMm: Double,
    isScaleUnusual: Boolean = false,
    modifier: Modifier = Modifier
) {
    val extended = MaterialTheme.ringSizerColors
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    val barColor = if (isScaleUnusual) extended.amber else extended.gold
    val badgeBg = if (isScaleUnusual) extended.amberSoft else extended.goldSoft
    val badgeText = if (isScaleUnusual) extended.amber else extended.goldDeep

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.calibration_verify_label),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = if (isScaleUnusual) extended.amber else muted
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(100.dp))
                    .background(badgeBg)
                    .padding(horizontal = 9.dp, vertical = 3.dp)
            ) {
                Text(
                    text = stringResource(
                        R.string.calibration_px_per_mm_fmt,
                        String.format(Locale.getDefault(), "%.2f", pxPerMm)
                    ),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = badgeText
                )
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
        ) {
            val widthPx = verificationLinePx.coerceAtMost(size.width)
            val startX = (size.width - widthPx) / 2f
            val endX = startX + widthPx
            val cy = size.height / 2f
            val tick = 7.dp.toPx()
            val stroke = 2.2.dp.toPx()

            // Soft track under the bar
            drawLine(
                color = barColor.copy(alpha = 0.20f),
                start = Offset(0f, cy),
                end = Offset(size.width, cy),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            // Measured 50 mm span
            drawLine(
                color = barColor,
                start = Offset(startX, cy),
                end = Offset(endX, cy),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
            drawLine(
                color = barColor,
                start = Offset(startX, cy - tick),
                end = Offset(startX, cy + tick),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
            drawLine(
                color = barColor,
                start = Offset(endX, cy - tick),
                end = Offset(endX, cy + tick),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }

        if (isScaleUnusual) {
            Text(
                text = stringResource(R.string.calibration_scale_unusual_live),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = extended.amber
            )
        }
    }
}