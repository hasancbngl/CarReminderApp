package com.hasancbngl.carreminderapp.feature.cardetail.domain

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.hasancbngl.carreminderapp.core.domain.car.Car
import com.hasancbngl.carreminderapp.core.domain.car.InspectionInterval
import com.hasancbngl.carreminderapp.core.domain.history.HistoryType
import com.hasancbngl.carreminderapp.core.domain.tracking.TrackedItemType
import kotlinx.datetime.LocalDate
import kotlin.test.Test

class MarkDoneTest {

    private val today = LocalDate(2026, 12, 21)
    private val car = Car(
        id = 1,
        plate = "34 ABC 123",
        name = "Fiat Egea 2021",
        insuranceEndDate = LocalDate(2027, 3, 14),
        kaskoEndDate = LocalDate(2027, 5, 2),
        nextInspectionDate = LocalDate(2027, 8, 20),
        inspectionInterval = InspectionInterval.TWO_YEARS,
        oilChangeIntervalKm = 10_000,
        oilChangeTimeLimitMonths = 12,
        lastOilChangeKm = 84_000,
        lastOilChangeDate = LocalDate(2026, 9, 1),
        isMtvEnabled = true,
        mtvNextDueDate = LocalDate(2027, 1, 31),
    )

    @Test
    fun todayIsAValidDoneDateTomorrowIsNot() {
        assertThat(validateMarkDone(car, TrackedItemType.INSURANCE, today, null, today).isEmpty).isTrue()
        assertThat(validateMarkDone(car, TrackedItemType.INSURANCE, LocalDate(2026, 12, 22), null, today).date)
            .isEqualTo(MarkDoneError.DateInFuture)
    }

    @Test
    fun onlyOilNeedsAKmAtOrAboveTheLastOilChange() {
        assertThat(validateMarkDone(car, TrackedItemType.KASKO, today, null, today).km).isNull()
        assertThat(validateMarkDone(car, TrackedItemType.KASKO, today, 1, today).km).isNull()
        assertThat(validateMarkDone(car, TrackedItemType.OIL_CHANGE, today, null, today).km).isEqualTo(MarkDoneError.OilKmMissing)
        assertThat(validateMarkDone(car, TrackedItemType.OIL_CHANGE, today, 83_999, today).km)
            .isEqualTo(MarkDoneError.KmBelowLastOilChange(84_000))
        assertThat(validateMarkDone(car, TrackedItemType.OIL_CHANGE, today, 84_000, today).km).isNull()
    }

    @Test
    fun previewsMatchThePrototypeSheet() {
        assertThat(nextDuePreview(car, 93_400, TrackedItemType.INSURANCE, today, null)).isEqualTo(NextDue.OnDate(LocalDate(2028, 3, 14)))
        assertThat(nextDuePreview(car, 93_400, TrackedItemType.KASKO, today, null)).isEqualTo(NextDue.OnDate(LocalDate(2028, 5, 2)))
        assertThat(nextDuePreview(car, 93_400, TrackedItemType.VEHICLE_INSPECTION, today, null))
            .isEqualTo(NextDue.Inspection(LocalDate(2028, 12, 21), 2))
        assertThat(nextDuePreview(car, 93_400, TrackedItemType.MTV, today, null)).isEqualTo(NextDue.OnDate(LocalDate(2027, 7, 31)))
        assertThat(nextDuePreview(car, 93_400, TrackedItemType.OIL_CHANGE, today, null))
            .isEqualTo(NextDue.Oil(103_400, LocalDate(2027, 12, 21)))
    }

    @Test
    fun oilPreviewFollowsTheTypedKmAndHasNoDateWithoutATimeLimit() {
        val noLimit = car.copy(oilChangeTimeLimitMonths = null)

        assertThat(nextDuePreview(noLimit, 93_400, TrackedItemType.OIL_CHANGE, today, 94_000)).isEqualTo(NextDue.Oil(104_000, null))
        assertThat(nextDuePreview(car, Int.MAX_VALUE, TrackedItemType.OIL_CHANGE, today, null).let { (it as NextDue.Oil).km })
            .isEqualTo(Int.MAX_VALUE.toLong() + 10_000)
    }

    @Test
    fun markingOilDoneUsesTheCurrentKmWhenEmptyAndSavesItOnTheRecord() {
        val (updated, record) = markDone(car, 93_400, TrackedItemType.OIL_CHANGE, today, km = null, note = "  Shell  ")

        assertThat(updated.lastOilChangeKm).isEqualTo(93_400)
        assertThat(updated.lastOilChangeDate).isEqualTo(today)
        assertThat(record.type).isEqualTo(HistoryType.OIL_CHANGE)
        assertThat(record.km).isEqualTo(93_400)
        assertThat(record.note).isEqualTo("Shell")
    }

    @Test
    fun otherItemsKeepAnEmptyKmEmptyAndABlankNoteIsNotSaved() {
        val (updated, record) = markDone(car, 93_400, TrackedItemType.MTV, today, km = null, note = " \n ")

        assertThat(record.type).isEqualTo(HistoryType.MTV_JANUARY)
        assertThat(record.km).isNull()
        assertThat(record.note).isNull()
        assertThat(updated.mtvNextDueDate).isEqualTo(LocalDate(2027, 7, 31))
    }
}
