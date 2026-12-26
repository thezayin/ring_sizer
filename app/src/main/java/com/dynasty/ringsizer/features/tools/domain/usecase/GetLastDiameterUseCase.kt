package com.dynasty.ringsizer.features.tools.domain.usecase

import com.dynasty.ringsizer.features.tools.domain.repository.ToolsRepository

class GetLastDiameterUseCase(
    private val repository: ToolsRepository
) {
    suspend operator fun invoke(): Double = repository.getLastCircleDiameterMm()
}