package com.dynasty.ringsizer.core.remoteconfig.di

import com.dynasty.ringsizer.core.remoteconfig.data.repository.FirebaseRemoteConfigImpl
import com.dynasty.ringsizer.core.remoteconfig.domain.repository.RemoteConfig
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val remoteConfigModule = module {
    singleOf(::FirebaseRemoteConfigImpl) bind RemoteConfig::class
}