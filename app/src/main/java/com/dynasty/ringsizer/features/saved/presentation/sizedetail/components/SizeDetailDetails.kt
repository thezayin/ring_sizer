package com.dynasty.ringsizer.features.saved.presentation.sizedetail.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
import com.dynasty.ringsizer.core.common.sizing.BandWidth
import com.dynasty.ringsizer.core.common.sizing.Finger
import com.dynasty.ringsizer.core.common.sizing.Hand
import com.dynasty.ringsizer.core.common.sizing.MeasureMethod
import com.dynasty.ringsizer.core.common.sizing.RingSizingMath
import com.dynasty.ringsizer.core.database.entity.SavedSizeEntity
import com.dynasty.ringsizer.core.designsystem.components.HairlineDivider
import com.dynasty.ringsizer.core.designsystem.components.KeyValueRow
import com.dynasty.ringsizer.core.designsystem.theme.ringSizerColors
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun SizeDetailDetails(
    size: SavedSizeEntity,
    personName: String?,
    modifier: Modifier = Modifier
) {
    val extended = MaterialTheme.ringSizerColors
    val locale = LocalConfiguration.current.locales[0]
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    val bandWidthEnum = runCatching { BandWidth.valueOf(size.bandWidth) }.getOrNull()
        ?: BandWidth.NARROW
    val handEnum = runCatching { Hand.valueOf(size.hand) }.getOrNull() ?: Hand.RIGHT
    val fingerEnum = runCatching { Finger.valueOf(size.finger) }.getOrNull() ?: Finger.RING
    val methodEnum = runCatching { MeasureMethod.valueOf(size.method) }.getOrNull()
        ?: MeasureMethod.MATCH_RING

    val handLabel = stringResource(handEnum.labelRes)
    val fingerLabel = stringResource(fingerEnum.labelRes).lowercase(locale)
    val bandWidthLabel = stringResource(bandWidthEnum.labelRes)
    val methodLabel = stringResource(methodEnum.labelRes)

    val diameterStr = remember(size.diameterMm, locale) {
        String.format(locale, "%.1f", size.diameterMm)
    }
    val circumferenceStr = remember(size.circumferenceMm, locale) {
        String.format(locale, "%.1f", size.circumferenceMm)
    }
    val accuracyStr = remember(size.accuracyValueMm, locale) {
        String.format(locale, "%.1f", size.accuracyValueMm)
    }
    val dateStr = remember(size.createdAt, locale) {
        SimpleDateFormat("d MMM yyyy", locale).format(Date(size.createdAt))
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Band-width advice banner
        if (bandWidthEnum != BandWidth.NARROW && size.isCalibrated) {
            val advice = RingSizingMath.suggestedUsForBandWidth(size.usSize, bandWidthEnum)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(extended.goldSoft)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = stringResource(R.string.size_detail_advice_fmt, advice),
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = extended.goldDeep
                )
            }
        }

        // Grouped elevated details card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = extended.card,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                KeyValueRow(
                    label = stringResource(R.string.size_detail_person),
                    value = personName ?: "—",
                    showBottomDivider = true
                )
                KeyValueRow(
                    label = stringResource(R.string.size_detail_hand_finger),
                    value = "$handLabel $fingerLabel",
                    showBottomDivider = true
                )
                KeyValueRow(
                    label = stringResource(R.string.result_detail_diameter),
                    value = stringResource(R.string.result_diameter_fmt, diameterStr),
                    showBottomDivider = true
                )
                KeyValueRow(
                    label = stringResource(R.string.result_detail_circumference),
                    value = stringResource(R.string.result_circumference_fmt, circumferenceStr),
                    showBottomDivider = true
                )
                KeyValueRow(
                    label = stringResource(R.string.result_detail_method),
                    value = methodLabel,
                    showBottomDivider = true
                )
                KeyValueRow(
                    label = stringResource(R.string.size_detail_band_width),
                    value = bandWidthLabel,
                    showBottomDivider = true
                )

                // Accuracy row with emerald / muted pill
                val pillBg = if (size.isCalibrated) {
                    extended.emeraldSoft
                } else {
                    MaterialTheme.colorScheme.surface
                }
                val pillContent = if (size.isCalibrated) extended.emerald else muted

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.result_detail_accuracy),
                        fontSize = 15.sp,
                        color = muted
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(pillBg)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(pillContent)
                        )
                        Text(
                            text = stringResource(
                                if (size.isCalibrated) R.string.result_accuracy_calibrated_fmt
                                else R.string.result_accuracy_estimated_fmt,
                                accuracyStr
                            ),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = pillContent
                        )
                    }
                }
                HairlineDivider()

                KeyValueRow(
                    label = stringResource(R.string.size_detail_date),
                    value = dateStr,
                    showBottomDivider = size.note.isNotBlank()
                )

                if (size.note.isNotBlank()) {
                    KeyValueRow(
                        label = stringResource(R.string.size_detail_note),
                        value = size.note,
                        showBottomDivider = false
                    )
                }
            }
        }
    }
}