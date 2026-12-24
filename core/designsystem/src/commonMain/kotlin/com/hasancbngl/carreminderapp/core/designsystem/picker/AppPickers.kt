package com.hasancbngl.carreminderapp.core.designsystem.picker

import androidx.compose.runtime.Composable
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/**
 * Opens the system date picker (Components · Date & time pickers) while it is in the composition:
 * Android `DatePickerDialog`, iOS `UIDatePicker` (inline calendar) in a sheet with Cancel / Done.
 *
 * Show it when a date field is tapped and remove it from the composition in both callbacks.
 * [onDateSelected] fires on OK / Done; [onDismissRequest] on Cancel, back, outside tap or swipe down.
 * [initialDate] is clamped into [minDate]..[maxDate]. An inverted range (min after max) is ignored.
 */
@Composable
expect fun AppDatePickerDialog(
    initialDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    onDismissRequest: () -> Unit,
    minDate: LocalDate? = null,
    maxDate: LocalDate? = null,
)

/**
 * Opens the system time picker while it is in the composition: Android `TimePickerDialog`
 * (24-hour when the device uses it), iOS `UIDatePicker` time wheels in a sheet with Cancel / Done.
 * Used by the “Notification time” settings row. Seconds are always 0.
 */
@Composable
expect fun AppTimePickerDialog(
    initialTime: LocalTime,
    onTimeSelected: (LocalTime) -> Unit,
    onDismissRequest: () -> Unit,
)

/** The range and start date handed to the system date picker. */
internal data class DatePickerSetup(
    val start: LocalDate,
    val min: LocalDate?,
    val max: LocalDate?,
)

internal fun datePickerSetup(initial: LocalDate, min: LocalDate?, max: LocalDate?): DatePickerSetup {
    val inverted = min != null && max != null && min > max
    val lower = if (inverted) null else min
    val upper = if (inverted) null else max
    val start = when {
        lower != null && initial < lower -> lower
        upper != null && initial > upper -> upper
        else -> initial
    }
    return DatePickerSetup(start = start, min = lower, max = upper)
}
