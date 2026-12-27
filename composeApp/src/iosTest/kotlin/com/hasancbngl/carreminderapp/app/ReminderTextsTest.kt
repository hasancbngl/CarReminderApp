package com.hasancbngl.carreminderapp.app

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import com.hasancbngl.carreminderapp.app.locale.applyAppLanguage
import com.hasancbngl.carreminderapp.app.reminder.toNotification
import com.hasancbngl.carreminderapp.core.domain.reminder.PlannedReminder
import com.hasancbngl.carreminderapp.core.domain.reminder.ReminderContent
import com.hasancbngl.carreminderapp.core.domain.settings.AppLanguage
import com.hasancbngl.carreminderapp.core.domain.tracking.TrackedItemType
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.time.Instant

/** Reads the real string resources, which only the iOS test run can do. */
class ReminderTextsTest {

    private fun reminder(content: ReminderContent) = PlannedReminder("k", Instant.fromEpochMilliseconds(0), content)

    private val insurance = ReminderContent.ItemDue(1, "34 ABC 123", "Fiat Egea", TrackedItemType.INSURANCE, false, LocalDate(2027, 3, 14), 7)

    @AfterTest
    fun tearDown() = applyAppLanguage(AppLanguage.DEVICE)

    @Test
    fun itemRemindersFollowTheDesignedCopy() = runTest {
        applyAppLanguage(AppLanguage.ENGLISH)

        val notification = reminder(insurance).toNotification()

        assertThat(notification.title).isEqualTo("Insurance due in 7 days")
        assertThat(notification.body).isEqualTo("34 ABC 123 · Fiat Egea ends on 14 Mar 2027.")
        assertThat(notification.actions.map { it.title }).containsExactly("Mark done", "Open")
        assertThat(notification.actions.map { it.deepLink }).containsExactly("carreminder://car/1/mark/INSURANCE", "carreminder://car/1")
    }

    @Test
    fun mtvSaysTheHalfAndOtherItemsAreDueRatherThanEnding() = runTest {
        applyAppLanguage(AppLanguage.ENGLISH)

        val mtv = reminder(insurance.copy(type = TrackedItemType.MTV, isJanuaryMtv = true, daysBefore = 1)).toNotification()

        assertThat(mtv.title).isEqualTo("MTV (January) due in 1 day")
        assertThat(mtv.body).isEqualTo("34 ABC 123 · Fiat Egea is due on 14 Mar 2027.")
        assertThat(mtv.actions.first().title).isEqualTo("Mark paid")
    }

    @Test
    fun oilAlertAndKmPrompt() = runTest {
        applyAppLanguage(AppLanguage.ENGLISH)

        val oil = reminder(ReminderContent.OilKm(1, "34 ABC 123", 9_000, 10_000)).toNotification()
        val prompt = reminder(ReminderContent.KmPrompt(carId = null)).toNotification()
        val onePrompt = reminder(ReminderContent.KmPrompt(carId = 4)).toNotification()

        assertThat(oil.body).isEqualTo("34 ABC 123 is at 9,000 / 10,000 km since its last oil change.")
        assertThat(prompt.title).isEqualTo("What’s your km now?")
        assertThat(prompt.deepLink).isEqualTo("carreminder://cars")
        assertThat(prompt.actions).isEmpty()
        assertThat(onePrompt.actions.single().deepLink).isEqualTo("carreminder://car/4/km")
    }

    @Test
    fun turkishUsesTurkishCopyDatesAndNumbers() = runTest {
        applyAppLanguage(AppLanguage.TURKISH)

        val notification = reminder(insurance).toNotification()
        val oil = reminder(ReminderContent.OilKm(1, "34 ABC 123", 9_000, 10_000)).toNotification()

        assertThat(notification.title).isEqualTo("Sigorta için 7 gün kaldı")
        assertThat(notification.body).isEqualTo("34 ABC 123 · Fiat Egea, 14 Mar 2027 tarihinde bitiyor.")
        assertThat(oil.body).isEqualTo("34 ABC 123 son yağ değişiminden beri 9.000 / 10.000 km’de.")
    }
}
