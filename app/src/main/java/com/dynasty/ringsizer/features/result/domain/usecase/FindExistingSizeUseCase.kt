package com.dynasty.ringsizer.features.result.domain.usecase

import com.dynasty.ringsizer.core.common.sizing.Finger
import com.dynasty.ringsizer.core.common.sizing.Hand
import com.dynasty.ringsizer.core.database.entity.SavedSizeEntity
import com.dynasty.ringsizer.features.result.domain.repository.ResultRepository

class FindExistingSizeUseCase(
    private val repository: ResultRepository
) {
    suspend operator fun invoke(
        personId: String,
        hand: Hand,
        finger: Finger
    ): SavedSizeEntity? = repository.findByPersonHandFinger(personId, hand, finger)
}