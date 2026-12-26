package com.dynasty.ringsizer.features.saved.presentation.savedsizes.state

import com.dynasty.ringsizer.core.common.sizing.SizeSystem
import com.dynasty.ringsizer.core.database.entity.PersonEntity
import com.dynasty.ringsizer.core.database.entity.SavedSizeEntity

sealed interface SavedFilter {
    data object All : SavedFilter
    data class Person(val personId: String) : SavedFilter
}

data class SavedSizesState(
    val isInitialized: Boolean = false,
    val allSizes: List<SavedSizeEntity> = emptyList(),
    val people: List<PersonEntity> = emptyList(),
    val defaultSizeSystem: SizeSystem = SizeSystem.US,
    val searchQuery: String = "",
    val searchActive: Boolean = false,
    val selectedFilter: SavedFilter = SavedFilter.All,
    val showUndoSnackbar: Boolean = false,
    val undoEntity: SavedSizeEntity? = null
) {
    val filteredSizes: List<SavedSizeEntity>
        get() {
            val byFilter = when (val f = selectedFilter) {
                SavedFilter.All -> allSizes
                is SavedFilter.Person -> allSizes.filter { it.personId == f.personId }
            }
            if (searchQuery.isBlank()) return byFilter
            val q = searchQuery.trim()
            return byFilter.filter {
                it.name.contains(q, ignoreCase = true) ||
                        it.note.contains(q, ignoreCase = true)
            }
        }

    val isTrulyEmpty: Boolean
        get() = allSizes.isEmpty()

    val isNoMatches: Boolean
        get() = !isTrulyEmpty && filteredSizes.isEmpty() && searchQuery.isNotBlank()

    val isFilterEmpty: Boolean
        get() = !isTrulyEmpty && filteredSizes.isEmpty() && searchQuery.isBlank()
}