package com.dynasty.ringsizer.core.analytics.di

import com.dynasty.ringsizer.BuildConfig
import com.dynasty.ringsizer.core.analytics.data.provider.AnalyticsProvider
import com.dynasty.ringsizer.core.analytics.data.provider.FirebaseAnalyticsProvider
import com.dynasty.ringsizer.core.analytics.data.provider.TimberAnalyticsProvider
import com.dynasty.ringsizer.core.analytics.data.repository.AnalyticsImpl
import com.dynasty.ringsizer.core.analytics.domain.repository.Analytics
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val analyticsModule = module {
    single<List<AnalyticsProvider>> {
        buildList {
            if (BuildConfig.DEBUG) {
                add(TimberAnalyticsProvider())
            }
            add(FirebaseAnalyticsProvider(androidContext()))
        }
    }

    single<Analytics> {
        AnalyticsImpl(providers = get())
    }
}