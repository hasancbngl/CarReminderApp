package com.hasancbngl.carreminderapp.app.reminder

import com.hasancbngl.carreminderapp.app.deeplink.DeepLink
import com.hasancbngl.carreminderapp.app.deeplink.toUri
import com.hasancbngl.carreminderapp.composeapp.generated.resources.Res
import com.hasancbngl.carreminderapp.composeapp.generated.resources.action_mark_done
import com.hasancbngl.carreminderapp.composeapp.generated.resources.action_mark_paid
import com.hasancbngl.carreminderapp.composeapp.generated.resources.action_open
import com.hasancbngl.carreminderapp.composeapp.generated.resources.action_update_km
import com.hasancbngl.carreminderapp.composeapp.generated.resources.notif_due_body_due
import com.hasancbngl.carreminderapp.composeapp.generated.resources.notif_due_body_ends
import com.hasancbngl.carreminderapp.composeapp.generated.resources.notif_due_title
import com.hasancbngl.carreminderapp.composeapp.generated.resources.notif_km_body
import com.hasancbngl.carreminderapp.composeapp.generated.resources.notif_km_title
import com.hasancbngl.carreminderapp.composeapp.generated.resources.notif_oil_body
import com.hasancbngl.carreminderapp.composeapp.generated.resources.notif_oil_title
import com.hasancbngl.carreminderapp.core.domain.history.HistoryType
import com.hasancbngl.carreminderapp.core.domain.reminder.LocalNotification
import com.hasancbngl.carreminderapp.core.domain.reminder.NotificationAction
import com.hasancbngl.carreminderapp.core.domain.reminder.PlannedReminder
import com.hasancbngl.carreminderapp.core.domain.reminder.ReminderContent
import com.hasancbngl.carreminderapp.core.domain.tracking.TrackedItemType
import com.hasancbngl.carreminderapp.core.presentation.tracking.titleUiText
import com.hasancbngl.carreminderapp.core.presentation.util.UiText
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString

/** Ids of the notification buttons; iOS registers them as category actions. */
object NotificationActionIds {
    const val MARK_DONE = "mark_done"
    const val OPEN = "open"
    const val UPDATE_KM = "update_km"
}

/**
 * Words a planned reminder in the current app language (designed copy: "Insurance due in 7
 * days" / "34 ABC 123 · Fiat Egea ends on 14 Mar 2027.", the oil km alert and the km prompt).
 */
suspend fun PlannedReminder.toNotification(): LocalNotification = when (val c = content) {
    is ReminderContent.ItemDue -> {
        val title = c.historyType().titleUiText().asStringAsync()
        val date = UiText.ShortDate(c.dueDate).asStringAsync()
        val ends = c.type == TrackedItemType.INSURANCE || c.type == TrackedItemType.KASKO
        val detail = DeepLink.CarDetail(c.carId)
        LocalNotification(
            key = key,
            fireAt = fireAt,
            title = getPluralString(Res.plurals.notif_due_title, c.daysBefore, title, c.daysBefore),
            body = getString(if (ends) Res.string.notif_due_body_ends else Res.string.notif_due_body_due, c.plate, c.name, date),
            deepLink = detail.toUri(),
            actions = listOf(
                NotificationAction(
                    id = NotificationActionIds.MARK_DONE,
                    title = getString(if (c.type == TrackedItemType.MTV) Res.string.action_mark_paid else Res.string.action_mark_done),
                    deepLink = detail.copy(markDone = c.type).toUri(),
                ),
                NotificationAction(NotificationActionIds.OPEN, getString(Res.string.action_open), detail.toUri()),
            ),
        )
    }
    is ReminderContent.OilKm -> LocalNotification(
        key = key,
        fireAt = fireAt,
        title = getString(Res.string.notif_oil_title),
        body = getString(
            Res.string.notif_oil_body,
            c.plate,
            UiText.Grouped(c.kmUsed).asStringAsync(),
            UiText.Grouped(c.intervalKm).asStringAsync(),
        ),
        deepLink = DeepLink.CarDetail(c.carId).toUri(),
        actions = emptyList(),
    )
    is ReminderContent.KmPrompt -> {
        val target = c.carId?.let { DeepLink.CarDetail(it) } ?: DeepLink.CarList
        LocalNotification(
            key = key,
            fireAt = fireAt,
            title = getString(Res.string.notif_km_title),
            body = getString(Res.string.notif_km_body),
            deepLink = target.toUri(),
            actions = listOfNotNull(
                c.carId?.let {
                    NotificationAction(
                        NotificationActionIds.UPDATE_KM,
                        getString(Res.string.action_update_km),
                        DeepLink.CarDetail(it, updateKm = true).toUri(),
                    )
                },
            ),
        )
    }
}

private fun ReminderContent.ItemDue.historyType(): HistoryType = when (type) {
    TrackedItemType.INSURANCE -> HistoryType.INSURANCE
    TrackedItemType.KASKO -> HistoryType.KASKO
    TrackedItemType.VEHICLE_INSPECTION -> HistoryType.VEHICLE_INSPECTION
    TrackedItemType.OIL_CHANGE -> HistoryType.OIL_CHANGE
    TrackedItemType.MTV -> if (isJanuaryMtv) HistoryType.MTV_JANUARY else HistoryType.MTV_JULY
}
