package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.hasancbngl.carreminderapp.core.designsystem.picker.AppDatePickerDialog
import kotlinx.datetime.LocalDate

/**
 * Date field that opens the system date picker when tapped (Components · Date & time pickers).
 *
 * [date] is the current value, or null while empty. [dateText] is that value already formatted
 * per language (“14 Mar 2027”); pass "" when empty. [pickerStartDate] is where the picker opens
 * when [date] is null, usually today from the injected clock. [onDateChange] fires on OK / Done;
 * Cancel leaves the value unchanged. Whether the picker is open is kept here (UI-only state).
 */
@Composable
fun AppDatePickerField(
    label: String,
    date: LocalDate?,
    dateText: String,
    pickerStartDate: LocalDate,
    onDateChange: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    required: Boolean = false,
    placeholder: String? = null,
    helperText: String? = null,
    errorText: String? = null,
    enabled: Boolean = true,
    minDate: LocalDate? = null,
    maxDate: LocalDate? = null,
) {
    var pickerOpen by rememberSaveable { mutableStateOf(false) }
    AppDateField(
        value = dateText,
        label = label,
        onClick = { pickerOpen = true },
        modifier = modifier,
        required = required,
        placeholder = placeholder,
        helperText = helperText,
        errorText = errorText,
        enabled = enabled,
    )
    if (pickerOpen && enabled) {
        AppDatePickerDialog(
            initialDate = date ?: pickerStartDate,
            onDateSelected = {
                pickerOpen = false
                onDateChange(it)
            },
            onDismissRequest = { pickerOpen = false },
            minDate = minDate,
            maxDate = maxDate,
        )
    }
}

// Previews show the field; the system picker itself only opens on a device.

@Preview(name = "Filled", widthDp = 360) @Composable
private fun DatePickerFieldFilledPreview() = PreviewContainer {
    AppDatePickerField(
        label = "Insurance end date",
        date = LocalDate(2027, 3, 14),
        dateText = "14 Mar 2027",
        pickerStartDate = LocalDate(2026, 12, 21),
        onDateChange = {},
        required = true,
    )
}

@Preview(name = "Empty", widthDp = 360) @Composable
private fun DatePickerFieldEmptyPreview() = PreviewContainer {
    AppDatePickerField(
        label = "Next vehicle inspection date",
        date = null,
        dateText = "",
        pickerStartDate = LocalDate(2026, 12, 21),
        onDateChange = {},
        required = true,
    )
}

@Preview(name = "Helper", widthDp = 360) @Composable
private fun DatePickerFieldHelperPreview() = PreviewContainer {
    AppDatePickerField(
        label = "Date of last oil change",
        date = LocalDate(2026, 12, 21),
        dateText = "21 Dec 2026",
        pickerStartDate = LocalDate(2026, 12, 21),
        onDateChange = {},
        required = true,
        helperText = "Defaults to today",
    )
}

@Preview(name = "Error", widthDp = 360) @Composable
private fun DatePickerFieldErrorPreview() = PreviewContainer {
    AppDatePickerField(
        label = "Kasko end date",
        date = null,
        dateText = "",
        pickerStartDate = LocalDate(2026, 12, 21),
        onDateChange = {},
        required = true,
        errorText = "Pick the kasko end date, or turn kasko off",
    )
}

@Preview(name = "Disabled", widthDp = 360) @Composable
private fun DatePickerFieldDisabledPreview() = PreviewContainer {
    AppDatePickerField(
        label = "Kasko end date",
        date = null,
        dateText = "",
        pickerStartDate = LocalDate(2026, 12, 21),
        onDateChange = {},
        placeholder = "Turn on kasko first",
        enabled = false,
    )
}

@Preview(name = "Filled · dark", widthDp = 360) @Composable
private fun DatePickerFieldDarkPreview() = PreviewContainer(darkTheme = true) {
    AppDatePickerField(
        label = "Insurance end date",
        date = LocalDate(2027, 3, 14),
        dateText = "14 Mar 2027",
        pickerStartDate = LocalDate(2026, 12, 21),
        onDateChange = {},
        required = true,
    )
}
