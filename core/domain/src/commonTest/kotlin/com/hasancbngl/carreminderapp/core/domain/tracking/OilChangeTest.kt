package com.hasancbngl.carreminderapp.core.domain.tracking

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import kotlinx.datetime.LocalDate
import kotlin.test.Test

class OilChangeTest {

    @Test
    fun prototypeFiatEstimatesTheDateFromTheAverageOfTheLast60Days() {
        // Window: 18 Dec back to 19 Oct -> entries of 21 Nov (91,900) and 18 Dec (93,400): 1,500 km / 27 days.
        val oil = oilChange(fiat(), fiatEntries(), TODAY)

        assertThat(oil.averageKmPerDay).isEqualTo(1_500.0 / 27)
        assertThat(oil.kmLeft).isEqualTo(600)
        assertThat(oil.estimatedDate).isEqualTo(day(11)) // ceil(600 / 55.55) = 11
        assertThat(oil.reason).isEqualTo(OilDueReason.ESTIMATE)
        assertThat(oil.daysLeft).isEqualTo(11)
        assertThat(oil.status).isEqualTo(ItemStatus.DUE_SOON)
        assertThat(oil.kmUsed).isEqualTo(9_400)
        assertThat(oil.percentUsed).isEqualTo(94)
        assertThat(oil.timeLimitDate).isEqualTo(LocalDate(2027, 9, 1))
    }

    @Test
    fun anEntryExactly60DaysBeforeTheNewestCountsAnd61DaysDoesNot() {
        val newest = entry(TODAY, 2_000)
        val at60 = listOf(newest, entry(day(-60), 800))
        val at61 = listOf(newest, entry(day(-61), 800))

        assertThat(averageKmPerDay(at60)).isEqualTo(1_200.0 / 60)
        assertThat(averageKmPerDay(at61)).isNull()
    }

    @Test
    fun theWindowIsAnchoredOnTheNewestEntryNotOnToday() {
        val oldButClose = listOf(entry(day(-200), 2_000), entry(day(-210), 1_000))

        assertThat(averageKmPerDay(oldButClose)).isEqualTo(100.0)
    }

    @Test
    fun noAverageWithZeroOrOneEntrySameDayEntriesOrNoKmDriven() {
        listOf(
            emptyList(),
            listOf(entry(TODAY, 1_000)),
            listOf(entry(TODAY, 1_000), entry(TODAY, 1_500)),
            listOf(entry(TODAY, 1_000), entry(day(-10), 1_000)),
        ).forEach { entries ->
            assertThat(averageKmPerDay(entries), name = "$entries").isNull()
        }
    }

    @Test
    fun withoutAnEstimateTheTimeLimitDecides() {
        val oil = oilChange(fiat(), listOf(entry(TODAY, 90_000)), TODAY)

        assertThat(oil.averageKmPerDay).isNull()
        assertThat(oil.estimatedDate).isNull()
        assertThat(oil.reason).isEqualTo(OilDueReason.TIME_LIMIT)
        assertThat(oil.dueDate).isEqualTo(LocalDate(2027, 9, 1))
    }

    @Test
    fun theTimeLimitWinsWhenItComesBeforeTheEstimate() {
        val car = fiat().copy(oilChangeTimeLimitMonths = 3) // 1 Dec 2026, already passed
        val oil = oilChange(car, fiatEntries(), TODAY)

        assertThat(oil.reason).isEqualTo(OilDueReason.TIME_LIMIT)
        assertThat(oil.daysLeft).isEqualTo(-20)
        assertThat(oil.status).isEqualTo(ItemStatus.OVERDUE)
    }

    @Test
    fun withoutEstimateOrTimeLimitOnlyTheKmLimitApplies() {
        val oil = oilChange(fiat().copy(oilChangeTimeLimitMonths = null), emptyList(), TODAY)

        assertThat(oil.reason).isEqualTo(OilDueReason.KM_ONLY)
        assertThat(oil.status).isEqualTo(ItemStatus.OK)
        assertThat(oil.dueDate).isNull()
        assertThat(oil.kmLeft).isEqualTo(10_000) // current km falls back to the last oil change km
    }

    @Test
    fun reachingTheKmLimitExactlyIsOverdueWhateverTheDates() {
        val oil = oilChange(fiat(), listOf(entry(TODAY, 94_000), entry(day(-10), 93_000)), TODAY)

        assertThat(oil.kmLeft).isEqualTo(0)
        assertThat(oil.reason).isEqualTo(OilDueReason.KM_LIMIT_REACHED)
        assertThat(oil.status).isEqualTo(ItemStatus.OVERDUE)
        assertThat(oil.percentUsed).isEqualTo(100)
        assertThat(oil.estimatedDate).isNull()
    }

    @Test
    fun oneKmBeforeTheLimitIsNotOverdue() {
        val oil = oilChange(fiat().copy(oilChangeTimeLimitMonths = null), listOf(entry(TODAY, 93_999)), TODAY)

        assertThat(oil.kmLeft).isEqualTo(1)
        assertThat(oil.status).isEqualTo(ItemStatus.OK)
    }

    @Test
    fun currentKmIsTheHighestEntryAndKmUsedNeverGoesNegative() {
        val entries = listOf(entry(TODAY, 80_000, id = 2), entry(day(-1), 85_000, id = 1))
        val oil = oilChange(fiat(), entries, TODAY)

        assertThat(currentKm(fiat(), entries)).isEqualTo(85_000)
        assertThat(oilChange(fiat(), listOf(entry(TODAY, 1)), TODAY).kmUsed).isEqualTo(0)
        assertThat(oil.kmUsed).isEqualTo(1_000)
    }

    @Test
    fun hugeKmValuesDoNotOverflow() {
        val car = fiat().copy(lastOilChangeKm = Int.MAX_VALUE - 5, oilChangeIntervalKm = 50_000, oilChangeTimeLimitMonths = null)
        val oil = oilChange(car, listOf(entry(TODAY, Int.MAX_VALUE)), TODAY)

        assertThat(oil.kmDue).isEqualTo(Int.MAX_VALUE)
        assertThat(oil.kmLeft).isEqualTo(49_995)
        assertThat(oil.status).isEqualTo(ItemStatus.OK)
    }

    @Test
    fun anEstimateBeyondAHundredYearsCountsAsNoEstimate() {
        val car = fiat().copy(oilChangeTimeLimitMonths = null, oilChangeIntervalKm = 50_000, lastOilChangeKm = 0)
        val oil = oilChange(car, listOf(entry(TODAY, 1), entry(day(-60), 0)), TODAY)

        assertThat(oil.averageKmPerDay).isNotNull()
        assertThat(oil.estimatedDate).isNull()
        assertThat(oil.reason).isEqualTo(OilDueReason.KM_ONLY)
    }

    @Test
    fun timeLimitFromTheEndOfAMonthClampsToTheLastDay() {
        val car = fiat().copy(lastOilChangeDate = LocalDate(2027, 1, 31), oilChangeTimeLimitMonths = 1)

        assertThat(oilChange(car, emptyList(), TODAY).timeLimitDate).isEqualTo(LocalDate(2027, 2, 28))
    }

    @Test
    fun anEstimateRoundsUpSoItNeverLandsBeforeTheKmLimit() {
        // 10 km/day, 15 km left -> 1.5 days -> 2 days.
        val car = fiat().copy(oilChangeTimeLimitMonths = null, lastOilChangeKm = 0, oilChangeIntervalKm = 1_115)
        val oil = oilChange(car, listOf(entry(TODAY, 1_100), entry(day(-10), 1_000)), TODAY)

        assertThat(oil.estimatedDate).isEqualTo(day(2))
    }
}
