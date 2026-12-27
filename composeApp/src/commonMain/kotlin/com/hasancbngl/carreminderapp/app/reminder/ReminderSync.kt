package com.hasancbngl.carreminderapp.app.reminder

import co.touchlab.kermit.Logger
import com.hasancbngl.carreminderapp.app.locale.applyAppLanguage
import com.hasancbngl.carreminderapp.core.domain.car.CarRepository
import com.hasancbngl.carreminderapp.core.domain.car.CarWithKm
import com.hasancbngl.carreminderapp.core.domain.reminder.LocalNotification
import com.hasancbngl.carreminderapp.core.domain.reminder.PlannedReminder
import com.hasancbngl.carreminderapp.core.domain.reminder.ReminderScheduler
import com.hasancbngl.carreminderapp.core.domain.reminder.ReminderStateLocalDataSource
import com.hasancbngl.carreminderapp.core.domain.reminder.planReminders
import com.hasancbngl.carreminderapp.core.domain.settings.AppLanguage
import com.hasancbngl.carreminderapp.core.domain.settings.AppSettings
import com.hasancbngl.carreminderapp.core.domain.settings.SettingsLocalDataSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.TimeZone
import kotlin.time.Clock
import kotlin.time.Instant

/**
 * Keeps the scheduled notifications in line with the data: every change to a car, a km entry,
 * a mark-done, the notification time or the language replans and reschedules everything.
 */
class ReminderSync(
    private val carRepository: CarRepository,
    private val settings: SettingsLocalDataSource,
    private val reminderState: ReminderStateLocalDataSource,
    private val scheduler: ReminderScheduler,
    private val clock: Clock,
    private val timeZone: () -> TimeZone,
    private val appScope: CoroutineScope,
    private val applyLanguage: (AppLanguage) -> Unit = ::applyAppLanguage,
    private val wording: suspend (PlannedReminder) -> LocalNotification = { it.toNotification() },
) {
    private val mutex = Mutex()
    private var job: Job? = null

    /** Starts following the data. Safe to call more than once. */
    @OptIn(FlowPreview::class)
    fun start() {
        if (job != null) return
        job = appScope.launch {
            combine(carRepository.observeCars(), settings.observeSettings(), reminderState.observeSentOilAlerts(), ::Triple)
                .debounce(DEBOUNCE_MS)
                .collectLatest { (cars, appSettings, sent) -> sync(cars, appSettings, sent) }
        }
    }

    /** One reschedule from the stored data (after a reboot or a time zone change). */
    suspend fun syncNow() {
        sync(carRepository.observeCars().first(), settings.observeSettings().first(), reminderState.observeSentOilAlerts().first())
    }

    private suspend fun sync(cars: List<CarWithKm>, appSettings: AppSettings, sent: Map<String, Instant>) = mutex.withLock {
        try {
            applyLanguage(appSettings.language)
            val plan = planReminders(cars, appSettings.notificationTime, clock.now(), timeZone(), sent)
            scheduler.replaceAll(plan.reminders.map { wording(it) })
            reminderState.addSentOilAlerts(plan.newlySentOilAlerts)
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            Logger.e(e) { "Rescheduling reminders failed" }
        }
    }

    private companion object {
        const val DEBOUNCE_MS = 500L
    }
}
