package com.dynasty.ringsizer.features.home.data.repository

import com.dynasty.ringsizer.core.common.sizing.RingSizingMath
import com.dynasty.ringsizer.core.common.sizing.SizeSystem
import com.dynasty.ringsizer.core.database.dao.PersonDao
import com.dynasty.ringsizer.core.database.dao.SavedSizeDao
import com.dynasty.ringsizer.core.database.entity.PersonEntity
import com.dynasty.ringsizer.core.datastore.domain.repository.PreferencesRepository
import com.dynasty.ringsizer.features.home.domain.model.HomeSnapshot
import com.dynasty.ringsizer.features.home.domain.repository.HomeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class HomeRepositoryImpl(
    private val preferencesRepository: PreferencesRepository,
    private val savedSizeDao: SavedSizeDao,
    private val personDao: PersonDao
) : HomeRepository {

    override fun observeHomeSnapshot(): Flow<HomeSnapshot> = combine(
        preferencesRepository.settings,
        preferencesRepository.calibration,
        savedSizeDao.observeAll(),
        personDao.observeAll()
    ) { settings, calibration, savedSizes, people ->
        val newestFirst = savedSizes.sortedByDescending { it.createdAt }
        val heroSize = newestFirst.firstOrNull { it.personId == PersonEntity.ME_ID }
            ?: newestFirst.firstOrNull()

        val conversion = heroSize?.let {
            RingSizingMath.convertFromDiameter(it.diameterMm)
        }

        val sizeLabel = conversion?.let {
            when (settings.defaultSizeSystem) {
                SizeSystem.US -> it.usLabel
                SizeSystem.UK -> it.ukLabel
                SizeSystem.EU -> it.euLabel
                SizeSystem.JP -> it.jpLabel
            }
        }

        val person = heroSize?.let { size ->
            people.firstOrNull { it.id == size.personId }
        }

        HomeSnapshot(
            isCalibrated = calibration.isCalibrated,
            defaultSizeSystem = settings.defaultSizeSystem,
            savedSizeId = heroSize?.id,
            sizeDisplayLabel = sizeLabel,
            personName = person?.name,
            isMe = person?.isMe == true || heroSize?.personId == PersonEntity.ME_ID,
            isSizeCalibrated = heroSize?.isCalibrated ?: false,
            accuracyValueMm = heroSize?.accuracyValueMm,
            skipPaperStripSteps = settings.skipPaperStripSteps
        )
    }
}