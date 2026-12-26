package com.dynasty.ringsizer.core.database.di

import androidx.room.Room
import com.dynasty.ringsizer.core.database.RingSizerDatabase
import com.dynasty.ringsizer.core.database.backup.BackupRestoreHandler
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val databaseModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            RingSizerDatabase::class.java,
            RingSizerDatabase.DATABASE_NAME
        )
            .addCallback(RingSizerDatabase.SEED_ME_CALLBACK)
            .build()
    }

    single { get<RingSizerDatabase>().personDao() }
    single { get<RingSizerDatabase>().savedSizeDao() }

    single { BackupRestoreHandler(database = get(), personDao = get(), savedSizeDao = get()) }
}