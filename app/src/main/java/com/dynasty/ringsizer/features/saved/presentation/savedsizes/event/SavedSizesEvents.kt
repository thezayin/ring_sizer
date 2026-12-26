package com.dynasty.ringsizer.features.saved.presentation.savedsizes.event

import com.dynasty.ringsizer.core.database.entity.SavedSizeEntity
import com.dynasty.ringsizer.features.saved.presentation.savedsizes.state.SavedFilter

sealed interface SavedSizesEvents {
    data object SearchToggle : SavedSizesEvents
    data class SearchQueryChanged(val query: String) : SavedSizesEvents
    data class FilterSelected(val filter: SavedFilter) : SavedSizesEvents
    data class SizeDeleted(val entity: SavedSizeEntity) : SavedSizesEvents
    data object UndoDelete : SavedSizesEvents
    data object UndoSnackbarShown : SavedSizesEvents
}