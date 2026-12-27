package com.hasancbngl.carreminderapp.feature.kmupdate.domain

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import kotlin.test.Test

class KmValidationTest {

    @Test
    fun aMissingKmIsRejected() {
        assertThat(validateKmUpdate(null, 93_400)).isEqualTo(KmUpdateError.Missing)
    }

    @Test
    fun theLastEntryIsTheLowerBoundAndEqualIsAllowed() {
        assertThat(validateKmUpdate(92_000, 93_400)).isEqualTo(KmUpdateError.BelowLastEntry(93_400))
        assertThat(validateKmUpdate(93_399, 93_400)).isEqualTo(KmUpdateError.BelowLastEntry(93_400))
        assertThat(validateKmUpdate(93_400, 93_400)).isNull()
        assertThat(validateKmUpdate(Int.MAX_VALUE, 93_400)).isNull()
    }

    @Test
    fun withoutAnyEntryEveryKmIsAccepted() {
        assertThat(validateKmUpdate(0, null)).isNull()
    }
}
