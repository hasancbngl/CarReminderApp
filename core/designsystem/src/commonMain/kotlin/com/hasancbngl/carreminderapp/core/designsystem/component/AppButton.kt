package com.hasancbngl.carreminderapp.core.designsystem.component

import com.hasancbngl.carreminderapp.core.designsystem.theme.AppTheme
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hasancbngl.carreminderapp.core.designsystem.icon.AppIcons

/** Button variants from Components · Buttons. */
enum class AppButtonVariant {
    /** The one main action on a screen or sheet. */
    Filled,

    /** Important but secondary actions. */
    Tonal,

    /** A secondary action next to a filled one, or the action inside a card. */
    Outlined,

    /** Low-emphasis actions in rows, dialogs and snackbars. */
    Text,

    /** Text button in the surrounding content colour (warning banner action). */
    TextInherit,

    /** Destructive, always confirmed by a dialog. */
    Danger,
    DangerText,
    DangerOutlined,
}

/** Default 40 dp, large 48 dp (used full-width at the end of forms and sheets). */
enum class AppButtonSize { Default, Large }

/**
 * Pill-shaped button. While [isLoading] it shows an 18 dp spinner and ignores taps.
 * [compact] is the 36 dp action inside the oil card.
 */
@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: AppButtonVariant = AppButtonVariant.Filled,
    size: AppButtonSize = AppButtonSize.Default,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    fullWidth: Boolean = false,
    compact: Boolean = false,
) {
    val isTextStyle = variant == AppButtonVariant.Text ||
        variant == AppButtonVariant.TextInherit ||
        variant == AppButtonVariant.DangerText
    val hasLeading = leadingIcon != null || isLoading
    val horizontal = when {
        compact -> 14.dp
        isTextStyle -> 12.dp
        size == AppButtonSize.Large -> 28.dp
        else -> 24.dp
    }
    val start = if (hasLeading) horizontal - if (isTextStyle) 4.dp else 8.dp else horizontal
    val padding = PaddingValues(start = start, end = horizontal)
    val height = when {
        compact -> 36.dp
        size == AppButtonSize.Large -> 48.dp
        else -> 40.dp
    }
    val sizedModifier = modifier
        .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
        .then(if (compact) Modifier.height(height) else Modifier.heightIn(min = height))
    val textStyle = if (size == AppButtonSize.Large) {
        MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp)
    } else {
        MaterialTheme.typography.labelLarge
    }
    val handleClick = { if (!isLoading) onClick() }
    val content: @Composable RowScope.() -> Unit = {
        when {
            isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = LocalContentColor.current,
                    strokeWidth = 2.dp,
                )
                Spacer(Modifier.width(8.dp))
            }
            leadingIcon != null -> {
                Icon(imageVector = leadingIcon, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
        }
        Text(text = text, style = textStyle, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
    val colors = MaterialTheme.colorScheme
    when (variant) {
        AppButtonVariant.Filled -> Button(
            onClick = handleClick,
            modifier = sizedModifier,
            enabled = enabled,
            contentPadding = padding,
            content = content,
        )
        AppButtonVariant.Tonal -> FilledTonalButton(
            onClick = handleClick,
            modifier = sizedModifier,
            enabled = enabled,
            contentPadding = padding,
            content = content,
        )
        AppButtonVariant.Outlined -> OutlinedButton(
            onClick = handleClick,
            modifier = sizedModifier,
            enabled = enabled,
            border = outlinedBorder(enabled, colors.outline),
            contentPadding = padding,
            content = content,
        )
        AppButtonVariant.Text -> TextButton(
            onClick = handleClick,
            modifier = sizedModifier,
            enabled = enabled,
            contentPadding = padding,
            content = content,
        )
        AppButtonVariant.TextInherit -> TextButton(
            onClick = handleClick,
            modifier = sizedModifier,
            enabled = enabled,
            colors = ButtonDefaults.textButtonColors(contentColor = LocalContentColor.current),
            contentPadding = padding,
            content = content,
        )
        AppButtonVariant.Danger -> Button(
            onClick = handleClick,
            modifier = sizedModifier,
            enabled = enabled,
            colors = dangerFilledColors(),
            contentPadding = padding,
            content = content,
        )
        AppButtonVariant.DangerText -> TextButton(
            onClick = handleClick,
            modifier = sizedModifier,
            enabled = enabled,
            colors = ButtonDefaults.textButtonColors(contentColor = colors.error),
            contentPadding = padding,
            content = content,
        )
        AppButtonVariant.DangerOutlined -> OutlinedButton(
            onClick = handleClick,
            modifier = sizedModifier,
            enabled = enabled,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.error),
            border = outlinedBorder(enabled, colors.error),
            contentPadding = padding,
            content = content,
        )
    }
}

@Composable
private fun dangerFilledColors(): ButtonColors = ButtonDefaults.buttonColors(
    containerColor = MaterialTheme.colorScheme.error,
    contentColor = MaterialTheme.colorScheme.onError,
)

@Composable
private fun outlinedBorder(enabled: Boolean, color: androidx.compose.ui.graphics.Color): BorderStroke =
    BorderStroke(
        width = 1.dp,
        color = if (enabled) color else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
    )

// ---------- Previews: one per variant × state (enabled, disabled, loading), sizes, icons ----------

@Composable
private fun VariantStates(variant: AppButtonVariant, label: String, darkTheme: Boolean = false) {
    PreviewContainer(darkTheme = darkTheme) {
        AppButton(text = label, onClick = {}, variant = variant)
        AppButton(text = label, onClick = {}, variant = variant, enabled = false)
        AppButton(text = label, onClick = {}, variant = variant, isLoading = true)
    }
}

@Preview(name = "Filled") @Composable
private fun FilledPreview() = VariantStates(AppButtonVariant.Filled, "Save")

@Preview(name = "Filled · dark") @Composable
private fun FilledDarkPreview() = VariantStates(AppButtonVariant.Filled, "Save", darkTheme = true)

@Preview(name = "Tonal") @Composable
private fun TonalPreview() = VariantStates(AppButtonVariant.Tonal, "Edit car")

@Preview(name = "Tonal · dark") @Composable
private fun TonalDarkPreview() = VariantStates(AppButtonVariant.Tonal, "Edit car", darkTheme = true)

@Preview(name = "Outlined") @Composable
private fun OutlinedPreview() = VariantStates(AppButtonVariant.Outlined, "Mark done")

@Preview(name = "Outlined · dark") @Composable
private fun OutlinedDarkPreview() = VariantStates(AppButtonVariant.Outlined, "Mark done", darkTheme = true)

@Preview(name = "Text") @Composable
private fun TextPreview() = VariantStates(AppButtonVariant.Text, "Done")

@Preview(name = "Danger") @Composable
private fun DangerPreview() = VariantStates(AppButtonVariant.Danger, "Delete")

@Preview(name = "Danger · dark") @Composable
private fun DangerDarkPreview() = VariantStates(AppButtonVariant.Danger, "Delete", darkTheme = true)

@Preview(name = "Danger text") @Composable
private fun DangerTextPreview() = VariantStates(AppButtonVariant.DangerText, "Delete")

@Preview(name = "Sizes, icons, full width", widthDp = 360)
@Composable
private fun SizesPreview() {
    PreviewContainer {
        AppButton(text = "Save", onClick = {})
        AppButton(text = "Save car", onClick = {}, size = AppButtonSize.Large)
        AppButton(text = "View history", onClick = {}, variant = AppButtonVariant.Outlined, leadingIcon = AppIcons.History)
        AppButton(text = "Add km", onClick = {}, variant = AppButtonVariant.Text, leadingIcon = AppIcons.Plus)
        AppButton(text = "Mark done", onClick = {}, variant = AppButtonVariant.Outlined, compact = true)
        AppButton(text = "Save car", onClick = {}, size = AppButtonSize.Large, fullWidth = true)
        AppButton(
            text = "Delete car",
            onClick = {},
            variant = AppButtonVariant.DangerOutlined,
            size = AppButtonSize.Large,
            leadingIcon = AppIcons.Trash,
            fullWidth = true,
        )
    }
}

@Preview(name = "Text · dark") @Composable
private fun TextDarkPreview() = VariantStates(AppButtonVariant.Text, "Done", darkTheme = true)

@Preview(name = "Danger text · dark") @Composable
private fun DangerTextDarkPreview() = VariantStates(AppButtonVariant.DangerText, "Delete", darkTheme = true)

@Preview(name = "Danger outlined") @Composable
private fun DangerOutlinedPreview() = VariantStates(AppButtonVariant.DangerOutlined, "Delete car")

@Preview(name = "Danger outlined · dark") @Composable
private fun DangerOutlinedDarkPreview() = VariantStates(AppButtonVariant.DangerOutlined, "Delete car", darkTheme = true)

@Preview(name = "Text inherit · on warning banner colour") @Composable
private fun TextInheritPreview() = PreviewContainer {
    Surface(color = AppTheme.colors.statusSoonContainer, contentColor = AppTheme.colors.statusSoonOn, shape = AppTheme.shapes.lg) {
        Column(Modifier.padding(8.dp)) {
            AppButton(text = "Update km", onClick = {}, variant = AppButtonVariant.TextInherit)
            AppButton(text = "Update km", onClick = {}, variant = AppButtonVariant.TextInherit, enabled = false)
        }
    }
}

@Preview(name = "Long label truncates", widthDp = 200) @Composable
private fun LongLabelPreview() = PreviewContainer {
    AppButton(text = "Save changes to this car and its reminders", onClick = {}, fullWidth = true)
}

@Preview(name = "Font scale 2x", widthDp = 360) @Composable
private fun FontScalePreview() = PreviewContainer(fontScale = 2f) {
    AppButton(text = "Save car", onClick = {}, size = AppButtonSize.Large, fullWidth = true)
    AppButton(text = "View history", onClick = {}, variant = AppButtonVariant.Outlined, leadingIcon = AppIcons.History)
}
