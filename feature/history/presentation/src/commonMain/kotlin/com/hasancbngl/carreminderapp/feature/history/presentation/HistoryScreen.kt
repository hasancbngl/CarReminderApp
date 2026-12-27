package com.hasancbngl.carreminderapp.feature.history.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hasancbngl.carreminderapp.core.designsystem.component.AppButton
import com.hasancbngl.carreminderapp.core.designsystem.component.AppButtonVariant
import com.hasancbngl.carreminderapp.core.designsystem.component.AppCard
import com.hasancbngl.carreminderapp.core.designsystem.component.AppDatePickerField
import com.hasancbngl.carreminderapp.core.designsystem.component.AppFilterChip
import com.hasancbngl.carreminderapp.core.designsystem.component.AppFilterChipRow
import com.hasancbngl.carreminderapp.core.designsystem.component.AppModalBottomSheet
import com.hasancbngl.carreminderapp.core.designsystem.component.AppScaffold
import com.hasancbngl.carreminderapp.core.designsystem.component.AppSheetActions
import com.hasancbngl.carreminderapp.core.designsystem.component.AppSheetHeader
import com.hasancbngl.carreminderapp.core.designsystem.component.AppSupportingText
import com.hasancbngl.carreminderapp.core.designsystem.component.AppTextField
import com.hasancbngl.carreminderapp.core.designsystem.component.AppTopAppBar
import com.hasancbngl.carreminderapp.core.designsystem.component.EmptyState
import com.hasancbngl.carreminderapp.core.designsystem.component.HistoryItem
import com.hasancbngl.carreminderapp.core.designsystem.component.HistoryMonthHeader
import com.hasancbngl.carreminderapp.core.designsystem.component.ItemStatus
import com.hasancbngl.carreminderapp.core.designsystem.icon.AppIcons
import com.hasancbngl.carreminderapp.core.designsystem.icon.icon
import com.hasancbngl.carreminderapp.core.designsystem.theme.AppTheme
import com.hasancbngl.carreminderapp.core.domain.history.HistoryRecord
import com.hasancbngl.carreminderapp.core.domain.history.HistoryType
import com.hasancbngl.carreminderapp.core.domain.tracking.TrackedItemType
import com.hasancbngl.carreminderapp.core.presentation.snackbar.ObserveSnackbars
import com.hasancbngl.carreminderapp.core.presentation.snackbar.SnackbarController
import com.hasancbngl.carreminderapp.core.presentation.tracking.titleText
import com.hasancbngl.carreminderapp.core.presentation.tracking.toKind
import com.hasancbngl.carreminderapp.core.presentation.util.KmInputTransformation
import com.hasancbngl.carreminderapp.core.presentation.util.ObserveAsEvents
import com.hasancbngl.carreminderapp.core.presentation.util.rememberGroupedDigitsOutput
import com.hasancbngl.carreminderapp.core.presentation.util.toGroupedText
import com.hasancbngl.carreminderapp.core.presentation.util.toMonthYearText
import com.hasancbngl.carreminderapp.core.presentation.util.toShortDateText
import com.hasancbngl.carreminderapp.feature.history.domain.HistoryFilter
import com.hasancbngl.carreminderapp.feature.history.domain.HistoryMonth
import com.hasancbngl.carreminderapp.feature.history.domain.RecordEditError
import com.hasancbngl.carreminderapp.feature.history.presentation.generated.resources.*
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HistoryRoot(
    onBack: () -> Unit,
    viewModel: HistoryViewModel = koinViewModel(),
    snackbarController: SnackbarController = koinInject(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    ObserveSnackbars(snackbarController, snackbarHostState)
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            HistoryEvent.NotFound -> onBack()
        }
    }
    HistoryScreen(state, viewModel.editKm, viewModel.editNote, snackbarHostState, viewModel::onAction, onBack)
}

@Composable
fun HistoryScreen(
    state: HistoryState,
    editKm: TextFieldState,
    editNote: TextFieldState,
    snackbarHostState: SnackbarHostState,
    onAction: (HistoryAction) -> Unit,
    onBack: () -> Unit,
) {
    AppScaffold(
        topBar = {
            AppTopAppBar(
                title = stringResource(Res.string.history),
                subtitle = stringResource(Res.string.plate_and_name, state.plate, state.name),
                onNavigateBack = onBack,
                backContentDescription = stringResource(Res.string.back),
            )
        },
        snackbarHostState = snackbarHostState,
    ) { padding ->
        if (state.isLoading) return@AppScaffold
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            AppFilterChipRow(modifier = Modifier.padding(start = 16.dp, top = 4.dp, end = 16.dp, bottom = 8.dp)) {
                HistoryFilter.entries.forEach { filter ->
                    AppFilterChip(
                        label = filter.label(),
                        selected = state.filter == filter,
                        onClick = { onAction(HistoryAction.OnFilterClick(filter)) },
                        enabled = filter != HistoryFilter.KASKO || state.isKaskoFilterEnabled,
                    )
                }
            }
            when {
                !state.hasRecords -> EmptyState(
                    icon = AppIcons.History,
                    title = stringResource(Res.string.empty_title),
                    body = stringResource(Res.string.empty_body),
                    modifier = Modifier.padding(start = 16.dp, top = 40.dp, end = 16.dp),
                )
                state.months.isEmpty() -> EmptyState(
                    icon = state.filter.icon(),
                    title = stringResource(Res.string.no_matches_title, state.filter.label()),
                    body = stringResource(Res.string.no_matches_body),
                    modifier = Modifier.padding(start = 16.dp, top = 40.dp, end = 16.dp),
                ) {
                    AppButton(
                        text = stringResource(Res.string.show_all),
                        onClick = { onAction(HistoryAction.OnFilterClick(HistoryFilter.ALL)) },
                        variant = AppButtonVariant.Text,
                    )
                }
                else -> Months(state.months, onAction)
            }
        }
    }
    state.editSheet?.let { EditRecordSheet(it, state.plate, state.today, editKm, editNote, onAction) }
}

@Composable
private fun Months(months: List<HistoryMonth>, onAction: (HistoryAction) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
    ) {
        items(months, key = { "${it.year}-${it.month.ordinal}" }) { month ->
            HistoryMonthHeader(LocalDate(month.year, month.month, 1).toMonthYearText())
            AppCard {
                month.records.forEach { record ->
                    HistoryItem(
                        kind = record.type.toKind(),
                        title = record.type.titleText(),
                        meta = record.metaText(),
                        editContentDescription = stringResource(Res.string.edit_record),
                        onEditClick = { onAction(HistoryAction.OnRecordClick(record)) },
                        note = record.note,
                    )
                }
            }
        }
    }
}

/** "1 Sep 2026 · 84,000 km", or only the date without a km. */
@Composable
private fun HistoryRecord.metaText(): String {
    val date = date.toShortDateText()
    return km?.let { stringResource(Res.string.record_meta_km, date, it.toGroupedText()) } ?: date
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditRecordSheet(
    sheet: EditRecordUi,
    plate: String,
    today: LocalDate,
    km: TextFieldState,
    note: TextFieldState,
    onAction: (HistoryAction) -> Unit,
) {
    val isOil = sheet.record.type == HistoryType.OIL_CHANGE
    AppModalBottomSheet(onDismissRequest = { onAction(HistoryAction.OnEditDismiss) }) {
        AppSheetHeader(
            kind = sheet.record.type.toKind(),
            status = ItemStatus.Ok,
            title = stringResource(Res.string.edit_record),
            subtitle = stringResource(Res.string.type_and_plate, sheet.record.type.titleText(), plate),
        )
        AppDatePickerField(
            label = stringResource(Res.string.date),
            date = sheet.date,
            dateText = sheet.date.toShortDateText(),
            pickerStartDate = sheet.date,
            onDateChange = { onAction(HistoryAction.OnEditDateChange(it)) },
            errorText = sheet.errors.date?.text(),
            maxDate = today,
        )
        AppTextField(
            state = km,
            label = stringResource(if (isOil) Res.string.km_label else Res.string.km_optional),
            suffix = stringResource(Res.string.km),
            keyboardType = KeyboardType.Number,
            errorText = sheet.errors.km?.text(),
            inputTransformation = remember { KmInputTransformation() },
            outputTransformation = rememberGroupedDigitsOutput(),
        )
        AppTextField(state = note, label = stringResource(Res.string.note_optional), multiline = true)
        AppSupportingText(stringResource(Res.string.edit_hint))
        AppSheetActions(
            leading = {
                AppButton(
                    text = stringResource(Res.string.delete),
                    onClick = { onAction(HistoryAction.OnEditDelete) },
                    variant = AppButtonVariant.DangerText,
                    leadingIcon = AppIcons.Trash,
                )
            },
        ) {
            AppButton(stringResource(Res.string.cancel), onClick = { onAction(HistoryAction.OnEditDismiss) }, variant = AppButtonVariant.Text)
            AppButton(stringResource(Res.string.save), onClick = { onAction(HistoryAction.OnEditSave) })
        }
    }
}

@Composable
private fun RecordEditError.text(): String = when (this) {
    RecordEditError.DateInFuture -> stringResource(Res.string.error_date_future)
    RecordEditError.OilKmMissing -> stringResource(Res.string.error_oil_km_missing)
}

@Composable
private fun HistoryFilter.label(): String = when (this) {
    HistoryFilter.ALL -> stringResource(Res.string.filter_all)
    HistoryFilter.INSURANCE -> TrackedItemType.INSURANCE.titleText()
    HistoryFilter.KASKO -> TrackedItemType.KASKO.titleText()
    HistoryFilter.VEHICLE_INSPECTION -> TrackedItemType.VEHICLE_INSPECTION.titleText()
    HistoryFilter.OIL_CHANGE -> TrackedItemType.OIL_CHANGE.titleText()
    HistoryFilter.MTV -> TrackedItemType.MTV.titleText()
}

private fun HistoryFilter.icon() = when (this) {
    HistoryFilter.ALL -> AppIcons.History
    HistoryFilter.INSURANCE -> TrackedItemType.INSURANCE.toKind().icon
    HistoryFilter.KASKO -> TrackedItemType.KASKO.toKind().icon
    HistoryFilter.VEHICLE_INSPECTION -> TrackedItemType.VEHICLE_INSPECTION.toKind().icon
    HistoryFilter.OIL_CHANGE -> TrackedItemType.OIL_CHANGE.toKind().icon
    HistoryFilter.MTV -> TrackedItemType.MTV.toKind().icon
}

private fun previewRecord(id: Long, type: HistoryType, date: LocalDate, km: Int?, note: String?) =
    HistoryRecord(id = id, carId = 1, type = type, date = date, km = km, note = note)

private val previewState = HistoryState(
    isLoading = false,
    plate = "34 ABC 123",
    name = "Fiat Egea 2021",
    hasRecords = true,
    isKaskoFilterEnabled = true,
    months = listOf(
        HistoryMonth(2026, Month.SEPTEMBER, listOf(previewRecord(1, HistoryType.OIL_CHANGE, LocalDate(2026, 9, 1), 84_000, "Shell Helix 5W-30 · Usta Garage · 2,450 TL"))),
        HistoryMonth(2026, Month.JULY, listOf(previewRecord(2, HistoryType.MTV_JULY, LocalDate(2026, 7, 28), null, "1,870 TL"))),
        HistoryMonth(2026, Month.MAY, listOf(previewRecord(4, HistoryType.KASKO, LocalDate(2026, 5, 1), null, "Anadolu Sigorta"))),
    ),
)

@Composable
private fun Preview(state: HistoryState) = HistoryScreen(
    state, rememberTextFieldState(), rememberTextFieldState(), remember { SnackbarHostState() }, {}, {},
)

@Preview(name = "All records", widthDp = 360, heightDp = 700)
@Composable
private fun HistoryPreview() = AppTheme { Preview(previewState) }

@Preview(name = "No history yet · dark", widthDp = 360, heightDp = 640)
@Composable
private fun HistoryEmptyDarkPreview() = AppTheme(darkTheme = true) {
    Preview(previewState.copy(hasRecords = false, isKaskoFilterEnabled = false, months = emptyList()))
}

@Preview(name = "Filter with no matches", widthDp = 360, heightDp = 640)
@Composable
private fun HistoryNoMatchesPreview() = AppTheme { Preview(previewState.copy(filter = HistoryFilter.INSURANCE, months = emptyList())) }
