package com.dynasty.ringsizer.features.saved.domain.usecase

import com.dynasty.ringsizer.core.database.entity.SavedSizeEntity
import com.dynasty.ringsizer.features.saved.domain.repository.SavedRepository

class GetSizeByIdUseCase(
    private val repository: SavedRepository
) {
    suspend operator fun invoke(id: String): SavedSizeEntity? = repository.getSizeById(id)
}