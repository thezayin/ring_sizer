package com.dynasty.ringsizer.features.saved.presentation.profileedit.event

sealed interface ProfileEditEvents {
    data class NameChanged(val text: String) : ProfileEditEvents
    data class NoteChanged(val text: String) : ProfileEditEvents

    data object SaveClick : ProfileEditEvents

    data object DeleteClick : ProfileEditEvents
    data object DeleteDismiss : ProfileEditEvents
    data class DeleteConfirm(val moveSizesToMe: Boolean) : ProfileEditEvents

    data object ErrorDialogDismiss : ProfileEditEvents
    data object NavigateBackHandled : ProfileEditEvents
}