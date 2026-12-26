package com.dynasty.ringsizer.features.saved.presentation.savedsizes.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.common.sizing.Finger
import com.dynasty.ringsizer.core.common.sizing.Hand
import com.dynasty.ringsizer.core.common.sizing.MeasureMethod
import com.dynasty.ringsizer.core.common.sizing.RingSizingMath
import com.dynasty.ringsizer.core.common.sizing.SizeSystem
import com.dynasty.ringsizer.core.database.entity.SavedSizeEntity
import com.dynasty.ringsizer.core.designsystem.theme.ringSizerColors
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun SavedSizeRow(
    size: SavedSizeEntity,
    defaultSizeSystem: SizeSystem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = MaterialTheme.ringSizerColors
    val locale = LocalConfiguration.current.locales[0]

    val conversion = remember(size.diameterMm) {
        RingSizingMath.convertFromDiameter(size.diameterMm)
    }
    val sizeLabel = when (defaultSizeSystem) {
        SizeSystem.US -> conversion.usLabel
        SizeSystem.UK -> conversion.ukLabel
        SizeSystem.EU -> conversion.euLabel
        SizeSystem.JP -> conversion.jpLabel
    }
    val systemShort = stringResource(defaultSizeSystem.labelRes)

    val handEnum = runCatching { Hand.valueOf(size.hand) }.getOrNull()
    val handLabel = if (handEnum != null) stringResource(handEnum.labelRes) else size.hand
    val fingerEnum = runCatching { Finger.valueOf(size.finger) }.getOrNull()
    val fingerRaw = if (fingerEnum != null) {
        stringResource(fingerEnum.labelRes)
    } else {
        size.finger
    }
    val fingerLabel = fingerRaw.lowercase(locale)

    val methodEnum = runCatching { MeasureMethod.valueOf(size.method) }.getOrNull()
    val dotColor = if (methodEnum == MeasureMethod.PAPER_STRIP) {
        extended.indigo
    } else {
        extended.gold
    }

    val dateStr = remember(size.createdAt, locale) {
        SimpleDateFormat("d MMM yyyy", locale).format(Date(size.createdAt))
    }
    val diameterStr = remember(size.diameterMm, locale) {
        String.format(locale, "%.1f", size.diameterMm)
    }

    val meta = stringResource(
        R.string.saved_sizes_meta_fmt,
        handLabel,
        fingerLabel,
        diameterStr,
        dateStr
    )

    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        shape = RoundedCornerShape(18.dp),
        color = extended.card,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = size.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1
                )
                Text(
                    text = meta,
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(extended.goldSoft)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "$systemShort$sizeLabel",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = extended.goldDeep,
                    maxLines = 1
                )
            }
        }
    }
}