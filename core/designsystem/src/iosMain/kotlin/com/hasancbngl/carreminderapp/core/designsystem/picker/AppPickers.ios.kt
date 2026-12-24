package com.hasancbngl.carreminderapp.core.designsystem.picker

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import platform.Foundation.NSTimeZone
import platform.Foundation.localTimeZone
import platform.UIKit.UIDatePickerMode
import platform.UIKit.UIDatePickerStyle

@Composable
actual fun AppDatePickerDialog(
    initialDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    onDismissRequest: () -> Unit,
    minDate: LocalDate?,
    maxDate: LocalDate?,
) {
    val onSelected by rememberUpdatedState(onDateSelected)
    val onDismiss by rememberUpdatedState(onDismissRequest)
    val setup = datePickerSetup(initialDate, minDate, maxDate)

    DisposableEffect(setup) {
        val calendar = pickerCalendar(NSTimeZone.localTimeZone)
        val presenter = SystemPickerPresenter(
            configure = { picker ->
                picker.calendar = calendar
                picker.timeZone = calendar.timeZone
                picker.datePickerMode = UIDatePickerMode.UIDatePickerModeDate
                picker.preferredDatePickerStyle = UIDatePickerStyle.UIDatePickerStyleInline
                picker.minimumDate = setup.min?.toNSDate(calendar)
                picker.maximumDate = setup.max?.toNSDate(calendar)
                picker.setDate(setup.start.toNSDate(calendar), animated = false)
            },
            onDone = { picker -> onSelected(picker.date.toLocalDate(calendar)) },
            onCancel = { onDismiss() },
        )
        presenter.present()
        onDispose { presenter.dismiss() }
    }
}

@Composable
actual fun AppTimePickerDialog(
    initialTime: LocalTime,
    onTimeSelected: (LocalTime) -> Unit,
    onDismissRequest: () -> Unit,
) {
    val onSelected by rememberUpdatedState(onTimeSelected)
    val onDismiss by rememberUpdatedState(onDismissRequest)

    DisposableEffect(initialTime) {
        val calendar = pickerCalendar(NSTimeZone.localTimeZone)
        val presenter = SystemPickerPresenter(
            configure = { picker ->
                picker.calendar = calendar
                picker.timeZone = calendar.timeZone
                picker.datePickerMode = UIDatePickerMode.UIDatePickerModeTime
                picker.preferredDatePickerStyle = UIDatePickerStyle.UIDatePickerStyleWheels
                picker.setDate(initialTime.toNSDate(calendar), animated = false)
            },
            onDone = { picker -> onSelected(picker.date.toLocalTime(calendar)) },
            onCancel = { onDismiss() },
        )
        presenter.present()
        onDispose { presenter.dismiss() }
    }
}
