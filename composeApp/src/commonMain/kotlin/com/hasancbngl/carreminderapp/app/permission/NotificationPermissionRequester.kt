package com.hasancbngl.carreminderapp.app.permission

import androidx.compose.runtime.Composable

/** Asks the OS for permission to post notifications (Android 13+ POST_NOTIFICATIONS, iOS alerts). */
interface NotificationPermissionRequester {
    /** `false` when the OS needs no prompt (Android 12 and lower, or already granted). */
    val isPromptNeeded: Boolean

    /** Shows the system prompt; the answer arrives in the callback given to the remember function. */
    fun request()
}

@Composable
expect fun rememberNotificationPermissionRequester(onResult: (granted: Boolean) -> Unit): NotificationPermissionRequester
