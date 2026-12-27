package com.hasancbngl.carreminderapp.app

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isTrue
import com.hasancbngl.carreminderapp.app.reminder.ReminderSync
import com.hasancbngl.carreminderapp.core.domain.car.Car
import com.hasancbngl.carreminderapp.core.domain.car.InspectionInterval
import com.hasancbngl.carreminderapp.core.domain.km.KmEntry
import com.hasancbngl.carreminderapp.core.domain.reminder.LocalNotification
import com.hasancbngl.carreminderapp.core.domain.reminder.ReminderScheduler
import com.hasancbngl.carreminderapp.core.domain.reminder.ReminderStateLocalDataSource
import com.hasancbngl.carreminderapp.core.domain.settings.AppLanguage
import com.hasancbngl.carreminderapp.core.domain.settings.AppSettings
import com.hasancbngl.carreminderapp.core.testing.FakeCarRepository
import com.hasancbngl.carreminderapp.core.testing.FakeSettings
import com.hasancbngl.carreminderapp.core.testing.FixedClock
import com.hasancbngl.carreminderapp.core.testing.PROTOTYPE_TODAY
import com.hasancbngl.carreminderapp.core.testing.TEST_TIME_ZONE
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.time.Instant

private class RecordingScheduler : ReminderScheduler {
    val calls = mutableListOf<List<LocalNotification>>()
    override suspend fun replaceAll(notifications: List<LocalNotification>) {
        calls += notifications
    }
}

private class MemoryReminderState : ReminderStateLocalDataSource {
    val sent = MutableStateFlow<Map<String, Instant>>(emptyMap())
    override fun observeSentOilAlerts(): Flow<Map<String, Instant>> = sent
    override suspend fun addSentOilAlerts(alerts: Map<String, Instant>) = sent.update { it + alerts }
}

class ReminderSyncTest {

    private val repository = FakeCarRepository()
    private val settings = FakeSettings(AppSettings(language = AppLanguage.ENGLISH, notificationPermissionAsked = true))
    private val state = MemoryReminderState()
    private val scheduler = RecordingScheduler()

    private val car = Car(
        id = 1, plate = "34 ABC 123", name = "Fiat Egea",
        insuranceEndDate = LocalDate(2027, 1, 20), kaskoEndDate = null,
        nextInspectionDate = LocalDate(2030, 1, 1), inspectionInterval = InspectionInterval.TWO_YEARS,
        oilChangeIntervalKm = 10_000, oilChangeTimeLimitMonths = null, lastOilChangeKm = 80_000,
        lastOilChangeDate = LocalDate(2026, 9, 1), isMtvEnabled = false,
    )

    private val languages = mutableListOf<AppLanguage>()

    /** Resource-free wording, so the sync logic runs on the Android host too (see ReminderTextsTest). */
    private fun TestScope.sync() = ReminderSync(
        repository, settings, state, scheduler,
        FixedClock.at(PROTOTYPE_TODAY, LocalTime(9, 0)), { TEST_TIME_ZONE }, backgroundScope,
        applyLanguage = { languages += it },
        wording = { LocalNotification(it.key, it.fireAt, it.content.toString(), "", "", emptyList()) },
    )

    @Test
    fun startingSchedulesEverythingNearestFirstInTheAppLanguage() = runTest {
        repository.put(car, KmEntry(carId = 1, km = 85_000, date = PROTOTYPE_TODAY))
        sync().start()
        advanceTimeBy(1_000)
        runCurrent()

        val scheduled = scheduler.calls.last()
        assertThat(scheduled.map { it.fireAt }).isEqualTo(scheduled.map { it.fireAt }.sorted())
        assertThat(scheduled.any { it.key.startsWith("due-1-INSURANCE") }).isTrue()
        assertThat(scheduled.any { it.key == "km-prompt" }).isTrue()
        assertThat(languages.last()).isEqualTo(AppLanguage.ENGLISH)
    }

    @Test
    fun aChangeReschedulesAndBurstsAreDebounced() = runTest {
        repository.put(car, KmEntry(carId = 1, km = 85_000, date = PROTOTYPE_TODAY))
        sync().start()
        advanceTimeBy(1_000)
        runCurrent()
        val before = scheduler.calls.size

        repository.saveKm(1, 85_100, PROTOTYPE_TODAY)
        repository.saveKm(1, 85_200, PROTOTYPE_TODAY)
        settings.setNotificationTime(LocalTime(8, 0))
        advanceTimeBy(1_000)
        runCurrent()

        assertThat(scheduler.calls.size).isEqualTo(before + 1)
    }

    @Test
    fun anImmediateOilAlertIsRememberedAndKeptAcrossTheResync() = runTest {
        repository.put(car, KmEntry(carId = 1, km = 89_000, date = PROTOTYPE_TODAY))
        sync().start()
        advanceTimeBy(2_000)
        runCurrent()

        assertThat(state.sent.value.keys.toList()).containsExactly("oil-1-80000")
        // Saving the sent alert triggers another sync; the alert must still be scheduled.
        assertThat(scheduler.calls.size).isEqualTo(2)
        assertThat(scheduler.calls.last().count { it.key == "oil-1-80000" }).isEqualTo(1)
    }

    @Test
    fun noCarsSchedulesNothing() = runTest {
        sync().syncNow()

        assertThat(scheduler.calls.single()).isEmpty()
        assertThat(state.sent.value.isEmpty()).isTrue()
    }
}
