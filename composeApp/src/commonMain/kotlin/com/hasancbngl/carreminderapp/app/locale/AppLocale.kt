package com.hasancbngl.carreminderapp.app.locale

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import com.hasancbngl.carreminderapp.core.domain.settings.AppLanguage

/**
 * Applies the Settings language override to everything inside [content]: strings, plurals,
 * month names and number grouping all come from `values` / `values-tr`. [AppLanguage.DEVICE]
 * follows the device language (English for anything that is not Turkish).
 *
 * Follows the JetBrains "override the app locale" recipe; [content] is recreated when the
 * language changes, so state that must survive (the nav back stack) is created outside it.
 */
@Composable
fun ProvideAppLocale(language: AppLanguage, content: @Composable () -> Unit) {
    val tag = when (language) {
        AppLanguage.DEVICE -> null
        AppLanguage.TURKISH -> "tr"
        AppLanguage.ENGLISH -> "en"
    }
    ProvidePlatformLocale(tag) {
        key(tag) { content() }
    }
}

/** Sets the platform locale to [languageTag], or back to the device locale when `null`. */
@Composable
internal expect fun ProvidePlatformLocale(languageTag: String?, content: @Composable () -> Unit)
