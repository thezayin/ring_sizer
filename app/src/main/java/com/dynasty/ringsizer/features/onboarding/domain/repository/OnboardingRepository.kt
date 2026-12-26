package com.dynasty.ringsizer.features.onboarding.domain.repository

import kotlinx.coroutines.flow.Flow

interface OnboardingRepository {
    val hasSeenWelcome: Flow<Boolean>
    suspend fun setWelcomeSeen(seen: Boolean)
}