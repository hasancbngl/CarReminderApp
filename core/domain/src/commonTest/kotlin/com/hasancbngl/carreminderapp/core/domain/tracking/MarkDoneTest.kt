package com.hasancbngl.carreminderapp.core.domain.tracking

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.hasancbngl.carreminderapp.core.domain.car.InspectionInterval
import com.hasancbngl.carreminderapp.core.domain.history.HistoryType
import kotlinx.datetime.LocalDate
import kotlin.test.Test

class MarkDoneTest {

    @Test
    fun insuranceAndKaskoMoveForwardOneYearFromTheDueDateNotTheDoneDate() {
        val car = fiat().markedDone(TrackedItemType.INSURANCE, doneDate = TODAY, km = null)
            .markedDone(TrackedItemType.KASKO, doneDate = TODAY, km = null)

        assertThat(car.insuranceEndDate).isEqualTo(LocalDate(2028, 3, 14))
        assertThat(car.kaskoEndDate).isEqualTo(LocalDate(2028, 5, 2))
    }

    @Test
    fun leapDayMovesToThe28thOfFebruary() {
        val car = fiat().copy(insuranceEndDate = LocalDate(2028, 2, 29))

        assertThat(car.markedDone(TrackedItemType.INSURANCE, TODAY, null).insuranceEndDate)
            .isEqualTo(LocalDate(2029, 2, 28))
    }

    @Test
    fun inspectionIsTheDoneDatePlusTheInterval() {
        val twoYears = fiat().markedDone(TrackedItemType.VEHICLE_INSPECTION, LocalDate(2026, 12, 1), null)
        val oneYear = fiat().copy(inspectionInterval = InspectionInterval.ONE_YEAR)
            .markedDone(TrackedItemType.VEHICLE_INSPECTION, LocalDate(2026, 12, 1), null)

        assertThat(twoYears.nextInspectionDate).isEqualTo(LocalDate(2028, 12, 1))
        assertThat(oneYear.nextInspectionDate).isEqualTo(LocalDate(2027, 12, 1))
    }

    @Test
    fun mtvMovesToTheOtherHalf() {
        val paidJanuary = fiat().markedDone(TrackedItemType.MTV, TODAY, null)
        val paidJuly = paidJanuary.markedDone(TrackedItemType.MTV, TODAY, null)

        assertThat(paidJanuary.mtvNextDueDate).isEqualTo(LocalDate(2027, 7, 31))
        assertThat(paidJuly.mtvNextDueDate).isEqualTo(LocalDate(2028, 1, 31))
    }

    @Test
    fun oilResetsKmAndDateToTheEnteredValues() {
        val car = fiat().markedDone(TrackedItemType.OIL_CHANGE, TODAY, km = 93_500)

        assertThat(car.lastOilChangeKm).isEqualTo(93_500)
        assertThat(car.lastOilChangeDate).isEqualTo(TODAY)
        assertThat(car.insuranceEndDate).isEqualTo(fiat().insuranceEndDate)
    }

    @Test
    fun itemsTheCarDoesNotHaveLeaveItUnchanged() {
        val noKasko = fiat().copy(kaskoEndDate = null)
        val mtvOff = fiat().copy(isMtvEnabled = false)

        assertThat(noKasko.markedDone(TrackedItemType.KASKO, TODAY, null).kaskoEndDate).isNull()
        assertThat(mtvOff.markedDone(TrackedItemType.MTV, TODAY, null)).isEqualTo(mtvOff)
        assertThat(fiat().markedDone(TrackedItemType.OIL_CHANGE, TODAY, km = null)).isEqualTo(fiat())
    }

    @Test
    fun historyTypeFollowsTheItemAndTheDueMtvHalf() {
        assertThat(historyTypeFor(TrackedItemType.MTV, fiat())).isEqualTo(HistoryType.MTV_JANUARY)
        assertThat(historyTypeFor(TrackedItemType.MTV, fiat().copy(mtvNextDueDate = LocalDate(2027, 7, 31))))
            .isEqualTo(HistoryType.MTV_JULY)
        mapOf(
            TrackedItemType.INSURANCE to HistoryType.INSURANCE,
            TrackedItemType.KASKO to HistoryType.KASKO,
            TrackedItemType.VEHICLE_INSPECTION to HistoryType.VEHICLE_INSPECTION,
            TrackedItemType.OIL_CHANGE to HistoryType.OIL_CHANGE,
        ).forEach { (item, history) -> assertThat(historyTypeFor(item, fiat()), name = "$item").isEqualTo(history) }
    }
}
