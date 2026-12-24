package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.datetime.LocalDate

/**
 * Form group card (`.card.form-group`): fields 14 dp apart inside 16 dp padding.
 * Put a [SectionHeader] above it (“Car”, “Insurance & kasko”, …). For two fields side by side,
 * put them in a `Row` with `Modifier.weight(1f)` each and a 12 dp gap.
 */
@Composable
fun AppFormSection(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    AppCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = content,
        )
    }
}

@Composable
private fun FormSample(darkTheme: Boolean) = PreviewContainer(darkTheme = darkTheme) {
    SectionHeader("Insurance & kasko")
    AppFormSection {
        AppDatePickerField(
            label = "Insurance end date",
            date = LocalDate(2027, 3, 14),
            dateText = "14 Mar 2027",
            pickerStartDate = LocalDate(2026, 12, 21),
            onDateChange = {},
            required = true,
        )
        AppToggleRow("I have kasko", checked = true, onCheckedChange = {}, subtitle = "Optional. Tracked as its own item")
        AppDatePickerField(
            label = "Kasko end date",
            date = null,
            dateText = "",
            pickerStartDate = LocalDate(2026, 12, 21),
            onDateChange = {},
            required = true,
        )
    }
    SectionHeader("Oil change")
    AppFormSection {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AppTextField(
                rememberTextFieldState("10,000"),
                label = "Interval",
                required = true,
                suffix = "km",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1f),
            )
            AppTextField(
                rememberTextFieldState("12"),
                label = "Time limit",
                suffix = "mo",
                helperText = "Optional",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1f),
            )
        }
    }
    SectionHeader("Vehicle inspection")
    AppFormSection {
        AppSegmentedButtonRow(listOf("1 year", "2 years"), selectedIndex = 1, onSelect = {}, label = "Inspection interval", required = true)
    }
}

@Preview(name = "Form sections", widthDp = 360, heightDp = 900) @Composable
private fun FormSectionsPreview() = FormSample(darkTheme = false)

@Preview(name = "Form sections · dark", widthDp = 360, heightDp = 900) @Composable
private fun FormSectionsDarkPreview() = FormSample(darkTheme = true)
