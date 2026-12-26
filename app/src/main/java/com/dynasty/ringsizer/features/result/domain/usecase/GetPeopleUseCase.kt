package com.dynasty.ringsizer.features.result.domain.usecase

import com.dynasty.ringsizer.core.database.entity.PersonEntity
import com.dynasty.ringsizer.features.result.domain.repository.ResultRepository

class GetPeopleUseCase(
    private val repository: ResultRepository
) {
    suspend operator fun invoke(): List<PersonEntity> = repository.getPeople()
}