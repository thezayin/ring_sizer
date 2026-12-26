package com.dynasty.ringsizer.features.tools.presentation.widthguide.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.core.designsystem.theme.ringSizerColors

@Composable
fun WidthGuidePreview(
    widthMm: Double,
    suggestedUsLabel: String,
    modifier: Modifier = Modifier
) {
    val extended = MaterialTheme.ringSizerColors
    val barHeight by animateDpAsState(
        targetValue = (widthMm * 2.4).dp.coerceIn(6.dp, 28.dp),
        animationSpec = tween(durationMillis = 160),
        label = "widthGuideBarHeight"
    )
    val locale = LocalLocale.current.platformLocale
    val formattedWidth = String.format(locale, "%.1f mm", widthMm)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = extended.card,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .height(40.dp)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(128.dp)
                        .height(barHeight)
                        .clip(RoundedCornerShape(100.dp))
                        .background(extended.gold)
                )
            }
            Text(
                text = formattedWidth,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(100.dp))
                    .background(extended.goldSoft)
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "Try US $suggestedUsLabel",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = extended.goldDeep
                )
            }
        }
    }
}