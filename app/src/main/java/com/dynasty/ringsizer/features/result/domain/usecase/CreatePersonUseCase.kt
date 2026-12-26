package com.dynasty.ringsizer.features.result.domain.usecase

import com.dynasty.ringsizer.core.database.entity.PersonEntity
import com.dynasty.ringsizer.features.result.domain.repository.ResultRepository

class CreatePersonUseCase(
    private val repository: ResultRepository
) {
    suspend operator fun invoke(name: String): Result<PersonEntity> =
        repository.createPerson(name)
}