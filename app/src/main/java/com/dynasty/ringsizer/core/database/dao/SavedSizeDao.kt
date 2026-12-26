package com.dynasty.ringsizer.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.dynasty.ringsizer.core.database.entity.SavedSizeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedSizeDao {

    @Query("SELECT * FROM saved_sizes ORDER BY created_at DESC")
    fun observeAll(): Flow<List<SavedSizeEntity>>

    @Query("SELECT * FROM saved_sizes WHERE person_id = :personId ORDER BY created_at DESC")
    fun observeByPerson(personId: String): Flow<List<SavedSizeEntity>>

    @Query("SELECT * FROM saved_sizes WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<SavedSizeEntity?>

    @Query("SELECT * FROM saved_sizes ORDER BY created_at DESC")
    suspend fun getAll(): List<SavedSizeEntity>

    @Query("SELECT * FROM saved_sizes WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): SavedSizeEntity?

    @Query("SELECT COUNT(*) FROM saved_sizes")
    fun observeCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM saved_sizes WHERE person_id = :personId")
    suspend fun countByPerson(personId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(size: SavedSizeEntity)

    /**
     * Batch replace. If a size with the same ID already exists it is replaced;
     * otherwise it is inserted. Foreign key constraints still apply — every
     * [SavedSizeEntity.personId] must exist in `people` before calling this.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(sizes: List<SavedSizeEntity>)

    /**
     * @deprecated IGNORE does not cover foreign key violations, so this throws
     *     [android.database.sqlite.SQLiteConstraintException] if any size
     *     references a missing person. Use [upsert] or [upsertAll] after
     *     resolving people, or go through
     *     [com.dynasty.ringsizer.core.database.backup.BackupRestoreHandler].
     */
    @Deprecated("Use upsert/upsertAll with resolved person IDs.")
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(sizes: List<SavedSizeEntity>)

    @Update
    suspend fun update(size: SavedSizeEntity)

    @Query("UPDATE saved_sizes SET person_id = :targetPersonId WHERE person_id = :sourcePersonId")
    suspend fun reassignPerson(sourcePersonId: String, targetPersonId: String)

    @Query("DELETE FROM saved_sizes WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM saved_sizes WHERE person_id = :personId")
    suspend fun deleteByPerson(personId: String)

    @Query("DELETE FROM saved_sizes")
    suspend fun deleteAll()

    @Query(
        "SELECT * FROM saved_sizes WHERE person_id = :personId AND hand = :hand AND finger = :finger " +
                "ORDER BY created_at DESC LIMIT 1"
    )
    suspend fun getByPersonHandFinger(
        personId: String,
        hand: String,
        finger: String
    ): SavedSizeEntity?
}