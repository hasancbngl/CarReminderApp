package com.hasancbngl.carreminderapp.feature.caredit.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hasancbngl.carreminderapp.core.designsystem.component.AppAlertDialog
import com.hasancbngl.carreminderapp.core.designsystem.component.AppBanner
import com.hasancbngl.carreminderapp.core.designsystem.component.AppButton
import com.hasancbngl.carreminderapp.core.designsystem.component.AppButtonSize
import com.hasancbngl.carreminderapp.core.designsystem.component.AppButtonVariant
import com.hasancbngl.carreminderapp.core.designsystem.component.AppDatePickerField
import com.hasancbngl.carreminderapp.core.designsystem.component.AppFormSection
import com.hasancbngl.carreminderapp.core.designsystem.component.AppFormTopBar
import com.hasancbngl.carreminderapp.core.designsystem.component.AppScaffold
import com.hasancbngl.carreminderapp.core.designsystem.component.AppSegmentedButtonRow
import com.hasancbngl.carreminderapp.core.designsystem.component.AppTextField
import com.hasancbngl.carreminderapp.core.designsystem.component.AppToggleRow
import com.hasancbngl.carreminderapp.core.designsystem.component.BannerTone
import com.hasancbngl.carreminderapp.core.designsystem.component.SectionHeader
import com.hasancbngl.carreminderapp.core.designsystem.icon.AppIcons
import com.hasancbngl.carreminderapp.core.designsystem.theme.AppTheme
import com.hasancbngl.carreminderapp.core.domain.car.InspectionInterval
import com.hasancbngl.carreminderapp.core.presentation.util.KmInputTransformation
import com.hasancbngl.carreminderapp.core.presentation.util.ObserveAsEvents
import com.hasancbngl.carreminderapp.core.presentation.util.rememberGroupedDigitsOutput
import com.hasancbngl.carreminderapp.core.presentation.util.toGroupedText
import com.hasancbngl.carreminderapp.core.presentation.util.toShortDateText
import com.hasancbngl.carreminderapp.feature.caredit.domain.CarFormError
import com.hasancbngl.carreminderapp.feature.caredit.domain.CarFormField
import com.hasancbngl.carreminderapp.feature.caredit.presentation.generated.resources.*
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CarEditRoot(
    onClose: () -> Unit,
    onDeleted: () -> Unit,
    viewModel: CarEditViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            CarEditEvent.Saved, CarEditEvent.NotFound -> onClose()
            CarEditEvent.Deleted -> onDeleted()
            CarEditEvent.ShowErrors -> scope.launch { scrollState.animateScrollTo(0) }
        }
    }
    CarEditScreen(
        state = state,
        fields = CarEditFields(
            plate = viewModel.plate,
            name = viewModel.name,
            oilIntervalKm = viewModel.oilIntervalKm,
            oilMonths = viewModel.oilMonths,
            lastOilChangeKm = viewModel.lastOilChangeKm,
            currentKm = viewModel.currentKm,
        ),
        scrollState = scrollState,
        onAction = viewModel::onAction,
        onClose = onClose,
    )
}

/** The form's text fields, owned by the ViewModel. */
class CarEditFields(
    val plate: TextFieldState,
    val name: TextFieldState,
    val oilIntervalKm: TextFieldState,
    val oilMonths: TextFieldState,
    val lastOilChangeKm: TextFieldState,
    val currentKm: TextFieldState,
)

@Composable
fun CarEditScreen(
    state: CarEditState,
    fields: CarEditFields,
    scrollState: ScrollState,
    onAction: (CarEditAction) -> Unit,
    onClose: () -> Unit,
) {
    AppScaffold(
        topBar = {
            AppFormTopBar(
                title = stringResource(if (state.isEditing) Res.string.title_edit_car else Res.string.title_add_car),
                onClose = onClose,
                closeContentDescription = stringResource(Res.string.close),
                actionText = stringResource(Res.string.save),
                onAction = { onAction(CarEditAction.OnSaveClick) },
                actionEnabled = !state.isSaving && !state.isLoading,
            )
        },
    ) { padding ->
        if (state.isLoading) return@AppScaffold
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(scrollState)
                .padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (state.errors.isNotEmpty()) {
                AppBanner(
                    icon = AppIcons.Alert,
                    title = pluralStringResource(Res.plurals.check_fields, state.errors.size, state.errors.size),
                    body = stringResource(Res.string.check_fields_body),
                    tone = BannerTone.Error,
                )
            }
            CarSection(state, fields, onAction)
            InsuranceSection(state, onAction)
            InspectionSection(state, onAction)
            OilSection(state, fields, onAction)
            KmSection(state, fields)
            MtvSection(state, onAction)
            Column(
                modifier = Modifier.padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AppButton(
                    text = stringResource(if (state.isEditing) Res.string.save_changes else Res.string.save_car),
                    onClick = { onAction(CarEditAction.OnSaveClick) },
                    size = AppButtonSize.Large,
                    fullWidth = true,
                    isLoading = state.isSaving,
                )
                if (state.isEditing) {
                    AppButton(
                        text = stringResource(Res.string.delete_car),
                        onClick = { onAction(CarEditAction.OnDeleteClick) },
                        variant = AppButtonVariant.DangerOutlined,
                        size = AppButtonSize.Large,
                        leadingIcon = AppIcons.Trash,
                        fullWidth = true,
                    )
                }
            }
        }
    }
    state.deleteDialog?.let { dialog ->
        AppAlertDialog(
            icon = AppIcons.Trash,
            title = stringResource(Res.string.delete_title),
            text = stringResource(
                Res.string.delete_body,
                dialog.plate,
                dialog.name,
                pluralStringResource(Res.plurals.history_records, dialog.historyCount, dialog.historyCount),
            ),
            confirmText = stringResource(Res.string.delete),
            onConfirm = { onAction(CarEditAction.OnDeleteConfirm) },
            dismissText = stringResource(Res.string.cancel),
            onDismiss = { onAction(CarEditAction.OnDeleteDismiss) },
            destructive = true,
        )
    }
}

@Composable
private fun CarSection(state: CarEditState, fields: CarEditFields, onAction: (CarEditAction) -> Unit) {
    SectionHeader(stringResource(Res.string.section_car))
    AppFormSection {
        var plateFocused by remember { mutableStateOf(false) }
        AppTextField(
            state = fields.plate,
            label = stringResource(Res.string.plate),
            required = true,
            placeholder = PLATE_PLACEHOLDER,
            errorText = state.errors[CarFormField.PLATE]?.text(),
            capitalization = KeyboardCapitalization.Characters,
            modifier = Modifier.onFocusChanged {
                if (plateFocused && !it.hasFocus) onAction(CarEditAction.OnPlateFocusLost)
                plateFocused = it.hasFocus
            },
        )
        AppTextField(
            state = fields.name,
            label = stringResource(Res.string.name),
            required = true,
            placeholder = NAME_PLACEHOLDER,
            errorText = state.errors[CarFormField.NAME]?.text(),
            capitalization = KeyboardCapitalization.Words,
        )
    }
}

@Composable
private fun InsuranceSection(state: CarEditState, onAction: (CarEditAction) -> Unit) {
    SectionHeader(stringResource(Res.string.section_insurance))
    AppFormSection {
        DateField(
            label = stringResource(Res.string.insurance_end),
            date = state.insuranceEndDate,
            today = state.today,
            errorText = state.errors[CarFormField.INSURANCE_END]?.text(),
            onDateChange = { onAction(CarEditAction.OnInsuranceEndChange(it)) },
        )
        AppToggleRow(
            title = stringResource(Res.string.have_kasko),
            checked = state.hasKasko,
            onCheckedChange = { onAction(CarEditAction.OnKaskoToggle(it)) },
            subtitle = stringResource(Res.string.have_kasko_sub),
        )
        if (state.hasKasko) {
            DateField(
                label = stringResource(Res.string.kasko_end),
                date = state.kaskoEndDate,
                today = state.today,
                errorText = state.errors[CarFormField.KASKO_END]?.text(),
                onDateChange = { onAction(CarEditAction.OnKaskoEndChange(it)) },
            )
        }
    }
}

@Composable
private fun InspectionSection(state: CarEditState, onAction: (CarEditAction) -> Unit) {
    SectionHeader(stringResource(Res.string.section_inspection))
    AppFormSection {
        DateField(
            label = stringResource(Res.string.inspection_next),
            date = state.nextInspectionDate,
            today = state.today,
            errorText = state.errors[CarFormField.INSPECTION_NEXT]?.text(),
            onDateChange = { onAction(CarEditAction.OnInspectionNextChange(it)) },
        )
        val intervals = InspectionInterval.entries
        AppSegmentedButtonRow(
            options = intervals.map {
                pluralStringResource(Res.plurals.interval_years, it.years, it.years)
            },
            selectedIndex = intervals.indexOf(state.inspectionInterval),
            onSelect = { onAction(CarEditAction.OnInspectionIntervalChange(intervals[it])) },
            label = stringResource(Res.string.inspection_interval),
            required = true,
        )
    }
}

@Composable
private fun OilSection(state: CarEditState, fields: CarEditFields, onAction: (CarEditAction) -> Unit) {
    val grouped = rememberGroupedDigitsOutput()
    val kmInput = remember { KmInputTransformation() }
    val monthsInput = remember { KmInputTransformation(maxDigits = 2) }
    SectionHeader(stringResource(Res.string.section_oil))
    AppFormSection {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AppTextField(
                state = fields.oilIntervalKm,
                label = stringResource(Res.string.oil_interval),
                required = true,
                suffix = stringResource(Res.string.km),
                keyboardType = KeyboardType.Number,
                errorText = state.errors[CarFormField.OIL_INTERVAL]?.text(),
                inputTransformation = kmInput,
                outputTransformation = grouped,
                modifier = Modifier.weight(1f),
            )
            AppTextField(
                state = fields.oilMonths,
                label = stringResource(Res.string.oil_time_limit),
                suffix = stringResource(Res.string.months_suffix),
                placeholder = CarEditViewModel.DEFAULT_OIL_MONTHS.toString(),
                keyboardType = KeyboardType.Number,
                helperText = stringResource(Res.string.optional),
                errorText = state.errors[CarFormField.OIL_MONTHS]?.text(),
                inputTransformation = monthsInput,
                modifier = Modifier.weight(1f),
            )
        }
        AppTextField(
            state = fields.lastOilChangeKm,
            label = stringResource(Res.string.oil_last_km),
            required = true,
            suffix = stringResource(Res.string.km),
            placeholder = 84_000.toGroupedText(),
            keyboardType = KeyboardType.Number,
            errorText = state.errors[CarFormField.OIL_LAST_KM]?.text(),
            inputTransformation = kmInput,
            outputTransformation = grouped,
        )
        DateField(
            label = stringResource(Res.string.oil_last_date),
            date = state.lastOilChangeDate,
            today = state.today,
            helperText = stringResource(Res.string.oil_last_date_help),
            errorText = state.errors[CarFormField.OIL_LAST_DATE]?.text(),
            maxDate = state.today,
            onDateChange = { onAction(CarEditAction.OnLastOilChangeDateChange(it)) },
        )
    }
}

@Composable
private fun KmSection(state: CarEditState, fields: CarEditFields) {
    SectionHeader(stringResource(Res.string.section_km))
    AppFormSection {
        AppTextField(
            state = fields.currentKm,
            label = stringResource(Res.string.current_km),
            required = true,
            suffix = stringResource(Res.string.km),
            placeholder = 89_400.toGroupedText(),
            keyboardType = KeyboardType.Number,
            helperText = stringResource(if (state.isEditing) Res.string.current_km_help_edit else Res.string.current_km_help_add),
            errorText = state.errors[CarFormField.CURRENT_KM]?.text(),
            inputTransformation = remember { KmInputTransformation() },
            outputTransformation = rememberGroupedDigitsOutput(),
        )
    }
}

@Composable
private fun MtvSection(state: CarEditState, onAction: (CarEditAction) -> Unit) {
    SectionHeader(stringResource(Res.string.section_mtv))
    AppFormSection {
        AppToggleRow(
            title = stringResource(Res.string.track_mtv),
            checked = state.isMtvEnabled,
            onCheckedChange = { onAction(CarEditAction.OnMtvToggle(it)) },
            subtitle = if (state.isMtvEnabled) {
                stringResource(Res.string.track_mtv_on, state.nextMtvDate.toShortDateText())
            } else {
                stringResource(Res.string.track_mtv_off)
            },
        )
    }
}

@Composable
private fun DateField(
    label: String,
    date: LocalDate?,
    today: LocalDate,
    errorText: String?,
    onDateChange: (LocalDate) -> Unit,
    helperText: String? = null,
    maxDate: LocalDate? = null,
) {
    AppDatePickerField(
        label = label,
        date = date,
        dateText = date?.toShortDateText().orEmpty(),
        pickerStartDate = today,
        onDateChange = onDateChange,
        required = true,
        helperText = helperText,
        errorText = errorText,
        maxDate = maxDate,
    )
}

@Composable
private fun CarFormError.text(): String = when (this) {
    CarFormError.PlateEmpty -> stringResource(Res.string.error_plate_empty)
    CarFormError.PlateFormat -> stringResource(Res.string.error_plate_format)
    CarFormError.PlateTaken -> stringResource(Res.string.error_plate_taken)
    CarFormError.NameEmpty -> stringResource(Res.string.error_name_empty)
    CarFormError.InsuranceMissing -> stringResource(Res.string.error_insurance_missing)
    CarFormError.KaskoMissing -> stringResource(Res.string.error_kasko_missing)
    CarFormError.InspectionMissing -> stringResource(Res.string.error_inspection_missing)
    CarFormError.IntervalMissing -> stringResource(Res.string.error_interval_missing, 10_000.toGroupedText())
    CarFormError.IntervalOutOfRange ->
        stringResource(Res.string.error_interval_range, 1_000.toGroupedText(), 50_000.toGroupedText())
    CarFormError.MonthsOutOfRange -> stringResource(Res.string.error_months_range)
    CarFormError.OilKmMissing -> stringResource(Res.string.error_oil_km_missing)
    CarFormError.OilDateMissing -> stringResource(Res.string.error_oil_date_missing)
    CarFormError.OilDateInFuture -> stringResource(Res.string.error_date_future)
    CarFormError.CurrentKmMissing -> stringResource(Res.string.error_current_km_missing)
    CarFormError.CurrentKmBelowOilChange -> stringResource(Res.string.error_current_km_below_oil)
    is CarFormError.CurrentKmBelowLastEntry ->
        stringResource(Res.string.error_current_km_below_last, lastKm.toGroupedText())
}

private const val PLATE_PLACEHOLDER = "34 ABC 123"
private const val NAME_PLACEHOLDER = "Fiat Egea 2021"

@Composable
private fun previewFields() = CarEditFields(
    plate = rememberTextFieldState("34 AB"),
    name = rememberTextFieldState(),
    oilIntervalKm = rememberTextFieldState("10000"),
    oilMonths = rememberTextFieldState("12"),
    lastOilChangeKm = rememberTextFieldState("84000"),
    currentKm = rememberTextFieldState("80000"),
)

private val previewToday = LocalDate(2026, 12, 21)

@Preview(name = "Add car · empty", widthDp = 360, heightDp = 1400)
@Composable
private fun AddCarPreview() = AppTheme {
    CarEditScreen(
        state = CarEditState(today = previewToday, lastOilChangeDate = previewToday, nextMtvDate = LocalDate(2027, 1, 31)),
        fields = CarEditFields(
            rememberTextFieldState(), rememberTextFieldState(), rememberTextFieldState("10000"),
            rememberTextFieldState("12"), rememberTextFieldState(), rememberTextFieldState(),
        ),
        scrollState = rememberScrollState(),
        onAction = {},
        onClose = {},
    )
}

@Preview(name = "Add car · validation errors", widthDp = 360, heightDp = 1400)
@Composable
private fun AddCarErrorsPreview() = AppTheme {
    CarEditScreen(
        state = CarEditState(
            today = previewToday,
            hasKasko = true,
            lastOilChangeDate = previewToday,
            nextMtvDate = LocalDate(2027, 1, 31),
            errors = mapOf(
                CarFormField.PLATE to CarFormError.PlateFormat,
                CarFormField.NAME to CarFormError.NameEmpty,
                CarFormField.INSURANCE_END to CarFormError.InsuranceMissing,
                CarFormField.KASKO_END to CarFormError.KaskoMissing,
                CarFormField.INSPECTION_NEXT to CarFormError.InspectionMissing,
                CarFormField.CURRENT_KM to CarFormError.CurrentKmBelowOilChange,
            ),
        ),
        fields = previewFields(),
        scrollState = rememberScrollState(),
        onAction = {},
        onClose = {},
    )
}

@Preview(name = "Edit car · delete dialog · dark", widthDp = 360, heightDp = 800)
@Composable
private fun EditCarDarkPreview() = AppTheme(darkTheme = true) {
    CarEditScreen(
        state = CarEditState(
            isEditing = true,
            today = previewToday,
            insuranceEndDate = LocalDate(2027, 3, 14),
            nextInspectionDate = LocalDate(2027, 8, 20),
            lastOilChangeDate = LocalDate(2026, 9, 1),
            nextMtvDate = LocalDate(2027, 1, 31),
            deleteDialog = DeleteDialogUi("34 ABC 123", "Fiat Egea 2021", 6),
        ),
        fields = previewFields(),
        scrollState = rememberScrollState(),
        onAction = {},
        onClose = {},
    )
}
