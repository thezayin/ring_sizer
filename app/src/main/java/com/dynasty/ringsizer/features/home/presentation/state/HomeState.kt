package com.dynasty.ringsizer.features.home.presentation.state

import com.dynasty.ringsizer.core.common.sizing.SizingConfig
import com.dynasty.ringsizer.features.home.domain.model.HomeSnapshot

data class HomeState(
    val isError: Boolean = false,
    val snapshot: HomeSnapshot? = null,
    val sizingConfig: SizingConfig = SizingConfig.DEFAULT,
    val enableGiftMode: Boolean = true,
    val enablePaperStrip: Boolean = true
)