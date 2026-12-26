package com.dynasty.ringsizer.features.saved.domain.usecase

import com.dynasty.ringsizer.features.saved.domain.repository.SavedRepository

class DeletePersonUseCase(
    private val repository: SavedRepository
) {
    suspend operator fun invoke(personId: String, moveSizesToMe: Boolean): Result<Unit> =
        repository.deletePerson(personId, moveSizesToMe)
}