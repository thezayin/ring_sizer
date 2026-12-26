package com.dynasty.ringsizer.core.database

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.dynasty.ringsizer.core.database.dao.PersonDao
import com.dynasty.ringsizer.core.database.dao.SavedSizeDao
import com.dynasty.ringsizer.core.database.entity.PersonEntity
import com.dynasty.ringsizer.core.database.entity.SavedSizeEntity

@Database(
    entities = [
        PersonEntity::class,
        SavedSizeEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class RingSizerDatabase : RoomDatabase() {

    abstract fun personDao(): PersonDao
    abstract fun savedSizeDao(): SavedSizeDao

    companion object {
        const val DATABASE_NAME = "ring_sizer.db"

        /**
         * Seeds the "Me" person the first time the database is created.
         *
         * The default display name "Me" is English-only. It is a plain
         * string stored in the database, not a UI resource — once created
         * the user can rename it through Profile edit. Localisation of the
         * initial value is a v2 concern; the app is English-only in v1.
         */
        val SEED_ME_CALLBACK = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                val values = ContentValues().apply {
                    put("id", PersonEntity.ME_ID)
                    put("name", PersonEntity.ME_DEFAULT_NAME)
                    put("note", "")
                    put("created_at", System.currentTimeMillis())
                    put("is_me", 1)
                }
                db.insert("people", SQLiteDatabase.CONFLICT_IGNORE, values)
            }
        }
    }
}