package com.dynasty.ringsizer.core.performance.di

import com.dynasty.ringsizer.core.performance.data.repository.FirebasePerformanceMonitorImpl
import com.dynasty.ringsizer.core.performance.domain.repository.PerformanceMonitor
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val performanceModule = module {
    singleOf(::FirebasePerformanceMonitorImpl) bind PerformanceMonitor::class
}