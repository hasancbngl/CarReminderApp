package com.hasancbngl.carreminderapp.app.permission

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNUserNotificationCenter
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

@Composable
actual fun rememberNotificationPermissionRequester(
    onResult: (granted: Boolean) -> Unit,
): NotificationPermissionRequester {
    val currentOnResult = rememberUpdatedState(onResult)
    return remember {
        object : NotificationPermissionRequester {
            // iOS shows its prompt only while the status is "not determined"; the app asks once anyway.
            override val isPromptNeeded: Boolean = true

            override fun request() {
                UNUserNotificationCenter.currentNotificationCenter().requestAuthorizationWithOptions(
                    UNAuthorizationOptionAlert or UNAuthorizationOptionSound or UNAuthorizationOptionBadge,
                ) { granted, _ ->
                    dispatch_async(dispatch_get_main_queue()) { currentOnResult.value(granted) }
                }
            }
        }
    }
}
