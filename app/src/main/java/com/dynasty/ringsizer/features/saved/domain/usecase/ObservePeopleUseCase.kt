package com.dynasty.ringsizer.features.saved.domain.usecase

import com.dynasty.ringsizer.core.database.entity.PersonEntity
import com.dynasty.ringsizer.features.saved.domain.repository.SavedRepository
import kotlinx.coroutines.flow.Flow

class ObservePeopleUseCase(
    private val repository: SavedRepository
) {
    operator fun invoke(): Flow<List<PersonEntity>> = repository.observeAllPeople()
}