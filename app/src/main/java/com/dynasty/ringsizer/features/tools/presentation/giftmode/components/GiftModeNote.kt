package com.dynasty.ringsizer.features.tools.presentation.giftmode.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.R

@Composable
fun GiftModeNote(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.gift_mode_note),
        fontSize = 13.sp,
        lineHeight = 19.5.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}