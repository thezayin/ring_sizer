package com.dynasty.ringsizer.features.saved.domain.usecase

import com.dynasty.ringsizer.core.database.entity.SavedSizeEntity
import com.dynasty.ringsizer.features.saved.domain.repository.SavedRepository

class UndoDeleteSizeUseCase(
    private val repository: SavedRepository
) {
    suspend operator fun invoke(entity: SavedSizeEntity) = repository.upsertSize(entity)
}