package com.dynasty.ringsizer.features.saved.presentation.profileedit.state

enum class ProfileEditError {
    EMPTY_NAME,
    DUPLICATE_NAME
}

data class ProfileEditState(
    val isInitialized: Boolean = false,
    val isEditMode: Boolean = false,
    val personId: String? = null,
    val name: String = "",
    val note: String = "",
    val isMe: Boolean = false,
    val nameError: ProfileEditError? = null,
    val isSaving: Boolean = false,
    val showDeleteDialog: Boolean = false,
    val sizeCount: Int = 0,
    val isDeleting: Boolean = false,
    val shouldNavigateBack: Boolean = false,
    val showErrorDialog: Boolean = false
) {
    val canDelete: Boolean
        get() = isEditMode && !isMe && !isDeleting
}