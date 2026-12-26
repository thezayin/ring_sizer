package com.dynasty.ringsizer.features.result.domain.usecase

import com.dynasty.ringsizer.core.common.sizing.SizeSystem
import com.dynasty.ringsizer.features.result.domain.repository.ResultRepository

class SetLastResultTabUseCase(
    private val repository: ResultRepository
) {
    suspend operator fun invoke(system: SizeSystem) = repository.setLastResultTab(system)
}