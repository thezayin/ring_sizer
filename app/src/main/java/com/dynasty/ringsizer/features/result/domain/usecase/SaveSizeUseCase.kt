package com.dynasty.ringsizer.features.result.domain.usecase

import com.dynasty.ringsizer.core.common.sizing.BandWidth
import com.dynasty.ringsizer.core.common.sizing.Finger
import com.dynasty.ringsizer.core.common.sizing.Hand
import com.dynasty.ringsizer.core.common.sizing.MeasureMethod
import com.dynasty.ringsizer.core.database.entity.SavedSizeEntity
import com.dynasty.ringsizer.features.result.domain.repository.ResultRepository

class SaveSizeUseCase(
    private val repository: ResultRepository
) {
    suspend operator fun invoke(
        name: String,
        personId: String,
        diameterMm: Double,
        method: MeasureMethod,
        bandWidth: BandWidth,
        isCalibrated: Boolean,
        accuracyValueMm: Double,
        hand: Hand,
        finger: Finger,
        note: String,
        replaceId: String? = null
    ): Result<SavedSizeEntity> = repository.saveSize(
        name = name,
        personId = personId,
        diameterMm = diameterMm,
        method = method,
        bandWidth = bandWidth,
        isCalibrated = isCalibrated,
        accuracyValueMm = accuracyValueMm,
        hand = hand,
        finger = finger,
        note = note,
        replaceId = replaceId
    )
}