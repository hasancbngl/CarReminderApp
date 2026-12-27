package com.hasancbngl.carreminderapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.hasancbngl.carreminderapp.app.App
import com.hasancbngl.carreminderapp.app.deeplink.DeepLinks
import com.hasancbngl.carreminderapp.app.reminder.ReminderReceiver

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) openFromNotification(intent)

        setContent {
            App()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        openFromNotification(intent)
    }

    /** A notification tap or button: go to its screen and dismiss the notification. */
    private fun openFromNotification(intent: Intent?) {
        DeepLinks.open(intent?.dataString)
        ReminderReceiver.dismissFrom(this, intent)
    }
}
