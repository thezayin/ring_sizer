package com.dynasty.ringsizer.features.tools.data.repository

import com.dynasty.ringsizer.core.common.sizing.RingSizingMath
import com.dynasty.ringsizer.core.common.sizing.SizeSystem
import com.dynasty.ringsizer.core.database.dao.PersonDao
import com.dynasty.ringsizer.core.database.entity.PersonEntity
import com.dynasty.ringsizer.core.datastore.domain.repository.PreferencesRepository
import com.dynasty.ringsizer.features.tools.domain.repository.ToolsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class ToolsRepositoryImpl(
    private val personDao: PersonDao,
    private val preferencesRepository: PreferencesRepository
) : ToolsRepository {

    override fun observePeople(): Flow<List<PersonEntity>> =
        personDao.observeAll()

    override suspend fun getLastCircleDiameterMm(): Double =
        runCatching { preferencesRepository.settings.first().lastCircleDiameterMm }
            .getOrDefault(RingSizingMath.DEFAULT_DIAMETER_MM)

    override suspend fun getDefaultSizeSystem(): SizeSystem =
        runCatching { preferencesRepository.settings.first().defaultSizeSystem }
            .getOrDefault(SizeSystem.US)
}