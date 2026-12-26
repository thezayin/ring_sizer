package com.dynasty.ringsizer.features.tools.domain.usecase

import com.dynasty.ringsizer.core.database.entity.PersonEntity
import com.dynasty.ringsizer.features.tools.domain.repository.ToolsRepository
import kotlinx.coroutines.flow.Flow

class ObservePeopleUseCase(
    private val repository: ToolsRepository
) {
    operator fun invoke(): Flow<List<PersonEntity>> = repository.observePeople()
}