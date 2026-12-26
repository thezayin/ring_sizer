package com.dynasty.ringsizer.core.messaging.data.repository

import com.dynasty.ringsizer.core.messaging.domain.repository.MessagingRepository
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await
import timber.log.Timber

class FirebaseMessagingRepositoryImpl : MessagingRepository {

    private val firebaseMessaging: FirebaseMessaging = FirebaseMessaging.getInstance()

    @Suppress("DEPRECATION")
    override suspend fun register(): Result<Unit> = runCatching {
        firebaseMessaging.isAutoInitEnabled = true
        val token = firebaseMessaging.getToken().await()
        Timber.tag("Messaging").d("FCM token acquired: %s…", token.take(10))
    }.onFailure { e ->
        Timber.tag("Messaging").w(e, "Failed to acquire FCM token")
    }

    @Suppress("DEPRECATION")
    override suspend fun unregister(): Result<Unit> = runCatching {
        firebaseMessaging.isAutoInitEnabled = false
        firebaseMessaging.deleteToken().await()
        Timber.tag("Messaging").d("FCM token deleted")
    }.onFailure { e ->
        Timber.tag("Messaging").w(e, "Failed to delete FCM token")
    }

    override suspend fun subscribeToTopic(topic: String): Result<Unit> = runCatching {
        firebaseMessaging.subscribeToTopic(topic).await()
        Timber.tag("Messaging").d("Subscribed to topic: %s", topic)
    }.onFailure { e ->
        Timber.tag("Messaging").w(e, "Failed to subscribe to topic: %s", topic)
    }

    override suspend fun unsubscribeFromTopic(topic: String): Result<Unit> = runCatching {
        firebaseMessaging.unsubscribeFromTopic(topic).await()
        Timber.tag("Messaging").d("Unsubscribed from topic: %s", topic)
    }.onFailure { e ->
        Timber.tag("Messaging").w(e, "Failed to unsubscribe from topic: %s", topic)
    }

    override fun setAutoInitEnabled(enabled: Boolean) {
        firebaseMessaging.isAutoInitEnabled = enabled
    }
}