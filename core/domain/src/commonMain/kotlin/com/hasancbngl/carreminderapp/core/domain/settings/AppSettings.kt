package com.hasancbngl.carreminderapp.core.domain.settings

import kotlinx.datetime.LocalTime

/** The app language: follow the device, or a fixed override from Settings. */
enum class AppLanguage {
    DEVICE,
    TURKISH,
    ENGLISH,
}

/**
 * User settings kept on the device.
 *
 * @property notificationTime local time every reminder fires at.
 * @property notificationPermissionAsked `true` once the first-launch permission prompt was answered.
 */
data class AppSettings(
    val language: AppLanguage = AppLanguage.DEVICE,
    val notificationTime: LocalTime = DEFAULT_NOTIFICATION_TIME,
    val notificationPermissionAsked: Boolean = false,
) {
    companion object {
        val DEFAULT_NOTIFICATION_TIME = LocalTime(10, 0)
    }
}
