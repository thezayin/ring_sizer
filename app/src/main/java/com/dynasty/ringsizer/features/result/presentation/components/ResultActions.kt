package com.dynasty.ringsizer.features.result.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.designsystem.theme.ringSizerColors

@Composable
fun ResultActions(
    isSaved: Boolean,
    isSaving: Boolean,
    onShareClick: () -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = MaterialTheme.ringSizerColors
    val shape = RoundedCornerShape(16.dp)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Button(
            onClick = onShareClick,
            shape = shape,
            elevation = null,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onBackground
            ),
            modifier = Modifier
                .weight(1f)
                .height(54.dp)
        ) {
            Text(
                text = stringResource(R.string.result_share),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.1).sp
            )
        }

        Button(
            onClick = onSaveClick,
            enabled = !isSaved && !isSaving,
            shape = shape,
            elevation = null,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isSaved) extended.emerald else MaterialTheme.colorScheme.onBackground,
                contentColor = if (isSaved) Color.White else MaterialTheme.colorScheme.background,
                disabledContainerColor = if (isSaved) {
                    extended.emerald
                } else {
                    MaterialTheme.colorScheme.surface
                },
                disabledContentColor = if (isSaved) {
                    Color.White
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            ),
            modifier = Modifier
                .weight(1.35f)
                .height(54.dp)
        ) {
            Text(
                text = stringResource(
                    if (isSaved) R.string.result_saved
                    else R.string.result_save
                ),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.1).sp
            )
        }
    }
}