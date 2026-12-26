package com.dynasty.ringsizer.features.saved.presentation.profileedit.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.features.saved.presentation.profileedit.state.ProfileEditError

@Composable
fun ProfileEditForm(
    name: String,
    note: String,
    nameError: ProfileEditError?,
    onNameChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text(stringResource(R.string.profile_edit_name_label)) },
            placeholder = { Text(stringResource(R.string.profile_edit_name_hint)) },
            singleLine = true,
            isError = nameError != null,
            supportingText = if (nameError != null) {
                {
                    Text(
                        text = stringResource(
                            when (nameError) {
                                ProfileEditError.EMPTY_NAME ->
                                    R.string.profile_edit_error_empty
                                ProfileEditError.DUPLICATE_NAME ->
                                    R.string.profile_edit_error_duplicate
                            }
                        ),
                        fontSize = 13.sp
                    )
                }
            } else {
                null
            },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = note,
            onValueChange = onNoteChange,
            label = { Text(stringResource(R.string.profile_edit_note_label)) },
            placeholder = {
                Text(
                    text = stringResource(R.string.profile_edit_note_hint),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            singleLine = false,
            maxLines = 3,
            modifier = Modifier.fillMaxWidth()
        )
    }
}