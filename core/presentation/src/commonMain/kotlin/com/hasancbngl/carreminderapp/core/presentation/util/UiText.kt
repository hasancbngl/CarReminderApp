package com.hasancbngl.carreminderapp.core.presentation.util

import androidx.compose.runtime.Composable
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.Res
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.months_short
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.thousands_separator
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.getStringArray
import org.jetbrains.compose.resources.stringResource

/**
 * A string that comes from, or could come from, a Compose Multiplatform string resource.
 * Use [asString] in composition and [asStringAsync] outside it (e.g. snackbars from events).
 *
 * Arguments of [Resource] may themselves be [UiText] (for example a [ShortDate]); they are
 * resolved in the current language first.
 */
sealed interface UiText {
    data class DynamicString(val value: String) : UiText

    class Resource(
        val id: StringResource,
        val args: Array<Any> = emptyArray(),
    ) : UiText

    /** "14 Mar 2027" / "14 Mar 2027" in the current language. */
    data class ShortDate(val date: LocalDate) : UiText

    /** "9,400" / "9.400" in the current language. */
    data class Grouped(val value: Int) : UiText

    @Composable
    fun asString(): String = when (this) {
        is DynamicString -> value
        is Resource -> stringResource(id, *args.map { if (it is UiText) it.asString() else it }.toTypedArray())
        is ShortDate -> date.toShortDateText()
        is Grouped -> value.toGroupedText()
    }

    suspend fun asStringAsync(): String = when (this) {
        is DynamicString -> value
        is Resource -> getString(id, *args.map { if (it is UiText) it.asStringAsync() else it }.toTypedArray())
        is ShortDate -> formatDate(date, getStringArray(Res.array.months_short))
        is Grouped -> formatGrouped(value, getString(Res.string.thousands_separator))
    }
}
