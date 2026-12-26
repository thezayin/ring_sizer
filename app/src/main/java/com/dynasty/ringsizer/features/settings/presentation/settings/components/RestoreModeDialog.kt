package com.dynasty.ringsizer.features.settings.presentation.settings.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.database.backup.RestoreMode
import com.dynasty.ringsizer.core.designsystem.components.DialogAction
import com.dynasty.ringsizer.core.designsystem.components.DialogActionStyle
import com.dynasty.ringsizer.core.designsystem.components.DialogTone
import com.dynasty.ringsizer.core.designsystem.components.RingSizerDialog

@Composable
fun RestoreModeDialog(
    onConfirm: (RestoreMode) -> Unit,
    onDismiss: () -> Unit
) {
    RingSizerDialog(
        title = stringResource(R.string.restore_dialog_title),
        body = stringResource(R.string.restore_dialog_body),
        tone = DialogTone.WARNING,
        dismissOnOutside = true,
        actions = listOf(
            DialogAction(
                label = stringResource(R.string.restore_dialog_merge),
                style = DialogActionStyle.Main,
                onClick = { onConfirm(RestoreMode.MERGE) }
            ),
            DialogAction(
                label = stringResource(R.string.restore_dialog_replace),
                style = DialogActionStyle.Destructive,
                onClick = { onConfirm(RestoreMode.REPLACE) }
            ),
            DialogAction(
                label = stringResource(R.string.restore_dialog_cancel),
                style = DialogActionStyle.Text,
                onClick = onDismiss
            )
        ),
        onDismiss = onDismiss
    )
}