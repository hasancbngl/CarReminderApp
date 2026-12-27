package com.hasancbngl.carreminderapp.app.reminder

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.Build
import com.hasancbngl.carreminderapp.composeapp.R
import com.hasancbngl.carreminderapp.core.domain.reminder.LocalNotification

/** Posts a reminder when its alarm goes off. Taps and buttons open the app on their deep link. */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val id = intent.getIntExtra(EXTRA_ID, 0)
        val title = intent.getStringExtra(EXTRA_TITLE) ?: return
        val body = intent.getStringExtra(EXTRA_BODY).orEmpty()
        val link = intent.getStringExtra(EXTRA_LINK)
        val actionTitles = intent.getStringArrayExtra(EXTRA_ACTION_TITLES).orEmpty()
        val actionLinks = intent.getStringArrayExtra(EXTRA_ACTION_LINKS).orEmpty()

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(context, AlarmManagerReminderScheduler.CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(context)
        }
        builder
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(Notification.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setContentIntent(openApp(context, id, requestOffset = 0, link))
        actionTitles.zip(actionLinks).forEachIndexed { index, (actionTitle, actionLink) ->
            val icon = Icon.createWithResource(context, R.drawable.ic_notification)
            builder.addAction(
                Notification.Action.Builder(icon, actionTitle, openApp(context, id, requestOffset = index + 1, actionLink)).build(),
            )
        }
        context.getSystemService(NotificationManager::class.java).notify(id, builder.build())
    }

    companion object {
        private const val EXTRA_ID = "id"
        private const val EXTRA_TITLE = "title"
        private const val EXTRA_BODY = "body"
        private const val EXTRA_LINK = "link"
        private const val EXTRA_ACTION_TITLES = "action_titles"
        private const val EXTRA_ACTION_LINKS = "action_links"

        /** Set on the activity intent so the app can dismiss the notification after a button tap. */
        const val EXTRA_NOTIFICATION_ID = "com.hasancbngl.carreminderapp.NOTIFICATION_ID"

        internal fun putNotification(intent: Intent, id: Int, notification: LocalNotification) {
            intent.putExtra(EXTRA_ID, id)
            intent.putExtra(EXTRA_TITLE, notification.title)
            intent.putExtra(EXTRA_BODY, notification.body)
            intent.putExtra(EXTRA_LINK, notification.deepLink)
            intent.putExtra(EXTRA_ACTION_TITLES, notification.actions.map { it.title }.toTypedArray())
            intent.putExtra(EXTRA_ACTION_LINKS, notification.actions.map { it.deepLink }.toTypedArray())
        }

        private fun openApp(context: Context, id: Int, requestOffset: Int, link: String?): PendingIntent {
            val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)
                ?: Intent().setPackage(context.packageName)
            launch.data = link?.let(Uri::parse)
            launch.putExtra(EXTRA_NOTIFICATION_ID, id)
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            return PendingIntent.getActivity(
                context,
                id * 4 + requestOffset,
                launch,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }

        /** Dismisses the notification a button tap came from. Call from the activity. */
        fun dismissFrom(context: Context, intent: Intent?) {
            val id = intent?.getIntExtra(EXTRA_NOTIFICATION_ID, Int.MIN_VALUE) ?: return
            if (id != Int.MIN_VALUE) context.getSystemService(NotificationManager::class.java).cancel(id)
        }
    }
}
