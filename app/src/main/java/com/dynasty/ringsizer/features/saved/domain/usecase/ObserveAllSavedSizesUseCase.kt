package com.dynasty.ringsizer.features.saved.domain.usecase

import com.dynasty.ringsizer.core.database.entity.SavedSizeEntity
import com.dynasty.ringsizer.features.saved.domain.repository.SavedRepository
import kotlinx.coroutines.flow.Flow

class ObserveAllSavedSizesUseCase(
    private val repository: SavedRepository
) {
    operator fun invoke(): Flow<List<SavedSizeEntity>> = repository.observeAllSavedSizes()
}