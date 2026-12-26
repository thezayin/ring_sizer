package com.dynasty.ringsizer.features.result.presentation.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.common.sizing.BandWidth
import com.dynasty.ringsizer.core.designsystem.components.SegmentedControl
import com.dynasty.ringsizer.core.designsystem.theme.ringSizerColors

@Composable
fun ResultBandWidthSection(
    bandWidth: BandWidth,
    adviceUs: String?,
    onBandWidthSelected: (BandWidth) -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = MaterialTheme.ringSizerColors
    val barTargetWidth = when (bandWidth) {
        BandWidth.NARROW -> 14.dp
        BandWidth.MEDIUM -> 26.dp
        BandWidth.WIDE -> 38.dp
    }
    val barWidth by animateDpAsState(
        targetValue = barTargetWidth,
        animationSpec = tween(durationMillis = 200),
        label = "bandWidthBar"
    )
    val bandMmLabel = when (bandWidth) {
        BandWidth.NARROW -> "< 6 mm"
        BandWidth.MEDIUM -> "6–7.9 mm"
        BandWidth.WIDE -> "8+ mm"
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = extended.card,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.result_band_width_label),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(barWidth)
                            .height(6.dp)
                            .clip(RoundedCornerShape(100.dp))
                            .background(extended.gold)
                    )
                    Text(
                        text = bandMmLabel,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            SegmentedControl(
                options = BandWidth.entries.toList(),
                selected = bandWidth,
                onSelect = onBandWidthSelected,
                label = { stringResource(it.labelRes) }
            )

            if (adviceUs != null) {
                Text(
                    text = stringResource(R.string.result_band_advice_fmt, adviceUs),
                    fontSize = 13.sp,
                    lineHeight = 18.5.sp,
                    color = extended.goldDeep,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}