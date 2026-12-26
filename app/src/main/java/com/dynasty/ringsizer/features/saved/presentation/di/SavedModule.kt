package com.dynasty.ringsizer.features.saved.presentation.di

import com.dynasty.ringsizer.features.saved.data.repository.SavedRepositoryImpl
import com.dynasty.ringsizer.features.saved.domain.repository.SavedRepository
import com.dynasty.ringsizer.features.saved.domain.usecase.CreatePersonUseCase
import com.dynasty.ringsizer.features.saved.domain.usecase.DeletePersonUseCase
import com.dynasty.ringsizer.features.saved.domain.usecase.DeleteSizeUseCase
import com.dynasty.ringsizer.features.saved.domain.usecase.GetPersonUseCase
import com.dynasty.ringsizer.features.saved.domain.usecase.GetSizeByIdUseCase
import com.dynasty.ringsizer.features.saved.domain.usecase.ObserveAllSavedSizesUseCase
import com.dynasty.ringsizer.features.saved.domain.usecase.ObservePeopleUseCase
import com.dynasty.ringsizer.features.saved.domain.usecase.UndoDeleteSizeUseCase
import com.dynasty.ringsizer.features.saved.domain.usecase.UpdatePersonUseCase
import com.dynasty.ringsizer.features.saved.domain.usecase.UpdateSizeUseCase
import com.dynasty.ringsizer.features.saved.presentation.people.PeopleViewModel
import com.dynasty.ringsizer.features.saved.presentation.profileedit.ProfileEditViewModel
import com.dynasty.ringsizer.features.saved.presentation.savedsizes.SavedSizesViewModel
import com.dynasty.ringsizer.features.saved.presentation.sizedetail.SizeDetailViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val savedModule = module {
    singleOf(::SavedRepositoryImpl) bind SavedRepository::class
    factoryOf(::ObserveAllSavedSizesUseCase)
    factoryOf(::GetSizeByIdUseCase)
    factoryOf(::DeleteSizeUseCase)
    factoryOf(::UndoDeleteSizeUseCase)
    factoryOf(::UpdateSizeUseCase)
    factoryOf(::ObservePeopleUseCase)
    factoryOf(::GetPersonUseCase)
    factoryOf(::CreatePersonUseCase)
    factoryOf(::UpdatePersonUseCase)
    factoryOf(::DeletePersonUseCase)

    viewModelOf(::SavedSizesViewModel)
    viewModelOf(::SizeDetailViewModel)
    viewModelOf(::PeopleViewModel)
    viewModelOf(::ProfileEditViewModel)
}