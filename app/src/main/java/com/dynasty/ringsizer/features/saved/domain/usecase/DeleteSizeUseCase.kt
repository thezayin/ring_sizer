package com.dynasty.ringsizer.features.saved.domain.usecase

import com.dynasty.ringsizer.features.saved.domain.repository.SavedRepository

class DeleteSizeUseCase(
    private val repository: SavedRepository
) {
    suspend operator fun invoke(id: String) = repository.deleteSizeById(id)
}