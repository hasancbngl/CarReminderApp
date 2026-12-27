package com.hasancbngl.carreminderapp.core.presentation.util

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import kotlin.test.Test

class NumberFormatTest {

    @Test
    fun groupsDigitsInThreesWithTheLanguageSeparator() {
        mapOf(
            0 to "0", 999 to "999", 1_000 to "1,000", 9_400 to "9,400",
            100_000 to "100,000", 1_234_567 to "1,234,567",
        ).forEach { (value, text) -> assertThat(formatGrouped(value, ","), name = "$value").isEqualTo(text) }
        assertThat(formatGrouped(9_400, ".")).isEqualTo("9.400")
    }

    @Test
    fun negativeAndExtremeValuesKeepTheSignAndDoNotOverflow() {
        assertThat(formatGrouped(-1_400, ",")).isEqualTo("-1,400")
        assertThat(formatGrouped(Int.MAX_VALUE, ",")).isEqualTo("2,147,483,647")
        assertThat(formatGrouped(Int.MIN_VALUE, ",")).isEqualTo("-2,147,483,648")
    }

    @Test
    fun parsesTypedKmWithAnyGroupingCharacters() {
        mapOf(
            "89400" to 89_400, "89,400" to 89_400, "89.400" to 89_400, " 89 400 " to 89_400,
            "0" to 0, "007" to 7, "2147483647" to Int.MAX_VALUE,
        ).forEach { (text, value) -> assertThat(parseGroupedInt(text), name = "\"$text\"").isEqualTo(value) }
    }

    @Test
    fun rejectsEmptyNonNumericNegativeAndTooLargeInput() {
        listOf("", "   ", ",", "-5", "1e5", "12a", "٣٤", "2147483648", "99999999999999999999", "8️⃣").forEach { text ->
            assertThat(parseGroupedInt(text), name = "\"$text\"").isNull()
        }
    }
}
