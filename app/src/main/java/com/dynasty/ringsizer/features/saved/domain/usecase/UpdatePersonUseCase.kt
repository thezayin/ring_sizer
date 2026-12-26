package com.dynasty.ringsizer.features.saved.domain.usecase

import com.dynasty.ringsizer.core.database.entity.PersonEntity
import com.dynasty.ringsizer.features.saved.domain.repository.SavedRepository

class UpdatePersonUseCase(
    private val repository: SavedRepository
) {
    suspend operator fun invoke(entity: PersonEntity): Result<PersonEntity> =
        repository.updatePerson(entity)
}