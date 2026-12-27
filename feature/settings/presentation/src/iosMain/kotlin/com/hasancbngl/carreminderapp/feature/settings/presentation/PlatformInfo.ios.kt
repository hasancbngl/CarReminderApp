package com.hasancbngl.carreminderapp.feature.settings.presentation

import androidx.compose.runtime.Composable
import platform.Foundation.NSBundle
import platform.Foundation.NSLocale
import platform.Foundation.NSUserDefaults
import platform.Foundation.preferredLanguages

@Composable
internal actual fun appVersionName(): String =
    NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String ?: ""

/**
 * The app override lives in the app's own "AppleLanguages" default; the device list is in the
 * global domain. Falls back to the preferred languages when the global domain can't be read.
 */
internal actual fun isDeviceLanguageTurkish(): Boolean {
    val global = NSUserDefaults.standardUserDefaults.persistentDomainForName("NSGlobalDomain")
    val deviceLanguages = global?.get("AppleLanguages") as? List<*> ?: NSLocale.preferredLanguages
    val first = deviceLanguages.firstOrNull() as? String ?: return false
    return first.startsWith("tr")
}
