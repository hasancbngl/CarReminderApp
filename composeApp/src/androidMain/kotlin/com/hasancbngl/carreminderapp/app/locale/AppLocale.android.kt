package com.hasancbngl.carreminderapp.app.locale

import android.content.res.Configuration
import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

@Composable
internal actual fun ProvidePlatformLocale(languageTag: String?, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val base = LocalConfiguration.current
    val configuration = remember(languageTag, base) {
        // The system resources always keep the device locale.
        val locale = platformLocale(languageTag)
        Locale.setDefault(locale)
        Configuration(base).apply { setLocale(locale) }.also {
            @Suppress("DEPRECATION")
            context.resources.updateConfiguration(it, context.resources.displayMetrics)
        }
    }
    CompositionLocalProvider(LocalConfiguration provides configuration, content = content)
}

private fun platformLocale(languageTag: String?): Locale =
    languageTag?.let(Locale::forLanguageTag) ?: Resources.getSystem().configuration.locales[0]

internal actual fun applyPlatformLanguage(languageTag: String?) {
    Locale.setDefault(platformLocale(languageTag))
}
