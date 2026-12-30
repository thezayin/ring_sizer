package com.dynasty.ringsizer.features.result.data.repository

import androidx.room.withTransaction
import com.dynasty.ringsizer.core.common.sizing.BandWidth
import com.dynasty.ringsizer.core.common.sizing.Finger
import com.dynasty.ringsizer.core.common.sizing.Hand
import com.dynasty.ringsizer.core.common.sizing.MeasureMethod
import com.dynasty.ringsizer.core.common.sizing.RingSizingMath
import com.dynasty.ringsizer.core.common.sizing.SizeSystem
import com.dynasty.ringsizer.core.database.RingSizerDatabase
import com.dynasty.ringsizer.core.database.dao.PersonDao
import com.dynasty.ringsizer.core.database.dao.SavedSizeDao
import com.dynasty.ringsizer.core.database.entity.PersonEntity
import com.dynasty.ringsizer.core.database.entity.SavedSizeEntity
import com.dynasty.ringsizer.core.datastore.domain.repository.PreferencesRepository
import com.dynasty.ringsizer.features.result.domain.repository.ResultRepository
import kotlinx.coroutines.flow.first
import java.util.UUID

class ResultRepositoryImpl(
    private val savedSizeDao: SavedSizeDao,
    private val personDao: PersonDao,
    private val preferencesRepository: PreferencesRepository,
    private val database: RingSizerDatabase
) : ResultRepository {

    override suspend fun saveSize(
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
        replaceId: String?
    ): Result<SavedSizeEntity> = runCatching {
        val now = System.currentTimeMillis()
        val circumferenceMm = RingSizingMath.diameterToCircumferenceMm(diameterMm)
        val usSize = RingSizingMath.roundToQuarter(RingSizingMath.diameterToUsRaw(diameterMm))

        val entity = SavedSizeEntity(
            id = UUID.randomUUID().toString(),
            personId = personId,
            name = name.trim().ifEmpty { DEFAULT_NAME },
            diameterMm = diameterMm,
            circumferenceMm = circumferenceMm,
            usSize = usSize,
            method = method.name,
            bandWidth = bandWidth.name,
            isCalibrated = isCalibrated,
            accuracyValueMm = accuracyValueMm,
            hand = hand.name,
            finger = finger.name,
            note = note.trim(),
            createdAt = now,
            updatedAt = now
        )

        if (replaceId != null) {
            database.withTransaction {
                savedSizeDao.deleteById(replaceId)
                savedSizeDao.upsert(entity)
            }
        } else {
            savedSizeDao.upsert(entity)
        }
        entity
    }

    override suspend fun findByPersonHandFinger(
        personId: String,
        hand: Hand,
        finger: Finger
    ): SavedSizeEntity? = savedSizeDao.getByPersonHandFinger(
        personId = personId,
        hand = hand.name,
        finger = finger.name
    )

    override suspend fun getPeople(): List<PersonEntity> = personDao.getAll()

    override suspend fun createPerson(name: String): Result<PersonEntity> = runCatching {
        val trimmed = name.trim()
        require(trimmed.isNotEmpty()) { ERROR_EMPTY_NAME }
        require(personDao.countByName(trimmed) == 0) { ERROR_DUPLICATE_NAME }

        val entity = PersonEntity(
            id = "person_${UUID.randomUUID().toString().take(8)}",
            name = trimmed,
            note = "",
            createdAt = System.currentTimeMillis(),
            isMe = false
        )
        personDao.insert(entity)
        entity
    }

    override suspend fun getLastResultTab(): SizeSystem {
        return runCatching { preferencesRepository.settings.first().lastResultTab }
            .getOrDefault(SizeSystem.US)
    }

    override suspend fun setLastResultTab(system: SizeSystem) {
        preferencesRepository.setLastResultTab(system)
    }

    companion object {
        const val DEFAULT_NAME = "My ring"
        const val ERROR_EMPTY_NAME = "Name cannot be empty"
        const val ERROR_DUPLICATE_NAME = "A person with that name already exists"
    }
}