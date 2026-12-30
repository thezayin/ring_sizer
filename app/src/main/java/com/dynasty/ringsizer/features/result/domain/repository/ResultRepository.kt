package com.dynasty.ringsizer.features.result.domain.repository

import com.dynasty.ringsizer.core.common.sizing.BandWidth
import com.dynasty.ringsizer.core.common.sizing.Finger
import com.dynasty.ringsizer.core.common.sizing.Hand
import com.dynasty.ringsizer.core.common.sizing.MeasureMethod
import com.dynasty.ringsizer.core.common.sizing.SizeSystem
import com.dynasty.ringsizer.core.database.entity.PersonEntity
import com.dynasty.ringsizer.core.database.entity.SavedSizeEntity

interface ResultRepository {

    suspend fun saveSize(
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
    ): Result<SavedSizeEntity>

    suspend fun findByPersonHandFinger(
        personId: String,
        hand: Hand,
        finger: Finger
    ): SavedSizeEntity?

    suspend fun getPeople(): List<PersonEntity>

    suspend fun createPerson(name: String): Result<PersonEntity>

    suspend fun getLastResultTab(): SizeSystem

    suspend fun setLastResultTab(system: SizeSystem)
}