package com.hasancbngl.carreminderapp.app.locale

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.Foundation.NSUserDefaults

private const val APPLE_LANGUAGES = "AppleLanguages"

/**
 * Compose resources read `NSLocale.preferredLanguages`, which puts the app's own
 * "AppleLanguages" default first. Setting it overrides the language; removing it returns to the
 * device language.
 */
@Composable
internal actual fun ProvidePlatformLocale(languageTag: String?, content: @Composable () -> Unit) {
    remember(languageTag) {
        applyPlatformLanguage(languageTag)
        languageTag
    }
    content()
}

internal actual fun applyPlatformLanguage(languageTag: String?) {
    val defaults = NSUserDefaults.standardUserDefaults
    if (languageTag == null) {
        defaults.removeObjectForKey(APPLE_LANGUAGES)
    } else {
        defaults.setObject(listOf(languageTag), APPLE_LANGUAGES)
    }
}
