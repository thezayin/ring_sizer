package com.dynasty.ringsizer.features.calibration.presentation.di

import com.dynasty.ringsizer.features.calibration.data.repository.CalibrationRepositoryImpl
import com.dynasty.ringsizer.features.calibration.domain.repository.CalibrationRepository
import com.dynasty.ringsizer.features.calibration.domain.usecase.ObserveCalibrationUseCase
import com.dynasty.ringsizer.features.calibration.domain.usecase.ResetCalibrationUseCase
import com.dynasty.ringsizer.features.calibration.domain.usecase.SaveCalibrationUseCase
import com.dynasty.ringsizer.features.calibration.presentation.CalibrationViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val calibrationModule = module {
    singleOf(::CalibrationRepositoryImpl) bind CalibrationRepository::class
    factoryOf(::ObserveCalibrationUseCase)
    factoryOf(::SaveCalibrationUseCase)
    factoryOf(::ResetCalibrationUseCase)
    viewModelOf(::CalibrationViewModel)
}