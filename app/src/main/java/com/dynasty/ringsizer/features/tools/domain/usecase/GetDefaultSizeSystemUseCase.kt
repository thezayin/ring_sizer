package com.dynasty.ringsizer.features.tools.domain.usecase

import com.dynasty.ringsizer.core.common.sizing.SizeSystem
import com.dynasty.ringsizer.features.tools.domain.repository.ToolsRepository

class GetDefaultSizeSystemUseCase(
    private val repository: ToolsRepository
) {
    suspend operator fun invoke(): SizeSystem = repository.getDefaultSizeSystem()
}