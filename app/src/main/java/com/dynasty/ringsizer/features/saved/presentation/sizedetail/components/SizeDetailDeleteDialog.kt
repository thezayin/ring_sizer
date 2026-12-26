package com.dynasty.ringsizer.features.saved.presentation.sizedetail.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.designsystem.components.DialogAction
import com.dynasty.ringsizer.core.designsystem.components.DialogActionStyle
import com.dynasty.ringsizer.core.designsystem.components.DialogTone
import com.dynasty.ringsizer.core.designsystem.components.RingSizerDialog

@Composable
fun SizeDetailDeleteDialog(
    sizeName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    RingSizerDialog(
        title = stringResource(R.string.size_detail_delete_title),
        body = stringResource(R.string.size_detail_delete_body, sizeName),
        tone = DialogTone.DESTRUCTIVE,
        highlightText = sizeName,
        dismissOnOutside = false,
        actions = listOf(
            DialogAction(
                label = stringResource(R.string.size_detail_delete_cancel),
                style = DialogActionStyle.Main,
                onClick = onDismiss
            ),
            DialogAction(
                label = stringResource(R.string.size_detail_delete_confirm),
                style = DialogActionStyle.Destructive,
                onClick = onConfirm
            )
        ),
        onDismiss = onDismiss
    )
}