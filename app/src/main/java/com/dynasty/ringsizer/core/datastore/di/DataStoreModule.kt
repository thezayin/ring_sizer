package com.dynasty.ringsizer.core.datastore.di

import com.dynasty.ringsizer.core.datastore.data.ScreenConfigChangeDetector
import com.dynasty.ringsizer.core.datastore.data.repository.PreferencesRepositoryImpl
import com.dynasty.ringsizer.core.datastore.domain.repository.PreferencesRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val dataStoreModule = module {
    single<PreferencesRepository> {
        PreferencesRepositoryImpl(context = androidContext())
    }

    single {
        ScreenConfigChangeDetector(
            context = androidContext(),
            preferencesRepository = get(),
            analytics = get()
        )
    }
}