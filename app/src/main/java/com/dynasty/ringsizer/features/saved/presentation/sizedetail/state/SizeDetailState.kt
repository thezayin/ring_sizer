package com.dynasty.ringsizer.features.saved.presentation.sizedetail.state

import com.dynasty.ringsizer.core.common.sizing.BandWidth
import com.dynasty.ringsizer.core.common.sizing.Finger
import com.dynasty.ringsizer.core.common.sizing.Hand
import com.dynasty.ringsizer.core.common.sizing.RingSizeConversion
import com.dynasty.ringsizer.core.common.sizing.SizeSystem
import com.dynasty.ringsizer.core.database.entity.PersonEntity
import com.dynasty.ringsizer.core.database.entity.SavedSizeEntity

data class SizeDetailState(
    val isInitialized: Boolean = false,
    val sizeId: String = "",
    val size: SavedSizeEntity? = null,
    val personName: String? = null,
    val people: List<PersonEntity> = emptyList(),
    val conversion: RingSizeConversion? = null,
    val selectedSystem: SizeSystem = SizeSystem.US,
    val showEditSheet: Boolean = false,
    val editSheet: EditSheetState = EditSheetState(),
    val showDeleteDialog: Boolean = false,
    val isDeleting: Boolean = false,
    val showUndoSnackbar: Boolean = false,
    val deletedEntity: SavedSizeEntity? = null,
    val shouldNavigateBack: Boolean = false,
    val showErrorDialog: Boolean = false
) {
    val bandWidth: BandWidth
        get() = size?.bandWidth
            ?.let { runCatching { BandWidth.valueOf(it) }.getOrNull() }
            ?: BandWidth.NARROW

    val hand: Hand
        get() = size?.hand
            ?.let { runCatching { Hand.valueOf(it) }.getOrNull() }
            ?: Hand.RIGHT

    val finger: Finger
        get() = size?.finger
            ?.let { runCatching { Finger.valueOf(it) }.getOrNull() }
            ?: Finger.RING

    val isWideBand: Boolean
        get() = bandWidth != BandWidth.NARROW
}

data class EditSheetState(
    val name: String = "",
    val personId: String = "",
    val hand: Hand = Hand.RIGHT,
    val finger: Finger = Finger.RING,
    val bandWidth: BandWidth = BandWidth.NARROW,
    val note: String = "",
    val showNewPersonDialog: Boolean = false,
    val newPersonName: String = "",
    val newPersonError: String? = null,
    val isSaving: Boolean = false
) {
    companion object {
        const val NEW_PERSON_SENTINEL = "__new_person__"
    }
}