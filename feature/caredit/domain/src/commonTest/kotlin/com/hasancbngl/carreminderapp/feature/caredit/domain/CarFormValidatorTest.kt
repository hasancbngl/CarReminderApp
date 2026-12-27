package com.hasancbngl.carreminderapp.feature.caredit.domain

import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.hasancbngl.carreminderapp.core.domain.car.InspectionInterval
import kotlinx.datetime.LocalDate
import kotlin.test.Test

class CarFormValidatorTest {

    private val today = LocalDate(2026, 12, 21)

    private val valid = CarFormInput(
        plate = "34 ABC 123",
        name = "Fiat Egea 2021",
        insuranceEndDate = LocalDate(2027, 3, 14),
        hasKasko = true,
        kaskoEndDate = LocalDate(2027, 5, 2),
        nextInspectionDate = LocalDate(2027, 8, 20),
        inspectionInterval = InspectionInterval.TWO_YEARS,
        oilIntervalKm = 10_000,
        oilMonths = 12,
        lastOilChangeKm = 84_000,
        lastOilChangeDate = LocalDate(2026, 9, 1),
        currentKm = 89_400,
        isMtvEnabled = true,
    )

    private fun errors(input: CarFormInput, taken: Set<String> = emptySet(), latestKm: Int? = null) =
        validateCarForm(input, today, taken, latestKm)

    @Test
    fun theDesignSampleIsValid() {
        assertThat(errors(valid)).isEmpty()
    }

    @Test
    fun thePrototypesValidationErrorScenarioFlagsEveryEmptyRequiredField() {
        val blank = CarFormInput("34 AB", "", null, true, null, null, InspectionInterval.TWO_YEARS, 10_000, 12, 84_000, today, 80_000, true)

        assertThat(errors(blank)).isEqualTo(
            mapOf(
                CarFormField.PLATE to CarFormError.PlateFormat,
                CarFormField.NAME to CarFormError.NameEmpty,
                CarFormField.INSURANCE_END to CarFormError.InsuranceMissing,
                CarFormField.KASKO_END to CarFormError.KaskoMissing,
                CarFormField.INSPECTION_NEXT to CarFormError.InspectionMissing,
                CarFormField.CURRENT_KM to CarFormError.CurrentKmBelowOilChange,
            ),
        )
    }

    @Test
    fun platesAreNormalizedBeforeTheFormatCheck() {
        listOf("34abc123", " 34 abc 123 ", "06 iğş 07", "81 Z 12", "01 ABC 12345").forEach { plate ->
            assertThat(errors(valid.copy(plate = plate))[CarFormField.PLATE], name = plate).isNull()
        }
    }

    @Test
    fun malformedPlatesAreRejected() {
        listOf("00 ABC 123", "82 ABC 123", "34 ABCD 123", "34 ABC 1", "34 ABC 123456", "34 Q🚗 12", "34-ABC-123", "ABC").forEach { plate ->
            assertThat(errors(valid.copy(plate = plate))[CarFormField.PLATE], name = plate).isEqualTo(CarFormError.PlateFormat)
        }
    }

    @Test
    fun emptyOrWhitespacePlateAndNameAreEmptyErrors() {
        listOf("", "   ", "\t\n").forEach { blank ->
            val result = errors(valid.copy(plate = blank, name = blank))
            assertThat(result[CarFormField.PLATE], name = "plate \"$blank\"").isEqualTo(CarFormError.PlateEmpty)
            assertThat(result[CarFormField.NAME], name = "name \"$blank\"").isEqualTo(CarFormError.NameEmpty)
        }
    }

    @Test
    fun aPlateTypedDifferentlyFromAnExistingCarIsTaken() {
        assertThat(errors(valid.copy(plate = "34abc123"), taken = setOf("34 ABC 123"))[CarFormField.PLATE])
            .isEqualTo(CarFormError.PlateTaken)
    }

    @Test
    fun kaskoDateIsOnlyRequiredWithKaskoOn() {
        assertThat(errors(valid.copy(hasKasko = false, kaskoEndDate = null))).isEmpty()
    }

    @Test
    fun intervalBoundaries() {
        mapOf(
            null to CarFormError.IntervalMissing,
            999 to CarFormError.IntervalOutOfRange,
            1_000 to null,
            50_000 to null,
            50_001 to CarFormError.IntervalOutOfRange,
            0 to CarFormError.IntervalOutOfRange,
        ).forEach { (km, error) ->
            assertThat(errors(valid.copy(oilIntervalKm = km))[CarFormField.OIL_INTERVAL], name = "$km").isEqualTo(error)
        }
    }

    @Test
    fun monthsAreOptionalButWithin1To36() {
        mapOf(null to null, 0 to CarFormError.MonthsOutOfRange, 1 to null, 36 to null, 37 to CarFormError.MonthsOutOfRange)
            .forEach { (months, error) ->
                assertThat(errors(valid.copy(oilMonths = months))[CarFormField.OIL_MONTHS], name = "$months").isEqualTo(error)
            }
    }

    @Test
    fun lastOilChangeDateTodayIsFineTomorrowIsInTheFuture() {
        assertThat(errors(valid.copy(lastOilChangeDate = today, currentKm = 84_000))).isEmpty()
        assertThat(errors(valid.copy(lastOilChangeDate = LocalDate(2026, 12, 22)))[CarFormField.OIL_LAST_DATE])
            .isEqualTo(CarFormError.OilDateInFuture)
        assertThat(errors(valid.copy(lastOilChangeDate = null))[CarFormField.OIL_LAST_DATE])
            .isEqualTo(CarFormError.OilDateMissing)
    }

    @Test
    fun currentKmEqualToTheLimitsIsAllowedOneBelowIsNot() {
        assertThat(errors(valid.copy(currentKm = 84_000))).isEmpty()
        assertThat(errors(valid.copy(currentKm = 83_999))[CarFormField.CURRENT_KM]).isEqualTo(CarFormError.CurrentKmBelowOilChange)
        assertThat(errors(valid, latestKm = 89_400)).isEmpty()
        assertThat(errors(valid, latestKm = 89_401)[CarFormField.CURRENT_KM]).isEqualTo(CarFormError.CurrentKmBelowLastEntry(89_401))
    }

    @Test
    fun missingKmFieldsAreReportedAndTheBelowCheckWaitsForBoth() {
        val result = errors(valid.copy(lastOilChangeKm = null, currentKm = null))

        assertThat(result[CarFormField.OIL_LAST_KM]).isEqualTo(CarFormError.OilKmMissing)
        assertThat(result[CarFormField.CURRENT_KM]).isEqualTo(CarFormError.CurrentKmMissing)
        assertThat(errors(valid.copy(lastOilChangeKm = null, currentKm = 1))[CarFormField.CURRENT_KM]).isNull()
    }

    @Test
    fun toCarTrimsTheNameNormalizesThePlateAndDropsKaskoWhenOff() {
        val car = valid.copy(plate = "34abc123", name = "  Fiat 🚗  ", hasKasko = false).toCar(existing = null)

        assertThat(car.plate).isEqualTo("34 ABC 123")
        assertThat(car.name).isEqualTo("Fiat 🚗")
        assertThat(car.kaskoEndDate).isNull()
        assertThat(car.id).isEqualTo(0L)
    }

    @Test
    fun toCarKeepsTheEditedCarsIdAndMtvDate() {
        val existing = valid.toCar(null).copy(id = 7, mtvNextDueDate = LocalDate(2027, 7, 31))

        val car = valid.copy(name = "Renamed").toCar(existing)

        assertThat(car.id).isEqualTo(7L)
        assertThat(car.mtvNextDueDate).isEqualTo(LocalDate(2027, 7, 31))
    }
}
