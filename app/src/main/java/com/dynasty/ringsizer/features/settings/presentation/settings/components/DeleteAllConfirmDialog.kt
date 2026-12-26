package com.dynasty.ringsizer.features.settings.presentation.settings.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.designsystem.components.DialogAction
import com.dynasty.ringsizer.core.designsystem.components.DialogActionStyle
import com.dynasty.ringsizer.core.designsystem.components.DialogTone
import com.dynasty.ringsizer.core.designsystem.components.RingSizerDialog

@Composable
fun DeleteAllConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    RingSizerDialog(
        title = stringResource(R.string.settings_delete_all_title),
        body = stringResource(R.string.settings_delete_all_body),
        tone = DialogTone.DESTRUCTIVE,
        highlightText = stringResource(R.string.settings_delete_all_highlight),
        dismissOnOutside = false,
        actions = listOf(
            DialogAction(
                label = stringResource(R.string.settings_dialog_cancel),
                style = DialogActionStyle.Main,
                onClick = onDismiss
            ),
            DialogAction(
                label = stringResource(R.string.settings_delete_all_confirm),
                style = DialogActionStyle.Destructive,
                onClick = onConfirm
            )
        ),
        onDismiss = onDismiss
    )
}