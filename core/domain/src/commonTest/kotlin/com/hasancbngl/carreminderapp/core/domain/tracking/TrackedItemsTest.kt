package com.hasancbngl.carreminderapp.core.domain.tracking

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isInstanceOf
import assertk.assertions.isTrue
import kotlinx.datetime.LocalDate
import kotlin.test.Test

class TrackedItemsTest {

    @Test
    fun statusBoundariesAre15Ok14DueSoon0DueSoonMinus1Overdue() {
        mapOf(
            Int.MAX_VALUE to ItemStatus.OK,
            15 to ItemStatus.OK,
            14 to ItemStatus.DUE_SOON,
            0 to ItemStatus.DUE_SOON,
            -1 to ItemStatus.OVERDUE,
            Int.MIN_VALUE to ItemStatus.OVERDUE,
        ).forEach { (days, status) ->
            assertThat(statusForDaysLeft(days), name = "$days days").isEqualTo(status)
        }
    }

    @Test
    fun datedItemCountsCalendarDaysAcrossTheYearEnd() {
        val car = fiat().copy(insuranceEndDate = LocalDate(2027, 1, 4))

        val insurance = trackedItems(withKm(car, fiatEntries()), TODAY)
            .first { it.type == TrackedItemType.INSURANCE } as DatedItem

        assertThat(insurance.daysLeft).isEqualTo(14)
        assertThat(insurance.status).isEqualTo(ItemStatus.DUE_SOON)
    }

    @Test
    fun prototypeFiatIsOilDueSoonThenEverythingElseByDaysLeft() {
        val items = trackedItems(withKm(fiat(), fiatEntries()), TODAY)

        assertThat(items.map { it.type }).containsExactly(
            TrackedItemType.OIL_CHANGE,
            TrackedItemType.MTV,
            TrackedItemType.INSURANCE,
            TrackedItemType.KASKO,
            TrackedItemType.VEHICLE_INSPECTION,
        )
        assertThat(items.first().status).isEqualTo(ItemStatus.DUE_SOON)
        assertThat(items.drop(1).map { it.status }.toSet()).isEqualTo(setOf(ItemStatus.OK))
    }

    @Test
    fun overdueComesBeforeDueSoonEvenWithMoreDaysPastDue() {
        val car = fiat().copy(
            insuranceEndDate = day(-30),
            nextInspectionDate = day(0),
            kaskoEndDate = day(-1),
        )

        val items = trackedItems(withKm(car, fiatEntries()), TODAY)

        assertThat(items.take(3).map { it.type }).containsExactly(
            TrackedItemType.INSURANCE,
            TrackedItemType.KASKO,
            TrackedItemType.VEHICLE_INSPECTION,
        )
    }

    @Test
    fun itemsDueTheSameDayKeepTheFixedOrder() {
        val same = day(100)
        val car = fiat().copy(
            insuranceEndDate = same,
            kaskoEndDate = same,
            nextInspectionDate = same,
            mtvNextDueDate = same,
            oilChangeTimeLimitMonths = null,
        )

        val items = trackedItems(withKm(car, emptyList()), TODAY)

        assertThat(items.map { it.type }).containsExactly(
            TrackedItemType.INSURANCE,
            TrackedItemType.KASKO,
            TrackedItemType.VEHICLE_INSPECTION,
            TrackedItemType.MTV,
            TrackedItemType.OIL_CHANGE,
        )
    }

    @Test
    fun kaskoIsHiddenWithoutAnEndDateAndMtvWhenOffOrWithoutADate() {
        listOf(
            fiat().copy(kaskoEndDate = null, isMtvEnabled = false),
            fiat().copy(kaskoEndDate = null, mtvNextDueDate = null),
        ).forEach { car ->
            assertThat(trackedItems(withKm(car, fiatEntries()), TODAY).map { it.type }.toSet(), name = "$car")
                .isEqualTo(setOf(TrackedItemType.INSURANCE, TrackedItemType.VEHICLE_INSPECTION, TrackedItemType.OIL_CHANGE))
        }
    }

    @Test
    fun mtvItemKnowsWhichHalfIsDue() {
        val january = trackedItems(withKm(fiat(), fiatEntries()), TODAY).first { it.type == TrackedItemType.MTV }
        val july = trackedItems(withKm(fiat().copy(mtvNextDueDate = LocalDate(2027, 7, 31)), fiatEntries()), TODAY)
            .first { it.type == TrackedItemType.MTV }

        assertThat((january as DatedItem).isJanuaryMtv).isTrue()
        assertThat((july as DatedItem).isJanuaryMtv).isFalse()
    }

    @Test
    fun mostUrgentIsTheFirstItem() {
        val car = fiat().copy(nextInspectionDate = day(-5))

        val item = mostUrgentItem(withKm(car, fiatEntries()), TODAY)

        assertThat(item).isInstanceOf<DatedItem>()
        assertThat(item.type).isEqualTo(TrackedItemType.VEHICLE_INSPECTION)
        assertThat(item.daysLeft).isEqualTo(-5)
    }

    @Test
    fun kmIsStaleOnlyAfterMoreThan14Days() {
        assertThat(isKmStale(day(-14), TODAY)).isFalse()
        assertThat(isKmStale(day(-15), TODAY)).isTrue()
        assertThat(isKmStale(day(0), TODAY)).isFalse()
        assertThat(isKmStale(day(3), TODAY)).isFalse()
    }
}
