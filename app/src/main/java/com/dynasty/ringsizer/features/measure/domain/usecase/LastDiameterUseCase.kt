package com.dynasty.ringsizer.features.measure.domain.usecase

import com.dynasty.ringsizer.features.measure.domain.repository.MeasureRepository

class LastDiameterUseCase(
    private val repository: MeasureRepository
) {
    suspend fun get(): Double = repository.getLastCircleDiameterMm()
    suspend fun save(diameterMm: Double) = repository.setLastCircleDiameterMm(diameterMm)
}