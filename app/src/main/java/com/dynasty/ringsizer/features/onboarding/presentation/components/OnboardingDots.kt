package com.dynasty.ringsizer.features.onboarding.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.dynasty.ringsizer.core.designsystem.theme.ringSizerColors

@Composable
fun OnboardingDots(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier
) {
    val extended = MaterialTheme.ringSizerColors
    val inactiveColor = MaterialTheme.colorScheme.outline

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(pageCount) { index ->
            val isSelected = index == currentPage
            val width by animateDpAsState(
                targetValue = if (isSelected) 24.dp else 8.dp,
                animationSpec = tween(durationMillis = 220),
                label = "onboardingDotWidth"
            )
            val color by animateColorAsState(
                targetValue = if (isSelected) extended.gold else inactiveColor,
                animationSpec = tween(durationMillis = 220),
                label = "onboardingDotColor"
            )

            Box(
                modifier = Modifier
                    .height(8.dp)
                    .width(width)
                    .clip(RoundedCornerShape(100.dp))
                    .background(color)
            )
        }
    }
}