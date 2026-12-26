package com.dynasty.ringsizer.core.messaging.domain

/**
 * The shape of a notification the app can display.
 *
 * The Firebase data payload is read for these keys:
 * - `title` (String) — notification title
 * - `body` (String) — notification body
 * - `id` (String, optional) — notification ID for updates/dedupe; defaults to now
 *
 * If both `title` and `body` are missing, the FCM notification payload's
 * own title/body are used instead (if present).
 */
data class NotificationPayload(
    val title: String,
    val body: String,
    val id: Int
)