package com.dynasty.ringsizer.core.messaging.di

import com.dynasty.ringsizer.core.messaging.data.repository.FirebaseMessagingRepositoryImpl
import com.dynasty.ringsizer.core.messaging.domain.repository.MessagingRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val messagingModule = module {
    singleOf(::FirebaseMessagingRepositoryImpl) bind MessagingRepository::class
}