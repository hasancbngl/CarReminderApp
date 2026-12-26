package com.hasancbngl.carreminderapp.core.domain.car

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class PlateTest {

    @Test
    fun `lowercase plate is uppercased and spaced`() {
        assertThat(normalizePlate("34abc123")).isEqualTo("34 ABC 123")
    }

    @Test
    fun `turkish i and dotless i uppercase the Turkish way`() {
        assertThat(normalizePlate("35 izm 482")).isEqualTo("35 İZM 482")
        assertThat(normalizePlate("06 kıl 07")).isEqualTo("06 KIL 07")
    }

    @Test
    fun `any whitespace is removed before spacing`() {
        listOf("  34 ABC 123  ", "34  ABC   123", "34\tABC\n123", "34 ABC 123", "3 4AB C12 3").forEach { raw ->
            assertThat(normalizePlate(raw), name = "raw=\"$raw\"").isEqualTo("34 ABC 123")
        }
    }

    @Test
    fun `a canonical plate is unchanged so normalizing twice is safe`() {
        listOf("34 ABC 123", "35 İZM 482", "06 A 12", "81 ÇĞŞ 12345").forEach { plate ->
            assertThat(normalizePlate(plate), name = plate).isEqualTo(plate)
            assertThat(normalizePlate(normalizePlate(plate)), name = plate).isEqualTo(plate)
        }
    }

    @Test
    fun `shortest and longest letter and number groups are spaced`() {
        assertThat(normalizePlate("06a12")).isEqualTo("06 A 12")
        assertThat(normalizePlate("81çğş12345")).isEqualTo("81 ÇĞŞ 12345")
    }

    @Test
    fun `input without the plate shape is only uppercased and compacted`() {
        mapOf(
            "abc" to "ABC",
            "34 abcd 123" to "34ABCD123", // four letters
            "34 abc 123456" to "34ABC123456", // six digits
            "3abc12" to "3ABC12", // one-digit province
            "34 qwx 12" to "34 QWX 12", // Latin letters outside the Turkish alphabet still match the shape
            "" to "",
            "   " to "",
        ).forEach { (raw, expected) ->
            assertThat(normalizePlate(raw), name = "raw=\"$raw\"").isEqualTo(expected)
        }
    }

    @Test
    fun `non ascii digits are not treated as plate digits`() {
        // Arabic-Indic digits must not produce a "canonical" plate that differs from what users type.
        assertThat(normalizePlate("٣٤abc١٢٣")).isEqualTo("٣٤ABC١٢٣")
    }
}
