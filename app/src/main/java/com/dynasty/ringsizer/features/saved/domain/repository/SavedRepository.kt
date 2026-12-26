package com.dynasty.ringsizer.features.saved.domain.repository

import com.dynasty.ringsizer.core.database.entity.PersonEntity
import com.dynasty.ringsizer.core.database.entity.SavedSizeEntity
import kotlinx.coroutines.flow.Flow

interface SavedRepository {
    fun observeAllSavedSizes(): Flow<List<SavedSizeEntity>>
    suspend fun getSizeById(id: String): SavedSizeEntity?
    suspend fun deleteSizeById(id: String)
    suspend fun upsertSize(entity: SavedSizeEntity)
    suspend fun updateSize(entity: SavedSizeEntity)

    fun observeAllPeople(): Flow<List<PersonEntity>>
    suspend fun getPersonById(id: String): PersonEntity?
    suspend fun createPerson(name: String, note: String): Result<PersonEntity>
    suspend fun updatePerson(entity: PersonEntity): Result<PersonEntity>
    suspend fun deletePerson(personId: String, moveSizesToMe: Boolean): Result<Unit>
}