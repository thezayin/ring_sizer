package com.dynasty.ringsizer.core.messaging.domain.repository

interface MessagingRepository {
    suspend fun register(): Result<Unit>
    suspend fun unregister(): Result<Unit>
    suspend fun subscribeToTopic(topic: String): Result<Unit>
    suspend fun unsubscribeFromTopic(topic: String): Result<Unit>
    fun setAutoInitEnabled(enabled: Boolean)
}