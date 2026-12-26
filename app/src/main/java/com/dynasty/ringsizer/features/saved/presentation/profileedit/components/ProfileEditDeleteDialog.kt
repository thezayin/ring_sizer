package com.dynasty.ringsizer.features.saved.presentation.profileedit.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dynasty.ringsizer.R

@Composable
fun ProfileEditDeleteDialog(
    personName: String,
    sizeCount: Int,
    onConfirm: (moveToMe: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val sizeWord = if (sizeCount == 1) {
        stringResource(R.string.people_size_singular)
    } else {
        stringResource(R.string.people_size_plural)
    }

    val bodyText = if (sizeCount == 0) {
        stringResource(R.string.profile_edit_delete_no_sizes)
    } else {
        stringResource(R.string.profile_edit_delete_has_sizes_fmt, sizeCount, sizeWord)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = stringResource(R.string.profile_edit_delete_title_fmt, personName))
        },
        text = { Text(text = bodyText) },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onDismiss) {
                    Text(text = stringResource(R.string.profile_edit_delete_cancel))
                }
                if (sizeCount == 0) {
                    TextButton(onClick = { onConfirm(false) }) {
                        Text(
                            text = stringResource(R.string.profile_edit_delete_single),
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Medium
                        )
                    }
                } else {
                    TextButton(onClick = { onConfirm(true) }) {
                        Text(
                            text = stringResource(
                                R.string.profile_edit_delete_move_fmt,
                                sizeCount,
                                sizeWord
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    TextButton(onClick = { onConfirm(false) }) {
                        Text(
                            text = stringResource(
                                R.string.profile_edit_delete_remove_fmt,
                                sizeCount,
                                sizeWord
                            ),
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    )
}