package com.hasancbngl.carreminderapp.app.reminder

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.hasancbngl.carreminderapp.composeapp.generated.resources.Res
import com.hasancbngl.carreminderapp.composeapp.generated.resources.channel_reminders
import com.hasancbngl.carreminderapp.core.domain.reminder.LocalNotification
import com.hasancbngl.carreminderapp.core.domain.reminder.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.getString

/**
 * Exact alarms (or, when the user hasn't allowed exact alarms on Android 12+, inexact
 * "allow while idle" ones) that post the notification from [ReminderReceiver]. The request codes
 * of the scheduled alarms are kept so the next call can cancel them.
 */
class AlarmManagerReminderScheduler(
    private val context: Context,
) : ReminderScheduler {

    private val alarmManager = context.getSystemService(AlarmManager::class.java)
    private val store = context.getSharedPreferences(STORE, Context.MODE_PRIVATE)

    override suspend fun replaceAll(notifications: List<LocalNotification>) {
        val channelName = getString(Res.string.channel_reminders)
        withContext(Dispatchers.IO) {
            ensureChannel(context, channelName)
            store.getStringSet(KEY_CODES, emptySet()).orEmpty().forEach { code ->
                code.toIntOrNull()?.let { alarmManager.cancel(alarmIntent(it, null)) }
            }
            val exact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
            val codes = notifications.map { notification ->
                val code = notification.key.hashCode()
                val pending = alarmIntent(code, notification)
                val at = notification.fireAt.toEpochMilliseconds()
                if (exact) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
                }
                code.toString()
            }
            store.edit().putStringSet(KEY_CODES, codes.toSet()).apply()
        }
    }

    private fun alarmIntent(code: Int, notification: LocalNotification?): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java)
        notification?.let { ReminderReceiver.putNotification(intent, code, it) }
        return PendingIntent.getBroadcast(
            context,
            code,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    companion object {
        const val CHANNEL_ID = "reminders"
        private const val STORE = "reminder_alarms"
        private const val KEY_CODES = "request_codes"

        fun ensureChannel(context: Context, name: String) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(NotificationChannel(CHANNEL_ID, name, NotificationManager.IMPORTANCE_DEFAULT))
        }
    }
}
