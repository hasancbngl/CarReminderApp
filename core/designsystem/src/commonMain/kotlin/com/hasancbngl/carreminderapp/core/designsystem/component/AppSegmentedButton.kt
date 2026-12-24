package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hasancbngl.carreminderapp.core.designsystem.icon.AppIcons

/**
 * Full-width single-choice segmented button (inspection interval, language override).
 * [disabledIndices] marks options that can't be picked. With a [label] it sits under a field
 * label like a text field (“Inspection interval *”); without one it stands alone (Settings · Language).
 */
@Composable
fun AppSegmentedButtonRow(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    disabledIndices: Set<Int> = emptySet(),
    label: String? = null,
    required: Boolean = false,
) {
    if (label == null) {
        SegmentedRow(options, selectedIndex, onSelect, disabledIndices, modifier)
    } else {
        FieldFrame(
            label = label,
            required = required,
            supportingText = null,
            isError = false,
            enabled = true,
            modifier = modifier,
        ) {
            SegmentedRow(options, selectedIndex, onSelect, disabledIndices, Modifier)
        }
    }
}

@Composable
private fun SegmentedRow(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    disabledIndices: Set<Int>,
    modifier: Modifier,
) {
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            SegmentedButton(
                selected = selected,
                onClick = { onSelect(index) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                enabled = index !in disabledIndices,
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                    activeContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    activeBorderColor = MaterialTheme.colorScheme.outline,
                    inactiveContentColor = MaterialTheme.colorScheme.onSurface,
                    inactiveBorderColor = MaterialTheme.colorScheme.outline,
                ),
                icon = {
                    if (selected) Icon(AppIcons.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
            )
        }
    }
}

@Preview(name = "Inspection interval · labelled", widthDp = 360) @Composable
private fun IntervalPreview() = PreviewContainer {
    AppSegmentedButtonRow(listOf("1 year", "2 years"), selectedIndex = 1, onSelect = {}, label = "Inspection interval", required = true)
}

@Preview(name = "Language · 3 options", widthDp = 360) @Composable
private fun LanguagePreview() = PreviewContainer {
    AppSegmentedButtonRow(listOf("Device", "Türkçe", "English"), selectedIndex = 0, onSelect = {})
}

@Preview(name = "Disabled option", widthDp = 360) @Composable
private fun DisabledOptionPreview() = PreviewContainer {
    AppSegmentedButtonRow(listOf("1 year", "2 years"), selectedIndex = 0, onSelect = {}, disabledIndices = setOf(1))
}

@Preview(name = "Dark", widthDp = 360) @Composable
private fun SegmentedDarkPreview() = PreviewContainer(darkTheme = true) {
    AppSegmentedButtonRow(listOf("Device", "Türkçe", "English"), selectedIndex = 0, onSelect = {})
}
