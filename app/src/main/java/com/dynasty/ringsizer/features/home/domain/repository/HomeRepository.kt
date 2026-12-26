package com.dynasty.ringsizer.features.home.domain.repository

import com.dynasty.ringsizer.features.home.domain.model.HomeSnapshot
import kotlinx.coroutines.flow.Flow

interface HomeRepository {
    fun observeHomeSnapshot(): Flow<HomeSnapshot>
}