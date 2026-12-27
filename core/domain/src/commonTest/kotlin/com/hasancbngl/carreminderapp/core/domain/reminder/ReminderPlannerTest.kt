package com.hasancbngl.carreminderapp.core.domain.reminder

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.hasancbngl.carreminderapp.core.domain.car.Car
import com.hasancbngl.carreminderapp.core.domain.car.CarWithKm
import com.hasancbngl.carreminderapp.core.domain.car.InspectionInterval
import com.hasancbngl.carreminderapp.core.domain.km.KmEntry
import com.hasancbngl.carreminderapp.core.domain.tracking.TrackedItemType
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.toInstant
import kotlin.test.Test

class ReminderPlannerTest {

    private val zone = TimeZone.of("Europe/Istanbul")
    private val ten = LocalTime(10, 0)
    private val today = LocalDate(2026, 12, 21)
    private fun at(date: LocalDate, time: LocalTime = ten) = date.atTime(time).toInstant(zone)
    private val morning = at(today, LocalTime(9, 0))

    /** Only insurance in range: everything else far away, oil time limit off, no average. */
    private fun car(
        id: Long = 1,
        insurance: LocalDate = LocalDate(2027, 1, 20),
        lastOilKm: Int = 80_000,
        interval: Int = 10_000,
    ) = Car(
        id = id, plate = "34 ABC 123", name = "Fiat Egea",
        insuranceEndDate = insurance, kaskoEndDate = null,
        nextInspectionDate = LocalDate(2030, 1, 1), inspectionInterval = InspectionInterval.TWO_YEARS,
        oilChangeIntervalKm = interval, oilChangeTimeLimitMonths = null,
        lastOilChangeKm = lastOilKm, lastOilChangeDate = LocalDate(2026, 9, 1),
        isMtvEnabled = false,
    )

    private fun km(km: Int, date: LocalDate = today) = KmEntry(carId = 1, km = km, date = date)

    private fun plan(
        vararg cars: CarWithKm,
        now: kotlin.time.Instant = morning,
        sent: Map<String, kotlin.time.Instant> = emptyMap(),
        time: LocalTime = ten,
    ) = planReminders(cars.toList(), time, now, zone, sent)

    private fun dueReminders(plan: ReminderPlan) = plan.reminders.mapNotNull { it.content as? ReminderContent.ItemDue }

    @Test
    fun anItemGetsRemindersAt14_7And3DaysBeforeAtTheChosenTime() {
        val result = plan(CarWithKm(car(), listOf(km(85_000))))

        val insurance = result.reminders.filter { (it.content as? ReminderContent.ItemDue)?.type == TrackedItemType.INSURANCE }
        assertThat(insurance.map { it.fireAt }).containsExactly(
            at(LocalDate(2027, 1, 6)), at(LocalDate(2027, 1, 13)), at(LocalDate(2027, 1, 17)),
        )
        assertThat(insurance.map { (it.content as ReminderContent.ItemDue).daysBefore }).containsExactly(14, 7, 3)
    }

    @Test
    fun reminderTimesThatHavePassedAreSkippedIncludingEarlierToday() {
        // Due in 7 days: the 14-day one is gone; the 7-day one is today at 10:00.
        val due = LocalDate(2026, 12, 28)

        val before = dueReminders(plan(CarWithKm(car(insurance = due), listOf(km(85_000))), now = at(today, LocalTime(9, 59))))
        val after = dueReminders(plan(CarWithKm(car(insurance = due), listOf(km(85_000))), now = at(today, LocalTime(10, 0))))

        assertThat(before.filter { it.type == TrackedItemType.INSURANCE }.map { it.daysBefore }).containsExactly(7, 3)
        assertThat(after.filter { it.type == TrackedItemType.INSURANCE }.map { it.daysBefore }).containsExactly(3)
    }

    @Test
    fun overdueItemsGetNoReminders() {
        val result = dueReminders(plan(CarWithKm(car(insurance = LocalDate(2026, 12, 1)), listOf(km(85_000)))))

        assertThat(result.none { it.type == TrackedItemType.INSURANCE }).isTrue()
    }

    @Test
    fun theNotificationTimeSettingMovesEveryReminder() {
        val result = plan(CarWithKm(car(), listOf(km(85_000))), time = LocalTime(7, 30))

        assertThat(result.reminders.first { it.content is ReminderContent.ItemDue }.fireAt).isEqualTo(at(LocalDate(2027, 1, 6), LocalTime(7, 30)))
    }

    @Test
    fun remindersAreNearestFirstAcrossCarsAndKeysAreStable() {
        val a = CarWithKm(car(id = 1, insurance = LocalDate(2027, 3, 1)), listOf(km(85_000)))
        val b = CarWithKm(car(id = 2, insurance = LocalDate(2027, 1, 20)), listOf(km(85_000).copy(carId = 2)))

        val first = plan(a, b).reminders
        val second = plan(a, b).reminders

        assertThat(first.map { it.fireAt }).isEqualTo(first.map { it.fireAt }.sorted())
        assertThat(first.map { it.key }).isEqualTo(second.map { it.key })
        assertThat(first.map { it.key }.toSet().size).isEqualTo(first.size)
    }

    @Test
    fun mtvRemindersSayWhichHalfIsDue() {
        val withMtv = car().copy(isMtvEnabled = true, mtvNextDueDate = LocalDate(2027, 1, 31))

        val mtv = dueReminders(plan(CarWithKm(withMtv, listOf(km(85_000))))).filter { it.type == TrackedItemType.MTV }

        assertThat(mtv.map { it.isJanuaryMtv }.toSet()).isEqualTo(setOf(true))
        assertThat(mtv.map { it.dueDate }.toSet()).isEqualTo(setOf(LocalDate(2027, 1, 31)))
    }

    @Test
    fun theOilAlertFiresAtTheNextNotificationTimeOnceThe90PercentKmIsReached() {
        val result = plan(CarWithKm(car(), listOf(km(89_000))))

        val oil = result.reminders.single { it.content is ReminderContent.OilKm }
        assertThat(oil.fireAt).isEqualTo(at(today))
        assertThat(result.newlySentOilAlerts).isEqualTo(mapOf(oilAlertKey(1, 80_000) to at(today)))
    }

    @Test
    fun afterTodaysNotificationTimeTheImmediateOilAlertWaitsForTomorrow() {
        val result = plan(CarWithKm(car(), listOf(km(89_000))), now = at(today, LocalTime(18, 0)))

        assertThat(result.reminders.single { it.content is ReminderContent.OilKm }.fireAt).isEqualTo(at(LocalDate(2026, 12, 22)))
    }

    @Test
    fun anOilAlertThatAlreadyFiredIsNotSentAgainButANewCycleIs() {
        val sent = mapOf(oilAlertKey(1, 80_000) to at(LocalDate(2026, 12, 20)))

        val sameCycle = plan(CarWithKm(car(), listOf(km(89_000))), sent = sent)
        val newCycle = plan(CarWithKm(car(lastOilKm = 79_000), listOf(km(88_500))), sent = sent)

        assertThat(sameCycle.reminders.none { it.content is ReminderContent.OilKm }).isTrue()
        assertThat(sameCycle.newlySentOilAlerts).isEmpty()
        assertThat(newCycle.newlySentOilAlerts.keys).isEqualTo(setOf(oilAlertKey(1, 79_000)))
    }

    @Test
    fun aRememberedOilAlertStillToComeStaysAtItsTimeAcrossReschedules() {
        val sent = mapOf(oilAlertKey(1, 80_000) to at(today))

        val result = plan(CarWithKm(car(), listOf(km(89_500))), sent = sent)

        assertThat(result.reminders.single { it.content is ReminderContent.OilKm }.fireAt).isEqualTo(at(today))
        assertThat(result.newlySentOilAlerts).isEmpty()
    }

    @Test
    fun theOilAlertIsProjectedFromTheAverageWhenStillBelow90Percent() {
        // 100 km/day, 8,500 used -> 500 km to 9,000 -> 5 days.
        val entries = listOf(km(88_500), km(87_500, LocalDate(2026, 12, 11)))

        val result = plan(CarWithKm(car(), entries))

        val oil = result.reminders.single { it.content is ReminderContent.OilKm }
        assertThat(oil.fireAt).isEqualTo(at(LocalDate(2026, 12, 26)))
        assertThat((oil.content as ReminderContent.OilKm).kmUsed).isEqualTo(9_000)
        assertThat(result.newlySentOilAlerts).isEmpty()
    }

    @Test
    fun noOilAlertWithoutAnAverageBelow90PercentOrOncePastTheLimit() {
        assertThat(plan(CarWithKm(car(), listOf(km(85_000)))).reminders.none { it.content is ReminderContent.OilKm }).isTrue()
        assertThat(plan(CarWithKm(car(), listOf(km(90_000)))).reminders.none { it.content is ReminderContent.OilKm }).isTrue()
    }

    @Test
    fun theOilDueDateGetsItemRemindersUnlessTheKmLimitIsReached() {
        val timeLimited = car().copy(oilChangeTimeLimitMonths = 4) // due 1 Jan 2027

        val result = dueReminders(plan(CarWithKm(timeLimited, listOf(km(85_000)))))

        assertThat(result.filter { it.type == TrackedItemType.OIL_CHANGE }.map { it.daysBefore }).containsExactly(7, 3)
        assertThat(dueReminders(plan(CarWithKm(timeLimited, listOf(km(91_000))))).none { it.type == TrackedItemType.OIL_CHANGE }).isTrue()
    }

    @Test
    fun oneKmPromptFor14DaysAfterTheOldestLastEntryAndForOneCarItKnowsTheCar() {
        val fresh = CarWithKm(car(id = 1), listOf(km(85_000, LocalDate(2026, 12, 15))))
        val older = CarWithKm(car(id = 2), listOf(km(85_000, LocalDate(2026, 12, 10)).copy(carId = 2)))

        val two = plan(fresh, older).reminders.filter { it.content is ReminderContent.KmPrompt }
        val one = plan(fresh).reminders.single { it.content is ReminderContent.KmPrompt }

        assertThat(two.single().fireAt).isEqualTo(at(LocalDate(2026, 12, 24)))
        assertThat((two.single().content as ReminderContent.KmPrompt).carId).isNull()
        assertThat((one.content as ReminderContent.KmPrompt).carId).isEqualTo(1L)
    }

    @Test
    fun aKmPromptThatIsOverdueMovesToTheNext14DayStep() {
        val stale = CarWithKm(car(), listOf(km(85_000, LocalDate(2026, 12, 1)))) // +14 = 15 Dec, passed

        val prompt = plan(stale).reminders.single { it.content is ReminderContent.KmPrompt }

        assertThat(prompt.fireAt).isEqualTo(at(LocalDate(2026, 12, 29)))
    }

    @Test
    fun aKmPromptDueTodayStillFiresIfItsTimeHasNotPassed() {
        val due = CarWithKm(car(), listOf(km(85_000, LocalDate(2026, 12, 7))))

        assertThat(plan(due).reminders.single { it.content is ReminderContent.KmPrompt }.fireAt).isEqualTo(at(today))
        assertThat(plan(due, now = at(today, LocalTime(11, 0))).reminders.single { it.content is ReminderContent.KmPrompt }.fireAt)
            .isEqualTo(at(LocalDate(2027, 1, 4)))
    }

    @Test
    fun noCarsMeanNoReminders() {
        val result = plan()

        assertThat(result.reminders).isEmpty()
        assertThat(result.newlySentOilAlerts).isEmpty()
    }

    @Test
    fun aCarWithoutKmEntriesHasNoKmPrompt() {
        assertThat(plan(CarWithKm(car(), emptyList())).reminders.firstOrNull { it.content is ReminderContent.KmPrompt }).isNull()
        assertThat(plan(CarWithKm(car(), emptyList())).reminders.firstOrNull()).isNotNull()
    }
}
