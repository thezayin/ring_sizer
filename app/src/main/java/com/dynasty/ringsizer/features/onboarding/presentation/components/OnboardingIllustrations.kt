package com.dynasty.ringsizer.features.onboarding.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.R

@Composable
fun WelcomeRingIllustration(modifier: Modifier = Modifier) {
    val accent = MaterialTheme.colorScheme.primary
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .size(264.dp)
            .clearAndSetSemantics {
                contentDescription = "A ring with its diameter marked as 17.3 millimetres"
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(240.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension * 0.40f
            val stroke = 2.5.dp.toPx()

            drawCircle(
                color = accent, radius = radius, center = center, style = Stroke(width = stroke)
            )
            drawLine(
                color = muted,
                start = Offset(center.x - radius, center.y),
                end = Offset(center.x + radius, center.y),
                strokeWidth = 1.dp.toPx()
            )
            val tickHalf = 8.dp.toPx()
            drawLine(
                color = muted,
                start = Offset(center.x - radius, center.y - tickHalf),
                end = Offset(center.x - radius, center.y + tickHalf),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = muted,
                start = Offset(center.x + radius, center.y - tickHalf),
                end = Offset(center.x + radius, center.y + tickHalf),
                strokeWidth = 1.dp.toPx()
            )
        }
        Text(
            text = stringResource(R.string.onboarding_p1_measure),
            style = MaterialTheme.typography.labelMedium,
            color = muted,
            modifier = Modifier.padding(top = 34.dp)
        )
    }
}

@Composable
fun TwoWaysIllustration(modifier: Modifier = Modifier) {
    val accent = MaterialTheme.colorScheme.primary
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val line = MaterialTheme.colorScheme.outline

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 318.dp)
            .clearAndSetSemantics {
                contentDescription =
                    "A circle for matching a ring on the left, a paper strip on a ruler on the right"
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(196.dp)
        ) {
            val midX = size.width / 2f
            val leftCx = size.width * 0.258f
            val leftCy = size.height * 0.56f

            drawCircle(
                color = accent,
                radius = 62.dp.toPx(),
                center = Offset(leftCx, leftCy),
                style = Stroke(width = 2.5.dp.toPx())
            )
            drawCircle(
                color = line,
                radius = 38.dp.toPx(),
                center = Offset(leftCx, leftCy),
                style = Stroke(
                    width = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(
                        floatArrayOf(9.dp.toPx(), 15.dp.toPx()),
                        0f
                    )
                )
            )
            drawLine(
                color = line,
                start = Offset(midX, 46.dp.toPx()),
                end = Offset(midX, 174.dp.toPx()),
                strokeWidth = 1.dp.toPx()
            )

            val stripLeft = size.width * 0.64f
            val stripTop = 44.dp.toPx()
            val stripW = 44.dp.toPx()
            val stripH = 124.dp.toPx()

            drawRoundRect(
                color = muted,
                topLeft = Offset(stripLeft, stripTop),
                size = Size(stripW, stripH),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                style = Stroke(width = 1.6.dp.toPx())
            )
            for (i in 0..6) {
                val y = stripTop + (i * 20.dp.toPx())
                val tickLen = if (i % 2 == 0) 10.dp.toPx() else 6.dp.toPx()
                drawLine(
                    color = muted,
                    start = Offset(stripLeft, y),
                    end = Offset(stripLeft - tickLen, y),
                    strokeWidth = 1.2.dp.toPx()
                )
            }

            val markY = stripTop + 86.dp.toPx()
            drawLine(
                color = accent,
                start = Offset(stripLeft - 4.dp.toPx(), markY),
                end = Offset(stripLeft + stripW + 8.dp.toPx(), markY),
                strokeWidth = 2.5.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(
                color = accent,
                radius = 4.dp.toPx(),
                center = Offset(stripLeft + stripW / 2f, markY)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Each label centered over its half of the illustration
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.onboarding_p2_left_label),
                    style = MaterialTheme.typography.bodyMedium,
                    color = muted
                )
            }
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.onboarding_p2_right_label),
                    style = MaterialTheme.typography.bodyMedium,
                    color = muted
                )
            }
        }
    }
}

@Composable
fun CalibrateCardIllustration(modifier: Modifier = Modifier) {
    val accent = MaterialTheme.colorScheme.primary
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val line = MaterialTheme.colorScheme.outline
    val ink = MaterialTheme.colorScheme.onBackground

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 318.dp)
            .clearAndSetSemantics {
                contentDescription =
                    "A payment card showing accuracy improving from estimated to calibrated"
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.onboarding_p3_width),
            style = MaterialTheme.typography.labelMedium,
            color = muted
        )
        Spacer(modifier = Modifier.height(4.dp))

        Canvas(
            modifier = Modifier
                .size(width = 180.dp, height = 121.dp)
        ) {
            val top = 8.dp.toPx()
            val cardH = size.height - top

            drawLine(muted, Offset(0f, 0f), Offset(0f, top), 1.dp.toPx())
            drawLine(muted, Offset(size.width, 0f), Offset(size.width, top), 1.dp.toPx())

            drawRoundRect(
                color = accent,
                topLeft = Offset(0f, top),
                size = Size(size.width, cardH),
                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                style = Stroke(width = 2.5.dp.toPx())
            )

            drawRect(
                color = line.copy(alpha = 0.7f),
                topLeft = Offset(0f, top + 24.dp.toPx()),
                size = Size(size.width, 22.dp.toPx())
            )

            drawLine(
                color = muted,
                start = Offset(18.dp.toPx(), top + 84.dp.toPx()),
                end = Offset(72.dp.toPx(), top + 84.dp.toPx()),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = line,
                start = Offset(18.dp.toPx(), top + 96.dp.toPx()),
                end = Offset(48.dp.toPx(), top + 96.dp.toPx()),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AccuracyPill(
                text = stringResource(R.string.onboarding_p3_estimated),
                dotColor = muted,
                borderColor = line,
                textColor = muted
            )
            Canvas(modifier = Modifier.size(width = 18.dp, height = 12.dp)) {
                val y = size.height / 2f
                drawLine(
                    muted, Offset(0f, y), Offset(size.width, y), 1.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
                val arrow = Path().apply {
                    moveTo(size.width - 5.dp.toPx(), y - 5.dp.toPx())
                    lineTo(size.width, y)
                    lineTo(size.width - 5.dp.toPx(), y + 5.dp.toPx())
                }
                drawPath(
                    path = arrow, color = muted, style = Stroke(
                        width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round
                    )
                )
            }
            AccuracyPill(
                text = stringResource(R.string.onboarding_p3_calibrated),
                dotColor = accent,
                borderColor = accent,
                textColor = ink
            )
        }
    }
}

@Composable
private fun AccuracyPill(
    text: String,
    dotColor: Color,
    borderColor: Color,
    textColor: Color
) {
    Row(
        modifier = Modifier
            .heightIn(min = 36.dp)
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, borderColor, RoundedCornerShape(18.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Text(
            text = text,
            fontSize = 12.sp,
            color = textColor,
            maxLines = 1
        )
    }
}

@Composable
fun PrivatePhoneIllustration(modifier: Modifier = Modifier) {
    val accent = MaterialTheme.colorScheme.primary
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val line = MaterialTheme.colorScheme.outline

    Canvas(
        modifier = modifier
            .size(264.dp)
            .clearAndSetSemantics {
                contentDescription = "A phone with a lock, showing data stays on the device"
            }
    ) {
        val phoneW = 100.dp.toPx()
        val phoneH = 196.dp.toPx()
        val phoneLeft = (size.width - phoneW) / 2f
        val phoneTop = 28.dp.toPx()

        drawRoundRect(
            color = muted,
            topLeft = Offset(phoneLeft, phoneTop),
            size = Size(phoneW, phoneH),
            cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
            style = Stroke(width = 2.dp.toPx())
        )
        drawLine(
            color = line,
            start = Offset(size.width / 2f - 14.dp.toPx(), phoneTop + 14.dp.toPx()),
            end = Offset(size.width / 2f + 14.dp.toPx(), phoneTop + 14.dp.toPx()),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )

        val lockW = 40.dp.toPx()
        val lockH = 32.dp.toPx()
        val lockLeft = (size.width - lockW) / 2f
        val lockTop = 124.dp.toPx()
        drawRoundRect(
            color = accent,
            topLeft = Offset(lockLeft, lockTop),
            size = Size(lockW, lockH),
            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
            style = Stroke(width = 2.5.dp.toPx())
        )

        val shackleW = 24.dp.toPx()
        val shackleLeft = (size.width - shackleW) / 2f
        val shackle = Path().apply {
            moveTo(shackleLeft, lockTop)
            lineTo(shackleLeft, lockTop - 10.dp.toPx())
            cubicTo(
                shackleLeft,
                lockTop - 26.dp.toPx(),
                shackleLeft + shackleW,
                lockTop - 26.dp.toPx(),
                shackleLeft + shackleW,
                lockTop - 10.dp.toPx()
            )
            lineTo(shackleLeft + shackleW, lockTop)
        }
        drawPath(
            path = shackle,
            color = accent,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
        )
        drawCircle(
            color = accent,
            radius = 3.dp.toPx(),
            center = Offset(size.width / 2f, lockTop + lockH / 2f)
        )
    }
}