package com.dynasty.ringsizer.features.tools.presentation.giftmode.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.database.entity.PersonEntity
import com.dynasty.ringsizer.core.designsystem.theme.ringSizerColors

@Composable
fun GiftModeForPickerDialog(
    people: List<PersonEntity>,
    selectedForId: String?,
    onSelect: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    val extended = MaterialTheme.ringSizerColors

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = extended.card,
        title = { Text(text = stringResource(R.string.gift_mode_for_label)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ForOption(
                    label = stringResource(R.string.gift_mode_someone_new),
                    selected = selectedForId == null,
                    onClick = {
                        onSelect(null)
                        onDismiss()
                    }
                )
                people.forEach { person ->
                    ForOption(
                        label = person.name,
                        selected = selectedForId == person.id,
                        onClick = {
                            onSelect(person.id)
                            onDismiss()
                        }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.save_sheet_cancel))
            }
        }
    )
}

@Composable
private fun ForOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val extended = MaterialTheme.ringSizerColors

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) extended.goldSoft else MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            fontSize = 16.sp,
            color = if (selected) extended.goldDeep else MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp)
        )
    }
}