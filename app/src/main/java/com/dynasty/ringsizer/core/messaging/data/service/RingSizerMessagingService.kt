package com.dynasty.ringsizer.core.messaging.data.service

import com.dynasty.ringsizer.core.messaging.data.NotificationDisplay
import com.dynasty.ringsizer.core.messaging.domain.NotificationPayload
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import timber.log.Timber

class RingSizerMessagingService : FirebaseMessagingService() {

    @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Timber.tag("Messaging").d("FCM token refreshed: %s…", token.take(10))
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        val title = message.data["title"] ?: message.notification?.title.orEmpty()
        val body = message.data["body"] ?: message.notification?.body.orEmpty()
        val id = message.data["id"]?.toIntOrNull()
            ?: System.currentTimeMillis().toInt()

        Timber.tag("Messaging").d(
            "Message received from=%s dataKeys=%s title=%s",
            message.from,
            message.data.keys,
            title
        )

        if (title.isNotBlank() || body.isNotBlank()) {
            NotificationDisplay.show(
                context = this,
                payload = NotificationPayload(title = title, body = body, id = id)
            )
        }
    }
}