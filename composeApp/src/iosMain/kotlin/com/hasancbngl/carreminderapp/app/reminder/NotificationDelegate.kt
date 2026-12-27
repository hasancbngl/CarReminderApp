package com.hasancbngl.carreminderapp.app.reminder

import com.hasancbngl.carreminderapp.app.deeplink.DeepLinks
import kotlinx.cinterop.ObjCSignatureOverride
import platform.UserNotifications.UNNotification
import platform.UserNotifications.UNNotificationDefaultActionIdentifier
import platform.UserNotifications.UNNotificationPresentationOptionBanner
import platform.UserNotifications.UNNotificationPresentationOptionList
import platform.UserNotifications.UNNotificationPresentationOptionSound
import platform.UserNotifications.UNNotificationPresentationOptions
import platform.UserNotifications.UNNotificationResponse
import platform.UserNotifications.UNUserNotificationCenter
import platform.UserNotifications.UNUserNotificationCenterDelegateProtocol
import platform.darwin.NSObject

/** Opens a tapped notification's deep link (or its button's) and shows reminders in the foreground too. */
internal class NotificationDelegate : NSObject(), UNUserNotificationCenterDelegateProtocol {

    @ObjCSignatureOverride
    override fun userNotificationCenter(
        center: UNUserNotificationCenter,
        didReceiveNotificationResponse: UNNotificationResponse,
        withCompletionHandler: () -> Unit,
    ) {
        val info = didReceiveNotificationResponse.notification.request.content.userInfo
        val action = didReceiveNotificationResponse.actionIdentifier
        val link = if (action == UNNotificationDefaultActionIdentifier) {
            info[USER_INFO_LINK]
        } else {
            info[userInfoActionKey(action)] ?: info[USER_INFO_LINK]
        }
        DeepLinks.open(link as? String)
        withCompletionHandler()
    }

    @ObjCSignatureOverride
    override fun userNotificationCenter(
        center: UNUserNotificationCenter,
        willPresentNotification: UNNotification,
        withCompletionHandler: (UNNotificationPresentationOptions) -> Unit,
    ) {
        withCompletionHandler(
            UNNotificationPresentationOptionBanner or UNNotificationPresentationOptionList or UNNotificationPresentationOptionSound,
        )
    }
}

/** The center keeps its delegate weakly; this holds it for the app's lifetime. */
internal object IosNotifications {
    private val delegate = NotificationDelegate()

    fun install() {
        UNUserNotificationCenter.currentNotificationCenter().delegate = delegate
    }
}
