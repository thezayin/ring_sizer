package com.dynasty.ringsizer.features.tools.presentation.guideandtools.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GuideAndToolsSectionHeader(
    text: String,
    modifier: Modifier = Modifier
) {
    val locale = LocalConfiguration.current.locales[0]

    Text(
        text = text.uppercase(locale),
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.8.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(top = 16.dp, bottom = 4.dp)
    )
}