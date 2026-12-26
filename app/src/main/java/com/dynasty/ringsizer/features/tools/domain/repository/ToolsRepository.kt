package com.dynasty.ringsizer.features.tools.domain.repository

import com.dynasty.ringsizer.core.common.sizing.SizeSystem
import com.dynasty.ringsizer.core.database.entity.PersonEntity
import kotlinx.coroutines.flow.Flow

interface ToolsRepository {
    fun observePeople(): Flow<List<PersonEntity>>
    suspend fun getLastCircleDiameterMm(): Double
    suspend fun getDefaultSizeSystem(): SizeSystem
}