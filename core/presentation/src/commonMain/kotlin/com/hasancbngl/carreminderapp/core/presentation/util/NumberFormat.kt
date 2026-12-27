package com.hasancbngl.carreminderapp.core.presentation.util

import androidx.compose.runtime.Composable
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.Res
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.thousands_separator
import org.jetbrains.compose.resources.stringResource

/** "9,400" in English, "9.400" in Turkish: the separator follows the app language. */
@Composable
fun Int.toGroupedText(): String = formatGrouped(this, stringResource(Res.string.thousands_separator))

/** [value] with [separator] between groups of three digits; a minus sign stays in front. */
fun formatGrouped(value: Int, separator: String): String {
    val digits = value.toLong().let { if (it < 0) -it else it }.toString()
    val grouped = digits.reversed().chunked(3).joinToString(separator).reversed()
    return if (value < 0) "-$grouped" else grouped
}

/**
 * Reads a km value typed by the user: digits plus any grouping characters (",", ".", spaces).
 * `null` when there are no digits or the value does not fit an [Int].
 */
fun parseGroupedInt(text: String): Int? {
    val digits = text.filter { it in '0'..'9' }
    if (digits.isEmpty()) return null
    if (text.any { !(it in '0'..'9' || it == ',' || it == '.' || it.isWhitespace()) }) return null
    return digits.trimStart('0').ifEmpty { "0" }.takeIf { it.length <= 10 }?.toLongOrNull()
        ?.takeIf { it <= Int.MAX_VALUE }?.toInt()
}
