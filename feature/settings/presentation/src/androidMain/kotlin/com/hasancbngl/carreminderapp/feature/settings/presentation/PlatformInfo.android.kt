package com.hasancbngl.carreminderapp.feature.settings.presentation

import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
internal actual fun appVersionName(): String {
    val context = LocalContext.current
    return remember(context) {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
    }
}

// The system resources keep the device locale even while the app overrides its own.
internal actual fun isDeviceLanguageTurkish(): Boolean =
    Resources.getSystem().configuration.locales[0].language == "tr"
