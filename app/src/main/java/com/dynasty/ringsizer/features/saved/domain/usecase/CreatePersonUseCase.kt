package com.dynasty.ringsizer.features.saved.domain.usecase

import com.dynasty.ringsizer.core.database.entity.PersonEntity
import com.dynasty.ringsizer.features.saved.domain.repository.SavedRepository

class CreatePersonUseCase(
    private val repository: SavedRepository
) {
    suspend operator fun invoke(name: String, note: String = ""): Result<PersonEntity> =
        repository.createPerson(name, note)
}