package com.dynasty.ringsizer.features.saved.presentation.profileedit.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.designsystem.components.AppTopBar
import com.dynasty.ringsizer.core.designsystem.components.DialogAction
import com.dynasty.ringsizer.core.designsystem.components.DialogActionStyle
import com.dynasty.ringsizer.core.designsystem.components.DialogTone
import com.dynasty.ringsizer.core.designsystem.components.PrimaryButton
import com.dynasty.ringsizer.core.designsystem.components.RingSizerDialog
import com.dynasty.ringsizer.core.designsystem.theme.ringSizerColors
import com.dynasty.ringsizer.features.saved.presentation.profileedit.state.ProfileEditError
import com.dynasty.ringsizer.features.saved.presentation.profileedit.state.ProfileEditState

@Composable
fun ProfileEditScreenContent(
    state: ProfileEditState,
    onBackClick: () -> Unit,
    onNameChanged: (String) -> Unit,
    onNoteChanged: (String) -> Unit,
    onSaveClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onDeleteDismiss: () -> Unit,
    onDeleteConfirm: (moveSizesToMe: Boolean) -> Unit,
    onErrorDialogDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = MaterialTheme.ringSizerColors

    if (state.showErrorDialog) {
        RingSizerDialog(
            title = stringResource(R.string.save_error_title),
            body = stringResource(R.string.save_error_body),
            actions = listOf(
                DialogAction(
                    label = stringResource(R.string.save_sheet_cancel),
                    style = DialogActionStyle.Main,
                    onClick = onErrorDialogDismiss
                )
            ),
            onDismiss = onErrorDialogDismiss
        )
    }

    if (state.showDeleteDialog) {
        val name = state.name.trim()
        val bodyText = if (state.sizeCount > 0) {
            pluralStringResource(R.plurals.profile_delete_body_with_sizes, state.sizeCount, name, state.sizeCount)
        } else {
            stringResource(R.string.profile_delete_body_empty, name)
        }
        val actions = buildList {
            if (state.sizeCount > 0) {
                add(
                    DialogAction(
                        label = stringResource(R.string.profile_delete_move_to_me),
                        style = DialogActionStyle.Main,
                        onClick = { onDeleteConfirm(true) }
                    )
                )
            }
            add(
                DialogAction(
                    label = stringResource(
                        if (state.sizeCount > 0) R.string.profile_delete_all
                        else R.string.profile_delete_confirm
                    ),
                    style = DialogActionStyle.Destructive,
                    onClick = { onDeleteConfirm(false) }
                )
            )
            add(
                DialogAction(
                    label = stringResource(R.string.save_sheet_cancel),
                    style = DialogActionStyle.Text,
                    onClick = onDeleteDismiss
                )
            )
        }

        RingSizerDialog(
            title = stringResource(R.string.profile_delete_title, name),
            body = bodyText,
            tone = DialogTone.DESTRUCTIVE,
            highlightText = if (state.sizeCount > 0) {
                pluralStringResource(R.plurals.people_size_count, state.sizeCount, state.sizeCount)
            } else null,
            dismissOnOutside = false,
            actions = actions,
            onDismiss = onDeleteDismiss
        )
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp)
                .padding(bottom = 24.dp)
        ) {
            AppTopBar(
                title = stringResource(
                    if (state.isEditMode) R.string.profile_edit_title
                    else R.string.profile_add_title
                ),
                onBackClick = onBackClick
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = extended.card,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        val nameErrorText = when (state.nameError) {
                            ProfileEditError.EMPTY_NAME -> stringResource(R.string.profile_error_empty_name)
                            ProfileEditError.DUPLICATE_NAME -> stringResource(R.string.profile_error_duplicate_name)
                            null -> null
                        }

                        OutlinedTextField(
                            value = state.name,
                            onValueChange = onNameChanged,
                            label = { Text(stringResource(R.string.profile_name_label)) },
                            singleLine = true,
                            isError = nameErrorText != null,
                            supportingText = nameErrorText?.let { msg -> { Text(msg) } },
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = extended.gold,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                cursorColor = extended.gold
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = state.note,
                            onValueChange = onNoteChanged,
                            label = { Text(stringResource(R.string.profile_note_label)) },
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = extended.gold,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                cursorColor = extended.gold
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PrimaryButton(
                    text = stringResource(R.string.profile_save),
                    onClick = onSaveClick,
                    enabled = !state.isSaving
                )

                if (state.isEditMode && !state.isMe) {
                    Button(
                        onClick = onDeleteClick,
                        enabled = !state.isDeleting,
                        shape = RoundedCornerShape(16.dp),
                        elevation = null,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = extended.coralSoft,
                            contentColor = extended.coral
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.profile_delete_button),
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}