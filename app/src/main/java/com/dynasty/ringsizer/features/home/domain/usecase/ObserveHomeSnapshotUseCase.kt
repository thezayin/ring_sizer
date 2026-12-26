package com.dynasty.ringsizer.features.home.domain.usecase

import com.dynasty.ringsizer.features.home.domain.model.HomeSnapshot
import com.dynasty.ringsizer.features.home.domain.repository.HomeRepository
import kotlinx.coroutines.flow.Flow

class ObserveHomeSnapshotUseCase(
    private val repository: HomeRepository
) {
    operator fun invoke(): Flow<HomeSnapshot> = repository.observeHomeSnapshot()
}