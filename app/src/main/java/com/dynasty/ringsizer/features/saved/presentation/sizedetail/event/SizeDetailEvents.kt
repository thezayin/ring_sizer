package com.dynasty.ringsizer.features.saved.presentation.sizedetail.event

import com.dynasty.ringsizer.core.common.sizing.BandWidth
import com.dynasty.ringsizer.core.common.sizing.Finger
import com.dynasty.ringsizer.core.common.sizing.Hand
import com.dynasty.ringsizer.core.common.sizing.SizeSystem
import com.dynasty.ringsizer.core.database.entity.SavedSizeEntity

sealed interface SizeDetailEvents {
    data class SystemSelected(val system: SizeSystem) : SizeDetailEvents

    data object EditClick : SizeDetailEvents
    data object EditDismiss : SizeDetailEvents
    data class EditNameChanged(val name: String) : SizeDetailEvents
    data class EditPersonChanged(val personId: String) : SizeDetailEvents
    data class EditHandChanged(val hand: Hand) : SizeDetailEvents
    data class EditFingerChanged(val finger: Finger) : SizeDetailEvents
    data class EditBandWidthChanged(val bandWidth: BandWidth) : SizeDetailEvents
    data class EditNoteChanged(val note: String) : SizeDetailEvents
    data object EditSave : SizeDetailEvents

    data object NewPersonDialogDismiss : SizeDetailEvents
    data class NewPersonNameChanged(val name: String) : SizeDetailEvents
    data object NewPersonConfirm : SizeDetailEvents

    data object DeleteClick : SizeDetailEvents
    data object DeleteDismiss : SizeDetailEvents
    data object DeleteConfirm : SizeDetailEvents
    data class DeleteCompleted(val entity: SavedSizeEntity) : SizeDetailEvents

    data object UndoDelete : SizeDetailEvents
    data object UndoSnackbarShown : SizeDetailEvents

    data object ErrorDialogDismiss : SizeDetailEvents
    data object NavigateBackHandled : SizeDetailEvents
}