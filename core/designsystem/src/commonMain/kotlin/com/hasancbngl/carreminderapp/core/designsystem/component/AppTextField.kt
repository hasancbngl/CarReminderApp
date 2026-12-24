package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hasancbngl.carreminderapp.core.designsystem.icon.AppIcons
import com.hasancbngl.carreminderapp.core.designsystem.theme.AppTheme
import com.hasancbngl.carreminderapp.core.designsystem.theme.tabularNums

/**
 * Outlined text field with the label above the box (Components · Text fields).
 * Pass [errorText] to show the error state; it replaces [helperText].
 * Show errors only after the user leaves the field or taps Save, never while typing.
 *
 * Km fields: [keyboardType] = Number, [suffix] = "km", and an [outputTransformation] that adds
 * thousands separators per language. Plate: [capitalization] = Characters. Notes: [multiline].
 */
@Composable
fun AppTextField(
    state: TextFieldState,
    label: String,
    modifier: Modifier = Modifier,
    required: Boolean = false,
    placeholder: String? = null,
    helperText: String? = null,
    errorText: String? = null,
    suffix: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    multiline: Boolean = false,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
    imeAction: ImeAction = ImeAction.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    inputTransformation: InputTransformation? = null,
    outputTransformation: OutputTransformation? = null,
) {
    val isError = errorText != null
    val interactionSource = remember { MutableInteractionSource() }
    val colors = fieldColors(readOnly)
    FieldFrame(
        label = label,
        required = required,
        supportingText = errorText ?: helperText,
        isError = isError,
        enabled = enabled,
        modifier = modifier,
    ) {
        BasicTextField(
            state = state,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = if (multiline) 80.dp else 52.dp),
            enabled = enabled,
            readOnly = readOnly,
            textStyle = fieldTextStyle(),
            inputTransformation = inputTransformation,
            keyboardOptions = KeyboardOptions(
                capitalization = capitalization,
                keyboardType = keyboardType,
                imeAction = imeAction,
            ),
            onKeyboardAction = onKeyboardAction,
            lineLimits = if (multiline) TextFieldLineLimits.MultiLine(minHeightInLines = 2) else TextFieldLineLimits.SingleLine,
            outputTransformation = outputTransformation,
            interactionSource = interactionSource,
            cursorBrush = SolidColor(if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary),
            decorator = { innerTextField ->
                FieldDecoration(
                    value = state.text.toString(),
                    innerTextField = innerTextField,
                    enabled = enabled,
                    singleLine = !multiline,
                    isError = isError,
                    interactionSource = interactionSource,
                    colors = colors,
                    placeholder = placeholder,
                    suffix = suffix,
                    showErrorIcon = isError && suffix == null,
                )
            },
        )
    }
}

/**
 * Date field: looks like [AppTextField], shows [value] (already formatted per language)
 * and calls [onClick]; the caller then shows
 * [com.hasancbngl.carreminderapp.core.designsystem.picker.AppDatePickerDialog].
 */
@Composable
fun AppDateField(
    value: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    required: Boolean = false,
    placeholder: String? = null,
    helperText: String? = null,
    errorText: String? = null,
    enabled: Boolean = true,
) {
    val isError = errorText != null
    val interactionSource = remember { MutableInteractionSource() }
    val colors = fieldColors(readOnly = false)
    FieldFrame(
        label = label,
        required = required,
        supportingText = errorText ?: helperText,
        isError = isError,
        enabled = enabled,
        modifier = modifier,
    ) {
        Box {
            BasicTextField(
                value = value,
                onValueChange = {},
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                enabled = enabled,
                readOnly = true,
                singleLine = true,
                textStyle = fieldTextStyle(),
                interactionSource = interactionSource,
                decorationBox = { innerTextField ->
                    FieldDecoration(
                        value = value,
                        innerTextField = innerTextField,
                        enabled = enabled,
                        singleLine = true,
                        isError = isError,
                        interactionSource = interactionSource,
                        colors = colors,
                        placeholder = placeholder,
                        suffix = null,
                        showErrorIcon = false,
                        trailingIcon = {
                            Icon(AppIcons.Calendar, contentDescription = null, modifier = Modifier.size(20.dp))
                        },
                    )
                },
            )
            Box(
                Modifier
                    .matchParentSize()
                    .clickable(
                        enabled = enabled,
                        role = Role.Button,
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick,
                    ),
            )
        }
    }
}

/** Label above, content, helper or error below (`.field`). Shared by every labelled input. */
@Composable
internal fun FieldFrame(
    label: String,
    required: Boolean,
    supportingText: String?,
    isError: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    box: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier.alpha(if (enabled) 1f else 0.38f),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = buildAnnotatedString {
                append(label)
                if (required) {
                    append(" ")
                    withStyle(SpanStyle(color = colors.error)) { append("*") }
                }
            },
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp, letterSpacing = 0.sp),
            color = if (isError) colors.error else colors.onSurfaceVariant,
        )
        box()
        if (supportingText != null) {
            Text(
                text = supportingText,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.sp),
                color = if (isError) colors.error else colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun FieldDecoration(
    value: String,
    innerTextField: @Composable () -> Unit,
    enabled: Boolean,
    singleLine: Boolean,
    isError: Boolean,
    interactionSource: MutableInteractionSource,
    colors: TextFieldColors,
    placeholder: String?,
    suffix: String?,
    showErrorIcon: Boolean,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    OutlinedTextFieldDefaults.DecorationBox(
        value = value,
        innerTextField = innerTextField,
        enabled = enabled,
        singleLine = singleLine,
        visualTransformation = VisualTransformation.None,
        interactionSource = interactionSource,
        isError = isError,
        placeholder = placeholder?.let { { Text(text = it, style = fieldTextStyle()) } },
        trailingIcon = when {
            showErrorIcon -> {
                { Icon(AppIcons.Alert, contentDescription = null, modifier = Modifier.size(20.dp)) }
            }
            else -> trailingIcon
        },
        suffix = suffix?.let {
            { Text(text = it, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, lineHeight = 20.sp, letterSpacing = 0.sp)) }
        },
        colors = colors,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
        container = {
            OutlinedTextFieldDefaults.Container(
                enabled = enabled,
                isError = isError,
                interactionSource = interactionSource,
                colors = colors,
                shape = AppTheme.shapes.md,
                focusedBorderThickness = 2.dp,
                unfocusedBorderThickness = 1.dp,
            )
        },
    )
}

@Composable
private fun fieldTextStyle() = MaterialTheme.typography.bodyLarge
    .copy(color = MaterialTheme.colorScheme.onSurface, letterSpacing = 0.sp)
    .tabularNums()

@Composable
private fun fieldColors(readOnly: Boolean): TextFieldColors {
    val c = MaterialTheme.colorScheme
    val container = if (readOnly) c.surfaceContainerLow else c.surfaceContainerLowest
    val border = if (readOnly) c.outlineVariant else c.outline
    return OutlinedTextFieldDefaults.colors(
        focusedContainerColor = container,
        unfocusedContainerColor = container,
        disabledContainerColor = container,
        errorContainerColor = container,
        focusedBorderColor = if (readOnly) border else c.primary,
        unfocusedBorderColor = border,
        disabledBorderColor = c.onSurface,
        errorBorderColor = c.error,
        focusedTextColor = c.onSurface,
        unfocusedTextColor = c.onSurface,
        disabledTextColor = c.onSurface,
        errorTextColor = c.onSurface,
        focusedPlaceholderColor = c.onSurfaceVariant.copy(alpha = 0.8f),
        unfocusedPlaceholderColor = c.onSurfaceVariant.copy(alpha = 0.8f),
        disabledPlaceholderColor = c.onSurfaceVariant.copy(alpha = 0.8f),
        focusedSuffixColor = c.onSurfaceVariant,
        unfocusedSuffixColor = c.onSurfaceVariant,
        errorSuffixColor = c.onSurfaceVariant,
        focusedTrailingIconColor = c.onSurfaceVariant,
        unfocusedTrailingIconColor = c.onSurfaceVariant,
        errorTrailingIconColor = c.error,
        cursorColor = c.primary,
        errorCursorColor = c.error,
    )
}

// ---------- Previews: one per state in Components · Text fields ----------

@Preview(name = "Empty · placeholder", widthDp = 360) @Composable
private fun EmptyPreview() = PreviewContainer {
    AppTextField(rememberTextFieldState(), label = "Plate", required = true, placeholder = "34 ABC 123")
}

@Preview(name = "Plate · uppercase keyboard", widthDp = 360) @Composable
private fun PlatePreview() = PreviewContainer {
    AppTextField(
        rememberTextFieldState("34 ABC 12"),
        label = "Plate",
        required = true,
        placeholder = "34 ABC 123",
        capitalization = KeyboardCapitalization.Characters,
        helperText = "Focused · 2 dp primary border",
    )
}

@Preview(name = "Filled", widthDp = 360) @Composable
private fun FilledPreview() = PreviewContainer {
    AppTextField(rememberTextFieldState("Fiat Egea 2021"), label = "Name or model", required = true)
}

@Preview(name = "Error", widthDp = 360) @Composable
private fun ErrorPreview() = PreviewContainer {
    AppTextField(rememberTextFieldState("34 AB"), label = "Plate", required = true, errorText = "Enter a plate like 34 ABC 123")
}

@Preview(name = "Suffix + helper", widthDp = 360) @Composable
private fun SuffixPreview() = PreviewContainer {
    AppTextField(
        rememberTextFieldState("93,400"),
        label = "Current km",
        required = true,
        suffix = "km",
        helperText = "Suffix + helper text",
        keyboardType = KeyboardType.Number,
    )
}

@Preview(name = "Suffix + error", widthDp = 360) @Composable
private fun SuffixErrorPreview() = PreviewContainer {
    AppTextField(
        rememberTextFieldState("92,000"),
        label = "Current km",
        suffix = "km",
        errorText = "Can't be lower than your last entry (93,400 km)",
        keyboardType = KeyboardType.Number,
    )
}

@Preview(name = "Date", widthDp = 360) @Composable
private fun DatePreview() = PreviewContainer {
    AppDateField(value = "14 Mar 2027", label = "Insurance end date", required = true, onClick = {})
}

@Preview(name = "Disabled", widthDp = 360) @Composable
private fun DisabledPreview() = PreviewContainer {
    AppTextField(rememberTextFieldState(), label = "Kasko end date", placeholder = "Turn on kasko first", enabled = false, helperText = "Disabled · 38% opacity")
}

@Preview(name = "Read-only", widthDp = 360) @Composable
private fun ReadOnlyPreview() = PreviewContainer {
    AppTextField(rememberTextFieldState("93,400 km · 18 Dec 2026"), label = "Last km entry", readOnly = true)
}

@Preview(name = "Multiline note", widthDp = 360) @Composable
private fun MultilinePreview() = PreviewContainer {
    AppTextField(rememberTextFieldState(), label = "Note (optional)", placeholder = "Garage, oil brand, cost…", multiline = true)
}

@Preview(name = "Long label wraps · dark", widthDp = 320) @Composable
private fun LongLabelDarkPreview() = PreviewContainer(darkTheme = true) {
    AppTextField(rememberTextFieldState("06 ÇĞŞ 482"), label = "Compulsory traffic insurance end date and policy number", required = true)
}

@Preview(name = "Font scale 2x", widthDp = 360) @Composable
private fun FieldFontScalePreview() = PreviewContainer(fontScale = 2f) {
    AppTextField(
        rememberTextFieldState("93,400"),
        label = "Current km",
        required = true,
        suffix = "km",
        errorText = "Can't be lower than your last entry (93,400 km)",
        keyboardType = KeyboardType.Number,
    )
}
