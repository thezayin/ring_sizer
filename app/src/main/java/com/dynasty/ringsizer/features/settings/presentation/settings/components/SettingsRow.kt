package com.dynasty.ringsizer.features.settings.presentation.settings.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.designsystem.components.HairlineDivider
import com.dynasty.ringsizer.core.designsystem.theme.ringSizerColors

@Composable
fun SettingsRow(
    title: String,
    subtitle: String? = null,
    trailingText: String? = null,
    isDestructive: Boolean = false,
    showBottomDivider: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = MaterialTheme.ringSizerColors
    val titleColor = if (isDestructive) {
        extended.coral
    } else {
        MaterialTheme.colorScheme.onBackground
    }
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp)
                .clickable(onClick = onClick)
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.5.sp,
                    fontWeight = if (isDestructive) FontWeight.SemiBold else FontWeight.Medium,
                    color = titleColor
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        fontSize = 12.5.sp,
                        lineHeight = 17.5.sp,
                        color = muted,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
            if (!trailingText.isNullOrBlank()) {
                Text(
                    text = trailingText,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = muted
                )
            }
            if (!isDestructive) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_chevron_right),
                    contentDescription = null,
                    tint = muted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        if (showBottomDivider) {
            HairlineDivider()
        }
    }
}