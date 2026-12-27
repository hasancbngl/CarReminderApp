package com.hasancbngl.carreminderapp.feature.settings.presentation

import androidx.compose.runtime.Composable

/** The app's version name, e.g. "1.0". */
@Composable
internal expect fun appVersionName(): String

/** `true` when the device language (ignoring the app's override) is Turkish. */
internal expect fun isDeviceLanguageTurkish(): Boolean
