package com.dynasty.ringsizer.features.result.presentation.event

import com.dynasty.ringsizer.core.common.sizing.BandWidth
import com.dynasty.ringsizer.core.common.sizing.Finger
import com.dynasty.ringsizer.core.common.sizing.Hand
import com.dynasty.ringsizer.core.common.sizing.SizeSystem

sealed interface ResultEvents {
    data class SystemSelected(val system: SizeSystem) : ResultEvents
    data class BandWidthSelected(val bandWidth: BandWidth) : ResultEvents

    data object SaveClick : ResultEvents
    data object SaveSheetDismiss : ResultEvents
    data class SaveSheetNameChanged(val name: String) : ResultEvents
    data class SaveSheetPersonChanged(val personId: String) : ResultEvents
    data class SaveSheetHandChanged(val hand: Hand) : ResultEvents
    data class SaveSheetFingerChanged(val finger: Finger) : ResultEvents
    data class SaveSheetNoteChanged(val note: String) : ResultEvents
    data object SaveSheetConfirm : ResultEvents

    data object ReplaceConfirm : ResultEvents
    data object ReplaceKeepBoth : ResultEvents

    data object NewPersonDialogDismiss : ResultEvents
    data class NewPersonNameChanged(val name: String) : ResultEvents
    data object NewPersonConfirm : ResultEvents

    data object SavedSnackbarShown : ResultEvents
    data object ErrorDialogDismiss : ResultEvents
}