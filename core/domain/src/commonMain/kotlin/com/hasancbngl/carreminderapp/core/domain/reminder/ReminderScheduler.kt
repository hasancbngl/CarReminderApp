package com.hasancbngl.carreminderapp.core.domain.reminder

import kotlin.time.Instant

/** A notification button. Tapping it opens [deepLink]. */
data class NotificationAction(
    val id: String,
    val title: String,
    val deepLink: String,
)

/** A fully worded local notification, ready for the platform scheduler. */
data class LocalNotification(
    val key: String,
    val fireAt: Instant,
    val title: String,
    val body: String,
    val deepLink: String,
    val actions: List<NotificationAction>,
)

/**
 * Schedules local notifications with the platform API (AlarmManager on Android,
 * UNUserNotificationCenter on iOS). Every call replaces everything scheduled before.
 */
interface ReminderScheduler {
    suspend fun replaceAll(notifications: List<LocalNotification>)
}
