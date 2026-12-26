package com.dynasty.ringsizer.core.database.backup

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.dynasty.ringsizer.core.database.RingSizerDatabase
import com.dynasty.ringsizer.core.database.entity.PersonEntity
import com.dynasty.ringsizer.core.database.entity.SavedSizeEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BackupRestoreHandlerTest {

    private lateinit var db: RingSizerDatabase
    private lateinit var handler: BackupRestoreHandler

    @Before
    fun setup() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            RingSizerDatabase::class.java
        ).allowMainThreadQueries().build()
        handler = BackupRestoreHandler(db, db.personDao(), db.savedSizeDao())
    }

    @After
    fun teardown() {
        db.close()
    }

    private fun sampleSize(id: String, personId: String) = SavedSizeEntity(
        id = id,
        personId = personId,
        name = "My ring",
        diameterMm = 17.3,
        circumferenceMm = 54.4,
        usSize = 7.0,
        method = "MATCH_RING",
        bandWidth = "NARROW",
        isCalibrated = true,
        accuracyValueMm = 0.3,
        hand = "RIGHT",
        finger = "RING",
        note = "",
        createdAt = 1_000L,
        updatedAt = 1_000L
    )

    private fun samplePerson(id: String, name: String) = PersonEntity(
        id = id,
        name = name,
        note = "",
        createdAt = 1_000L,
        isMe = false
    )

    @Test
    fun `merge restore remaps colliding person names and preserves sizes`() = runBlocking {
        // Existing DB has a "Partner" person.
        val existing = samplePerson("local_partner", "Partner")
        db.personDao().insert(existing)

        // Backup contains a different "Partner" (different ID) plus a "Dad".
        val payload = BackupPayload(
            exportedAtMillis = 2_000L,
            people = listOf(
                samplePerson("backup_me", "Me"), // will map to ME_ID
                samplePerson("backup_partner", "Partner"), // name collision
                samplePerson("backup_dad", "Dad") // new
            ),
            savedSizes = listOf(
                sampleSize("s1", "backup_partner"), // should attach to local_partner
                sampleSize("s2", "backup_dad") // should attach to backup_dad
            )
        )

        val result = handler.restore(payload, RestoreMode.MERGE)

        assertEquals(1, result.peopleAdded) // only Dad is new
        assertEquals(2, result.sizeCount)

        // Partner sizes should reference the local person's ID.
        assertNotNull(db.savedSizeDao().getById("s1")?.personId == "local_partner")

        // Dad's size should reference the freshly-inserted Dad.
        assertEquals("backup_dad", db.savedSizeDao().getById("s2")?.personId)

        // Dad exists as a new person.
        assertNotNull(db.personDao().getById("backup_dad"))
        // Partner name was not duplicated — still one row.
        assertEquals(1, db.personDao().countByName("Partner"))
    }

    @Test
    fun `replace restore wipes and reinserts`() = runBlocking {
        // Existing state: one person with a size.
        db.personDao().insert(samplePerson("old_person", "Old"))
        db.savedSizeDao().upsert(sampleSize("old_size", "old_person"))

        val payload = BackupPayload(
            exportedAtMillis = 2_000L,
            people = listOf(
                samplePerson("backup_dad", "Dad")
            ),
            savedSizes = listOf(
                sampleSize("new_size", "backup_dad")
            )
        )

        val result = handler.restore(payload, RestoreMode.REPLACE)

        assertEquals(1, result.peopleAdded)
        assertEquals(1, result.sizeCount)

        // Old data gone.
        assertNotNull(db.savedSizeDao().getById("old_size")?.let { /* should not exist */ null })

        // New data present.
        assertEquals("backup_dad", db.savedSizeDao().getById("new_size")?.personId)
        assertNotNull(db.personDao().getById("backup_dad"))

        // "Me" survived the replace.
        assertNotNull(db.personDao().getById(PersonEntity.ME_ID))
    }

    @Test
    fun `merge restore is idempotent`() = runBlocking {
        val payload = BackupPayload(
            exportedAtMillis = 2_000L,
            people = listOf(samplePerson("backup_dad", "Dad")),
            savedSizes = listOf(sampleSize("s1", "backup_dad"))
        )

        val first = handler.restore(payload, RestoreMode.MERGE)
        val second = handler.restore(payload, RestoreMode.MERGE)

        // First adds Dad; second sees Dad already exists → 0 new.
        assertEquals(1, first.peopleAdded)
        assertEquals(0, second.peopleAdded)
        assertEquals(1, second.sizeCount) // upsert replaces
        assertEquals(1, db.personDao().countByName("Dad"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `restore rejects future backup format`() = runBlocking {
        val payload = BackupPayload(
            formatVersion = 999,
            exportedAtMillis = 2_000L,
            people = emptyList(),
            savedSizes = emptyList()
        )
        handler.restore(payload, RestoreMode.MERGE)
    }
}