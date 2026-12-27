package com.hasancbngl.carreminderapp.core.presentation.tracking

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class ApproxUnitTest {

    @Test
    fun followsThePrototypeThresholds() {
        mapOf<Int, ApproxUnit>(
            -3 to ApproxUnit.Now,
            0 to ApproxUnit.Now,
            1 to ApproxUnit.Days(1),
            13 to ApproxUnit.Days(13),
            14 to ApproxUnit.Weeks(2),
            17 to ApproxUnit.Weeks(2), // 2.43
            18 to ApproxUnit.Weeks(3), // 2.57
            59 to ApproxUnit.Weeks(8),
            60 to ApproxUnit.Months(2),
            75 to ApproxUnit.Months(3), // 2.5 rounds up like Math.round
            Int.MAX_VALUE to ApproxUnit.Months(71_582_788),
        ).forEach { (days, unit) -> assertThat(approxUnit(days), name = "$days").isEqualTo(unit) }
    }
}
