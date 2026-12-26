package com.dynasty.ringsizer.features.tools.presentation.di

import com.dynasty.ringsizer.features.tools.data.repository.ToolsRepositoryImpl
import com.dynasty.ringsizer.features.tools.domain.repository.ToolsRepository
import com.dynasty.ringsizer.features.tools.domain.usecase.GetDefaultSizeSystemUseCase
import com.dynasty.ringsizer.features.tools.domain.usecase.GetLastDiameterUseCase
import com.dynasty.ringsizer.features.tools.domain.usecase.ObservePeopleUseCase
import com.dynasty.ringsizer.features.tools.presentation.converter.ConverterViewModel
import com.dynasty.ringsizer.features.tools.presentation.giftmode.GiftModeViewModel
import com.dynasty.ringsizer.features.tools.presentation.guideandtools.GuideAndToolsViewModel
import com.dynasty.ringsizer.features.tools.presentation.guidearticle.GuideArticleViewModel
import com.dynasty.ringsizer.features.tools.presentation.widthguide.WidthGuideViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val toolsModule = module {
    singleOf(::ToolsRepositoryImpl) bind ToolsRepository::class
    factoryOf(::ObservePeopleUseCase)
    factoryOf(::GetLastDiameterUseCase)
    factoryOf(::GetDefaultSizeSystemUseCase)

    viewModelOf(::GiftModeViewModel)
    viewModelOf(::GuideAndToolsViewModel)
    viewModelOf(::GuideArticleViewModel)
    viewModelOf(::ConverterViewModel)
    viewModelOf(::WidthGuideViewModel)
}