package com.dynasty.ringsizer.core.crashlytics.di

import com.dynasty.ringsizer.BuildConfig
import com.dynasty.ringsizer.core.crashlytics.data.CrashContextSynchronizer
import com.dynasty.ringsizer.core.crashlytics.data.CrashlyticsTree
import com.dynasty.ringsizer.core.crashlytics.data.repository.FirebaseCrashReporterImpl
import com.dynasty.ringsizer.core.crashlytics.domain.repository.CrashReporter
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val crashlyticsModule = module {

    singleOf(::FirebaseCrashReporterImpl) bind CrashReporter::class

    singleOf(::CrashlyticsTree)

    single {
        CrashContextSynchronizer(
            crashReporter = get(),
            preferencesRepository = get(),
            savedSizeDao = get(),
            appVersion = BuildConfig.VERSION_NAME,
            buildType = if (BuildConfig.DEBUG) "debug" else "release"
        )
    }
}