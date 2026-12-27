package com.hasancbngl.carreminderapp.app.reminder

import com.hasancbngl.carreminderapp.core.domain.reminder.LocalNotification
import com.hasancbngl.carreminderapp.core.domain.reminder.ReminderScheduler
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import platform.Foundation.NSDateComponents
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationAction
import platform.UserNotifications.UNNotificationActionOptionForeground
import platform.UserNotifications.UNNotificationCategory
import platform.UserNotifications.UNNotificationCategoryOptionNone
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNUserNotificationCenter

/** iOS keeps at most 64 pending notifications; the nearest ones are scheduled. */
private const val IOS_PENDING_LIMIT = 64

internal const val USER_INFO_LINK = "deeplink"
internal fun userInfoActionKey(actionId: String) = "action:$actionId"

/**
 * Pending `UNUserNotificationCenter` requests, rebuilt on every data change because iOS has no
 * reliable daily background check.
 */
class NotificationCenterReminderScheduler(
    private val timeZone: () -> TimeZone,
) : ReminderScheduler {

    override suspend fun replaceAll(notifications: List<LocalNotification>) {
        val center = UNUserNotificationCenter.currentNotificationCenter()
        center.removeAllPendingNotificationRequests()
        val nearest = notifications.sortedBy { it.fireAt }.take(IOS_PENDING_LIMIT)
        center.setNotificationCategories(nearest.mapNotNull { it.category() }.distinctBy { it.identifier }.toSet())
        val zone = timeZone()
        nearest.forEach { notification ->
            val content = UNMutableNotificationContent().apply {
                setTitle(notification.title)
                setBody(notification.body)
                setSound(UNNotificationSound.defaultSound())
                setUserInfo(
                    buildMap<Any?, Any?> {
                        put(USER_INFO_LINK, notification.deepLink)
                        notification.actions.forEach { put(userInfoActionKey(it.id), it.deepLink) }
                    },
                )
                notification.categoryId()?.let { setCategoryIdentifier(it) }
            }
            val local = notification.fireAt.toLocalDateTime(zone)
            val components = NSDateComponents().apply {
                setYear(local.year.toLong())
                setMonth(local.month.ordinal.toLong() + 1)
                setDay(local.day.toLong())
                setHour(local.hour.toLong())
                setMinute(local.minute.toLong())
            }
            val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(components, repeats = false)
            center.addNotificationRequest(
                UNNotificationRequest.requestWithIdentifier(notification.key, content, trigger),
                withCompletionHandler = null,
            )
        }
    }

    /** One category per set of buttons (titles differ by language and item, e.g. "Mark paid"). */
    private fun LocalNotification.categoryId(): String? =
        actions.takeIf { it.isNotEmpty() }?.joinToString("|") { "${it.id}=${it.title}" }

    private fun LocalNotification.category(): UNNotificationCategory? {
        val id = categoryId() ?: return null
        return UNNotificationCategory.categoryWithIdentifier(
            identifier = id,
            actions = actions.map {
                UNNotificationAction.actionWithIdentifier(it.id, it.title, UNNotificationActionOptionForeground)
            },
            intentIdentifiers = emptyList<Any>(),
            options = UNNotificationCategoryOptionNone,
        )
    }
}
