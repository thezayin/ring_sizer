package com.dynasty.ringsizer.features.measure.domain.usecase

import com.dynasty.ringsizer.features.measure.domain.repository.MeasureRepository

class SkipPaperStripStepsUseCase(
    private val repository: MeasureRepository
) {
    suspend fun get(): Boolean = repository.getSkipPaperStripSteps()
    suspend fun set(skip: Boolean) = repository.setSkipPaperStripSteps(skip)
}