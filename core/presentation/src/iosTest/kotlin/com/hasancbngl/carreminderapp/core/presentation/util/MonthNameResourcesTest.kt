package com.hasancbngl.carreminderapp.core.presentation.util

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isIn
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.Res
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.months_long
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.months_short
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.getStringArray
import kotlin.test.Test

/**
 * Reads the real month-name resources. iOS only: on the Android host JVM, Compose resources need
 * `android.content.res.Resources`, which is a stub there. The simulator's language decides whether
 * English or Turkish loads (the language can't be forced from a test), so both are accepted.
 */
class MonthNameResourcesTest {

    private val shortNames = listOf(
        listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"),
        listOf("Oca", "Şub", "Mar", "Nis", "May", "Haz", "Tem", "Ağu", "Eyl", "Eki", "Kas", "Ara"),
    )
    private val longNames = listOf(
        listOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December",
        ),
        listOf(
            "Ocak", "Şubat", "Mart", "Nisan", "Mayıs", "Haziran",
            "Temmuz", "Ağustos", "Eylül", "Ekim", "Kasım", "Aralık",
        ),
    )

    @Test
    fun `month name resources are a complete english or turkish set`() = runTest {
        assertThat(getStringArray(Res.array.months_short)).isIn(*shortNames.toTypedArray())
        assertThat(getStringArray(Res.array.months_long)).isIn(*longNames.toTypedArray())
    }

    @Test
    fun `spec sample formats from the loaded resources`() = runTest {
        val date = LocalDate(2027, 3, 14)
        assertThat(formatDate(date, getStringArray(Res.array.months_short))).isEqualTo("14 Mar 2027")
        assertThat(formatDate(date, getStringArray(Res.array.months_long)))
            .isIn("14 March 2027", "14 Mart 2027")
    }
}
