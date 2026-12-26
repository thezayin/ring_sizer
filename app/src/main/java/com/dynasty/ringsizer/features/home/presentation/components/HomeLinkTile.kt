package com.dynasty.ringsizer.features.home.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.designsystem.theme.ringSizerColors

enum class HomeTileIcon(@DrawableRes val iconRes: Int) {
    SAVED(R.drawable.ic_tile_saved),
    GIFT(R.drawable.ic_tile_gift),
    GUIDE(R.drawable.ic_tile_guide)
}

@Composable
fun HomeLinkTile(
    label: String,
    iconType: HomeTileIcon,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = MaterialTheme.ringSizerColors
    val ink = MaterialTheme.colorScheme.onBackground

    val (badgeBg, badgeTint) = when (iconType) {
        HomeTileIcon.SAVED -> extended.goldSoft to extended.gold
        HomeTileIcon.GIFT -> extended.coralSoft to extended.coral
        HomeTileIcon.GUIDE -> extended.indigoSoft to extended.indigo
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = extended.card,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 1.dp,
        modifier = modifier.heightIn(min = 92.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = iconType.iconRes),
                    contentDescription = null,
                    tint = badgeTint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = label,
                fontSize = 13.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = ink,
                modifier = Modifier.padding(top = 10.dp)
            )
        }
    }
}