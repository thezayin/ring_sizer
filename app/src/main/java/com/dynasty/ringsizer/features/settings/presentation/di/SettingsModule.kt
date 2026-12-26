package com.dynasty.ringsizer.features.settings.presentation.di

import com.dynasty.ringsizer.features.settings.data.export.ExportItemBuilder
import com.dynasty.ringsizer.features.settings.data.repository.SettingsRepositoryImpl
import com.dynasty.ringsizer.features.settings.domain.repository.SettingsRepository
import com.dynasty.ringsizer.features.settings.domain.usecase.BuildBackupJsonUseCase
import com.dynasty.ringsizer.features.settings.domain.usecase.DeleteAllDataUseCase
import com.dynasty.ringsizer.features.settings.domain.usecase.GetSavedSizeCountUseCase
import com.dynasty.ringsizer.features.settings.domain.usecase.ObserveCalibrationUseCase
import com.dynasty.ringsizer.features.settings.domain.usecase.ObserveSettingsUseCase
import com.dynasty.ringsizer.features.settings.domain.usecase.RestoreBackupJsonUseCase
import com.dynasty.ringsizer.features.settings.domain.usecase.SetDefaultSystemUseCase
import com.dynasty.ringsizer.features.settings.domain.usecase.SetHapticsUseCase
import com.dynasty.ringsizer.features.settings.domain.usecase.SetThemeUseCase
import com.dynasty.ringsizer.features.settings.domain.usecase.SetUnitsUseCase
import com.dynasty.ringsizer.features.settings.presentation.about.AboutViewModel
import com.dynasty.ringsizer.features.settings.presentation.export.ExportViewModel
import com.dynasty.ringsizer.features.settings.presentation.settings.SettingsViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val settingsModule = module {
    singleOf(::SettingsRepositoryImpl) bind SettingsRepository::class
    singleOf(::ExportItemBuilder)

    factoryOf(::ObserveSettingsUseCase)
    factoryOf(::ObserveCalibrationUseCase)
    factoryOf(::SetDefaultSystemUseCase)
    factoryOf(::SetUnitsUseCase)
    factoryOf(::SetHapticsUseCase)
    factoryOf(::SetThemeUseCase)
    factoryOf(::BuildBackupJsonUseCase)
    factoryOf(::RestoreBackupJsonUseCase)
    factoryOf(::DeleteAllDataUseCase)
    factoryOf(::GetSavedSizeCountUseCase)

    viewModelOf(::ExportViewModel)
    viewModelOf(::SettingsViewModel)
    viewModelOf(::AboutViewModel)
}