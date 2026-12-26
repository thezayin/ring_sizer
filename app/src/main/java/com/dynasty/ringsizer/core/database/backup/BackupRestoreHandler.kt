package com.dynasty.ringsizer.core.database.backup

import androidx.room.withTransaction
import com.dynasty.ringsizer.core.database.RingSizerDatabase
import com.dynasty.ringsizer.core.database.dao.PersonDao
import com.dynasty.ringsizer.core.database.dao.SavedSizeDao
import com.dynasty.ringsizer.core.database.entity.PersonEntity
import com.dynasty.ringsizer.core.database.entity.SavedSizeEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.util.UUID

/**
 * Restores a [BackupPayload] into the local database without violating
 * foreign keys or silently corrupting existing records.
 */
class BackupRestoreHandler(
    private val database: RingSizerDatabase,
    private val personDao: PersonDao,
    private val savedSizeDao: SavedSizeDao
) {

    suspend fun restore(
        payload: BackupPayload,
        mode: RestoreMode
    ): RestoreResult = withContext(Dispatchers.IO) {
        if (payload.formatVersion > BackupPayload.CURRENT_FORMAT_VERSION) {
            throw IllegalArgumentException(
                "Unsupported backup format ${payload.formatVersion}; " +
                        "this app supports up to ${BackupPayload.CURRENT_FORMAT_VERSION}"
            )
        }
        database.withTransaction {
            when (mode) {
                RestoreMode.MERGE -> restoreMerge(payload)
                RestoreMode.REPLACE -> restoreReplace(payload)
            }
        }
    }

    private suspend fun restoreMerge(payload: BackupPayload): RestoreResult {
        var peopleAdded = 0

        // 1. Build a mapping from backup person IDs → real local IDs.
        val idMap = mutableMapOf<String, String>()

        for (person in payload.people) {
            // "Me" always exists locally with this ID — never insert a duplicate.
            if (person.id == PersonEntity.ME_ID) {
                idMap[person.id] = PersonEntity.ME_ID
                continue
            }

            // Name collision → reuse the existing local person's ID.
            val existingByName = personDao.getByName(person.name)
            if (existingByName != null) {
                idMap[person.id] = existingByName.id
                continue
            }

            // ID collision with a different name → generate a fresh ID so sizes
            // are not silently attached to an unrelated local person.
            val existingById = personDao.getById(person.id)
            if (existingById != null) {
                val newId = generateUniquePersonId()
                personDao.insert(person.copy(id = newId, isMe = false))
                idMap[person.id] = newId
                peopleAdded++
                Timber.tag("BackupRestore").d(
                    "Person ID collision for '%s' (%s) → assigned new ID %s",
                    person.name,
                    person.id,
                    newId
                )
                continue
            }

            // Genuine new person → insert as-is.
            personDao.insert(person.copy(isMe = false))
            idMap[person.id] = person.id
            peopleAdded++
        }

        // 2. Insert sizes with remapped person IDs, skipping colliding size IDs.
        val existingSizeIds = savedSizeDao.getAll().map { it.id }.toSet()
        var sizesInserted = 0
        var sizesSkipped = 0
        val toInsert = mutableListOf<SavedSizeEntity>()

        for (size in payload.savedSizes) {
            if (size.id in existingSizeIds) {
                sizesSkipped++
                Timber.tag("BackupRestore")
                    .d("Skipped colliding size ID %s during merge restore", size.id)
                continue
            }

            val mappedPersonId = idMap[size.personId]
                ?: personDao.getById(size.personId)?.id
                ?: PersonEntity.ME_ID // fallback: attach orphaned size to "Me"

            if (mappedPersonId != size.personId) {
                Timber.tag("BackupRestore")
                    .d("Remapped size %s person %s → %s", size.id, size.personId, mappedPersonId)
            }
            toInsert += size.copy(personId = mappedPersonId)
            sizesInserted++
        }

        if (toInsert.isNotEmpty()) {
            savedSizeDao.upsertAll(toInsert)
        }

        return RestoreResult(
            peopleAdded = peopleAdded,
            sizeCount = sizesInserted,
            skippedSizeCount = sizesSkipped
        )
    }

    private suspend fun restoreReplace(payload: BackupPayload): RestoreResult {
        // 1. Clear everything except the "Me" person.
        savedSizeDao.deleteAll()
        personDao.deleteAllExceptMe()

        // 2. Update local "Me" note if backup contains a "Me" entry.
        val backupMe = payload.people.firstOrNull { it.id == PersonEntity.ME_ID }
        if (backupMe != null) {
            val localMe = personDao.getById(PersonEntity.ME_ID)
            if (localMe != null && localMe.note != backupMe.note) {
                personDao.update(localMe.copy(note = backupMe.note))
            }
        }

        // 3. Insert other people and record valid IDs to prevent FK failures.
        val validPersonIds = mutableSetOf(PersonEntity.ME_ID)
        val nonMe = payload.people.filter { it.id != PersonEntity.ME_ID }
        var peopleAdded = 0
        for (person in nonMe) {
            personDao.insert(person.copy(isMe = false))
            validPersonIds += person.id
            peopleAdded++
        }

        // 4. Insert sizes, remapping any orphaned personId to "Me".
        val validatedSizes = payload.savedSizes.map { size ->
            if (size.personId in validPersonIds) {
                size
            } else {
                Timber.tag("BackupRestore").w(
                    "Orphaned size %s references missing person %s; attaching to Me",
                    size.id,
                    size.personId
                )
                size.copy(personId = PersonEntity.ME_ID)
            }
        }

        if (validatedSizes.isNotEmpty()) {
            savedSizeDao.upsertAll(validatedSizes)
        }

        return RestoreResult(
            peopleAdded = peopleAdded,
            sizeCount = validatedSizes.size,
            skippedSizeCount = 0
        )
    }

    private suspend fun generateUniquePersonId(): String {
        var candidate: String
        do {
            candidate = "person_${UUID.randomUUID().toString().take(8)}"
        } while (personDao.getById(candidate) != null)
        return candidate
    }
}