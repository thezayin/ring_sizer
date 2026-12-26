package com.dynasty.ringsizer.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.dynasty.ringsizer.core.database.entity.PersonEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PersonDao {

    @Query("SELECT * FROM people ORDER BY is_me DESC, name ASC")
    fun observeAll(): Flow<List<PersonEntity>>

    @Query("SELECT * FROM people ORDER BY is_me DESC, name ASC")
    suspend fun getAll(): List<PersonEntity>

    @Query("SELECT * FROM people WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): PersonEntity?

    /**
     * Case-insensitive name lookup. Used by [com.dynasty.ringsizer.core.database.backup.BackupRestoreHandler]
     * to detect name collisions during a merge restore and remap person IDs.
     */
    @Query("SELECT * FROM people WHERE LOWER(name) = LOWER(:name) LIMIT 1")
    suspend fun getByName(name: String): PersonEntity?

    @Query("SELECT COUNT(*) FROM people WHERE LOWER(name) = LOWER(:name) AND id != :excludeId")
    suspend fun countByName(name: String, excludeId: String = ""): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(person: PersonEntity)

    /**
     * Skips any person whose name collides with an existing one (unique index).
     *
     * @deprecated Do not use for backup restore — a skipped person leaves
     *     sizes orphaned by foreign key. Use [com.dynasty.ringsizer.core.database.backup.BackupRestoreHandler],
     *     which remaps person IDs and inserts sizes against resolved people.
     */
    @Deprecated("Use BackupRestoreHandler for restore.")
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(people: List<PersonEntity>)

    @Update
    suspend fun update(person: PersonEntity)

    @Query("DELETE FROM people WHERE id = :id AND is_me = 0")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM people WHERE is_me = 0")
    suspend fun deleteAllExceptMe()
}