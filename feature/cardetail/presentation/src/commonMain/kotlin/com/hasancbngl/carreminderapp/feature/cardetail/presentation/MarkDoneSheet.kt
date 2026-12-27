package com.hasancbngl.carreminderapp.feature.cardetail.presentation

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import com.hasancbngl.carreminderapp.core.designsystem.component.AppButton
import com.hasancbngl.carreminderapp.core.designsystem.component.AppButtonVariant
import com.hasancbngl.carreminderapp.core.designsystem.component.AppDatePickerField
import com.hasancbngl.carreminderapp.core.designsystem.component.AppInfoBox
import com.hasancbngl.carreminderapp.core.designsystem.component.AppModalBottomSheet
import com.hasancbngl.carreminderapp.core.designsystem.component.AppSheetActions
import com.hasancbngl.carreminderapp.core.designsystem.component.AppSheetHeader
import com.hasancbngl.carreminderapp.core.designsystem.component.AppTextField
import com.hasancbngl.carreminderapp.core.designsystem.component.InfoBoxEmphasis
import com.hasancbngl.carreminderapp.core.domain.tracking.DatedItem
import com.hasancbngl.carreminderapp.core.domain.tracking.TrackedItemType
import com.hasancbngl.carreminderapp.core.presentation.tracking.titleText
import com.hasancbngl.carreminderapp.core.presentation.tracking.toKind
import com.hasancbngl.carreminderapp.core.presentation.tracking.toUiStatus
import com.hasancbngl.carreminderapp.core.presentation.util.KmInputTransformation
import com.hasancbngl.carreminderapp.core.presentation.util.rememberGroupedDigitsOutput
import com.hasancbngl.carreminderapp.core.presentation.util.toGroupedText
import com.hasancbngl.carreminderapp.core.presentation.util.toShortDateText
import com.hasancbngl.carreminderapp.feature.cardetail.domain.MarkDoneError
import com.hasancbngl.carreminderapp.feature.cardetail.domain.NextDue
import com.hasancbngl.carreminderapp.feature.cardetail.presentation.generated.resources.*
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** Done date (default today), km (default current km for oil) and a note, with the next due date. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MarkDoneSheet(
    sheet: MarkDoneSheetUi,
    plate: String,
    name: String,
    currentKm: Int,
    today: LocalDate,
    km: TextFieldState,
    note: TextFieldState,
    onAction: (CarDetailAction) -> Unit,
) {
    val type = sheet.item.type
    val isOil = type == TrackedItemType.OIL_CHANGE
    val isMtv = type == TrackedItemType.MTV
    AppModalBottomSheet(onDismissRequest = { onAction(CarDetailAction.OnSheetDismiss) }) {
        AppSheetHeader(
            kind = type.toKind(),
            status = sheet.item.status.toUiStatus(),
            title = sheetTitle(sheet),
            subtitle = stringResource(Res.string.plate_and_name, plate, name),
        )
        AppDatePickerField(
            label = stringResource(if (isMtv) Res.string.paid_on else Res.string.done_date),
            date = sheet.doneDate,
            dateText = sheet.doneDate.toShortDateText(),
            pickerStartDate = sheet.doneDate,
            onDateChange = { onAction(CarDetailAction.OnDoneDateChange(it)) },
            errorText = sheet.errors.date?.text(),
            maxDate = today,
        )
        AppTextField(
            state = km,
            label = stringResource(if (isOil) Res.string.km_at_oil_change else Res.string.km_optional),
            suffix = stringResource(Res.string.km),
            placeholder = currentKm.toGroupedText(),
            keyboardType = KeyboardType.Number,
            helperText = if (isOil) stringResource(Res.string.km_defaults_current) else null,
            errorText = sheet.errors.km?.text(),
            inputTransformation = remember { KmInputTransformation() },
            outputTransformation = rememberGroupedDigitsOutput(),
        )
        AppTextField(
            state = note,
            label = stringResource(Res.string.note_optional),
            placeholder = stringResource(
                when (type) {
                    TrackedItemType.OIL_CHANGE -> Res.string.note_placeholder_oil
                    TrackedItemType.MTV -> Res.string.note_placeholder_mtv
                    else -> Res.string.note_placeholder_other
                },
            ),
            multiline = true,
        )
        AppInfoBox(text = nextDueText(sheet.nextDue))
        AppSheetActions {
            AppButton(
                text = stringResource(Res.string.cancel),
                onClick = { onAction(CarDetailAction.OnSheetDismiss) },
                variant = AppButtonVariant.Text,
            )
            AppButton(
                text = stringResource(if (isMtv) Res.string.mark_paid else Res.string.save),
                onClick = { onAction(CarDetailAction.OnSheetSave) },
                isLoading = sheet.isSaving,
            )
        }
    }
}

@Composable
private fun sheetTitle(sheet: MarkDoneSheetUi): String = when (sheet.item.type) {
    TrackedItemType.INSURANCE -> stringResource(Res.string.mark_title_insurance)
    TrackedItemType.KASKO -> stringResource(Res.string.mark_title_kasko)
    TrackedItemType.VEHICLE_INSPECTION -> stringResource(Res.string.mark_title_inspection)
    TrackedItemType.OIL_CHANGE -> stringResource(Res.string.mark_title_oil)
    TrackedItemType.MTV -> stringResource(Res.string.mark_title_mtv, sheet.item.titleText())
}

@Composable
private fun MarkDoneError.text(): String = when (this) {
    MarkDoneError.DateInFuture -> stringResource(Res.string.error_date_future)
    MarkDoneError.OilKmMissing -> stringResource(Res.string.error_oil_km_missing)
    is MarkDoneError.KmBelowLastOilChange ->
        stringResource(Res.string.error_km_below_last_oil, lastOilChangeKm.toGroupedText())
}

/**
 * The info box text with its values in medium weight. Each template has `%1$s` (and `%2$s`)
 * where the emphasised values go, so the word order can differ per language.
 */
@Composable
private fun nextDueText(nextDue: NextDue): AnnotatedString = when (nextDue) {
    is NextDue.OnDate -> emphasised(Res.string.next_due, nextDue.date.toShortDateText())
    is NextDue.Inspection -> emphasised(
        Res.string.next_inspection,
        nextDue.date.toShortDateText(),
        plain = pluralStringResource(Res.plurals.every_years, nextDue.years, nextDue.years),
    )
    is NextDue.Oil -> {
        val km = stringResource(Res.string.km_value, nextDue.km.coerceAtMost(Int.MAX_VALUE.toLong()).toInt().toGroupedText())
        val byDate = nextDue.byDate
        if (byDate == null) {
            emphasised(Res.string.next_oil_km, km)
        } else {
            emphasised(Res.string.next_oil_km_or_date, km, byDate.toShortDateText())
        }
    }
}

/** Fills [template]'s `%1$s` / `%2$s` with emphasised values and `%3$s` with [plain] text. */
@Composable
private fun emphasised(
    template: StringResource,
    first: String,
    second: String? = null,
    plain: String? = null,
): AnnotatedString {
    val raw = stringResource(template, "\u0001", "\u0002", "\u0003")
    return buildAnnotatedString {
        raw.forEach { char ->
            when (char) {
                '\u0001' -> withStyle(InfoBoxEmphasis) { append(first) }
                '\u0002' -> second?.let { withStyle(InfoBoxEmphasis) { append(it) } }
                '\u0003' -> plain?.let { append(it) }
                else -> append(char)
            }
        }
    }
}

