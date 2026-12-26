package com.dynasty.ringsizer.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.core.designsystem.theme.ringSizerColors
import java.util.Locale

@Composable
fun CalibrationBadge(
    isCalibrated: Boolean,
    accuracyMm: Double,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val extended = MaterialTheme.ringSizerColors
    val bgColor = if (isCalibrated) extended.emeraldSoft else MaterialTheme.colorScheme.surface
    val contentColor = if (isCalibrated) extended.emerald else MaterialTheme.colorScheme.onSurfaceVariant

    val text = String.format(
        Locale.getDefault(),
        "%s, ±%.1f mm",
        if (isCalibrated) "Calibrated" else "Estimated",
        accuracyMm
    )

    val badge: @Composable () -> Unit = {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(contentColor)
            )
            Text(
                text = text,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1
            )
        }
    }

    val shape = RoundedCornerShape(100.dp)

    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = shape,
            color = bgColor,
            modifier = modifier
        ) { badge() }
    } else {
        Surface(
            shape = shape,
            color = bgColor,
            modifier = modifier
        ) { badge() }
    }
}