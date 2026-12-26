package com.dynasty.ringsizer.features.saved.data.repository

import androidx.room.withTransaction
import com.dynasty.ringsizer.core.database.RingSizerDatabase
import com.dynasty.ringsizer.core.database.dao.PersonDao
import com.dynasty.ringsizer.core.database.dao.SavedSizeDao
import com.dynasty.ringsizer.core.database.entity.PersonEntity
import com.dynasty.ringsizer.core.database.entity.SavedSizeEntity
import com.dynasty.ringsizer.features.saved.domain.repository.SavedRepository
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class SavedRepositoryImpl(
    private val savedSizeDao: SavedSizeDao,
    private val personDao: PersonDao,
    private val database: RingSizerDatabase
) : SavedRepository {

    override fun observeAllSavedSizes(): Flow<List<SavedSizeEntity>> =
        savedSizeDao.observeAll()

    override suspend fun getSizeById(id: String): SavedSizeEntity? =
        savedSizeDao.getById(id)

    override suspend fun deleteSizeById(id: String) {
        savedSizeDao.deleteById(id)
    }

    override suspend fun upsertSize(entity: SavedSizeEntity) {
        savedSizeDao.upsert(entity)
    }

    override suspend fun updateSize(entity: SavedSizeEntity) {
        savedSizeDao.update(entity)
    }

    override fun observeAllPeople(): Flow<List<PersonEntity>> =
        personDao.observeAll()

    override suspend fun getPersonById(id: String): PersonEntity? =
        personDao.getById(id)

    override suspend fun createPerson(name: String, note: String): Result<PersonEntity> =
        runCatching {
            val trimmedName = name.trim()
            require(trimmedName.isNotEmpty()) { ERROR_EMPTY_NAME }
            require(personDao.countByName(trimmedName) == 0) { ERROR_DUPLICATE_NAME }

            val entity = PersonEntity(
                id = "person_${UUID.randomUUID().toString().take(8)}",
                name = trimmedName,
                note = note.trim(),
                createdAt = System.currentTimeMillis(),
                isMe = false
            )
            personDao.insert(entity)
            entity
        }

    override suspend fun updatePerson(entity: PersonEntity): Result<PersonEntity> =
        runCatching {
            val trimmedName = entity.name.trim()
            require(trimmedName.isNotEmpty()) { ERROR_EMPTY_NAME }
            require(personDao.countByName(trimmedName, excludeId = entity.id) == 0) {
                ERROR_DUPLICATE_NAME
            }

            val updated = entity.copy(name = trimmedName, note = entity.note.trim())
            personDao.update(updated)
            updated
        }

    override suspend fun deletePerson(personId: String, moveSizesToMe: Boolean): Result<Unit> =
        runCatching {
            database.withTransaction {
                if (moveSizesToMe) {
                    savedSizeDao.reassignPerson(personId, PersonEntity.ME_ID)
                }
                // deleteById only deletes non-Me rows (SQL guards `is_me = 0`)
                personDao.deleteById(personId)
                // If moveSizesToMe was false, FK CASCADE removes their sizes
            }
        }

    companion object {
        const val ERROR_EMPTY_NAME = "Name cannot be empty"
        const val ERROR_DUPLICATE_NAME = "A person with that name already exists"
    }
}