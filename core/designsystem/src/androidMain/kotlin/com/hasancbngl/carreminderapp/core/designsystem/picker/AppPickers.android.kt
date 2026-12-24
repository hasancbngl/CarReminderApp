package com.hasancbngl.carreminderapp.core.designsystem.picker

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.text.format.DateFormat
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.number

@Composable
actual fun AppDatePickerDialog(
    initialDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    onDismissRequest: () -> Unit,
    minDate: LocalDate?,
    maxDate: LocalDate?,
) {
    val context = LocalContext.current
    val themeRes = systemDialogTheme(isSystemInDarkTheme())
    val onSelected by rememberUpdatedState(onDateSelected)
    val onDismiss by rememberUpdatedState(onDismissRequest)
    val setup = datePickerSetup(initialDate, minDate, maxDate)

    DisposableEffect(context, themeRes, setup) {
        val dialog = DatePickerDialog(
            context,
            themeRes,
            { _, year, monthIndex, day -> onSelected(fromPickerDate(year, monthIndex, day)) },
            setup.start.year,
            setup.start.toPickerMonthIndex(),
            setup.start.day,
        )
        val zone = TimeZone.currentSystemDefault()
        setup.min?.let { dialog.datePicker.minDate = it.toPickerMillis(zone) }
        setup.max?.let { dialog.datePicker.maxDate = it.toPickerMillis(zone) }
        dialog.setOnCancelListener { onDismiss() }
        dialog.show()
        onDispose {
            dialog.setOnCancelListener(null)
            dialog.dismiss()
        }
    }
}

@Composable
actual fun AppTimePickerDialog(
    initialTime: LocalTime,
    onTimeSelected: (LocalTime) -> Unit,
    onDismissRequest: () -> Unit,
) {
    val context = LocalContext.current
    val themeRes = systemDialogTheme(isSystemInDarkTheme())
    val onSelected by rememberUpdatedState(onTimeSelected)
    val onDismiss by rememberUpdatedState(onDismissRequest)

    DisposableEffect(context, themeRes, initialTime) {
        val dialog = TimePickerDialog(
            context,
            themeRes,
            { _, hour, minute -> onSelected(LocalTime(hour, minute)) },
            initialTime.hour,
            initialTime.minute,
            DateFormat.is24HourFormat(context),
        )
        dialog.setOnCancelListener { onDismiss() }
        dialog.show()
        onDispose {
            dialog.setOnCancelListener(null)
            dialog.dismiss()
        }
    }
}

/** System dialog theme that follows the app's light / dark mode. */
private fun systemDialogTheme(dark: Boolean): Int =
    if (dark) android.R.style.Theme_DeviceDefault_Dialog_Alert else android.R.style.Theme_DeviceDefault_Light_Dialog_Alert

/** `DatePicker` months are 0-based. */
internal fun LocalDate.toPickerMonthIndex(): Int = month.number - 1

internal fun fromPickerDate(year: Int, monthIndex: Int, day: Int): LocalDate = LocalDate(year, monthIndex + 1, day)

/** `DatePicker.minDate` / `maxDate`: the first instant of that day in [zone]. */
internal fun LocalDate.toPickerMillis(zone: TimeZone): Long = atStartOfDayIn(zone).toEpochMilliseconds()
