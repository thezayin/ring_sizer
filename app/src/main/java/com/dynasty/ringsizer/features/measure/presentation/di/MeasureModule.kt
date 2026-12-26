package com.dynasty.ringsizer.features.measure.presentation.di

import com.dynasty.ringsizer.features.measure.data.repository.MeasureRepositoryImpl
import com.dynasty.ringsizer.features.measure.domain.repository.MeasureRepository
import com.dynasty.ringsizer.features.measure.domain.usecase.LastDiameterUseCase
import com.dynasty.ringsizer.features.measure.domain.usecase.ObserveMeasureCalibrationUseCase
import com.dynasty.ringsizer.features.measure.domain.usecase.SkipPaperStripStepsUseCase
import com.dynasty.ringsizer.features.measure.presentation.MatchRingViewModel
import com.dynasty.ringsizer.features.measure.presentation.PaperStripViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val measureModule = module {
    singleOf(::MeasureRepositoryImpl) bind MeasureRepository::class
    factoryOf(::ObserveMeasureCalibrationUseCase)
    factoryOf(::LastDiameterUseCase)
    factoryOf(::SkipPaperStripStepsUseCase)
    viewModelOf(::MatchRingViewModel)
    viewModelOf(::PaperStripViewModel)
}