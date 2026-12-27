package com.hasancbngl.carreminderapp.core.presentation.util

import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.insert
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.Res
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.thousands_separator
import org.jetbrains.compose.resources.stringResource

/** Longest km value a field accepts: 7 digits (9,999,999 km). */
const val MAX_KM_DIGITS = 7

/**
 * Km and number fields store plain digits; [KmInputTransformation] drops anything else (pasted
 * grouping characters, letters, emoji) and caps the length, and the output transformation from
 * [rememberGroupedDigitsOutput] shows the digits grouped ("89,400" / "89.400").
 */
class KmInputTransformation(private val maxDigits: Int = MAX_KM_DIGITS) : InputTransformation {
    override fun TextFieldBuffer.transformInput() {
        val current = asCharSequence().toString()
        val digits = current.filter { it in '0'..'9' }.take(maxDigits)
        if (digits != current) replace(0, length, digits)
    }
}

/** Inserts [separator] between groups of three digits, only on screen. */
class GroupedDigitsOutputTransformation(private val separator: String) : OutputTransformation {
    override fun TextFieldBuffer.transformOutput() {
        val digitCount = length
        var index = digitCount - 3
        while (index > 0) {
            insert(index, separator)
            index -= 3
        }
    }
}

@Composable
fun rememberGroupedDigitsOutput(): OutputTransformation {
    val separator = stringResource(Res.string.thousands_separator)
    return remember(separator) { GroupedDigitsOutputTransformation(separator) }
}

/** The digits a km field holds, as an Int; `null` when empty. */
fun CharSequence.toKmOrNull(): Int? = toString().takeIf { it.isNotEmpty() }?.let(::parseGroupedInt)
