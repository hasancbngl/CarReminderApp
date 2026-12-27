package com.hasancbngl.carreminderapp.feature.cardetail.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hasancbngl.carreminderapp.core.designsystem.component.AppButton
import com.hasancbngl.carreminderapp.core.designsystem.component.AppButtonSize
import com.hasancbngl.carreminderapp.core.designsystem.component.AppButtonVariant
import com.hasancbngl.carreminderapp.core.designsystem.component.AppCard
import com.hasancbngl.carreminderapp.core.designsystem.component.AppIconButton
import com.hasancbngl.carreminderapp.core.designsystem.component.AppScaffold
import com.hasancbngl.carreminderapp.core.designsystem.component.AppSupportingText
import com.hasancbngl.carreminderapp.core.designsystem.component.AppTopAppBar
import com.hasancbngl.carreminderapp.core.designsystem.component.KmCard
import com.hasancbngl.carreminderapp.core.designsystem.component.OilCard
import com.hasancbngl.carreminderapp.core.designsystem.component.TrackedItemRow
import com.hasancbngl.carreminderapp.core.designsystem.icon.AppIcons
import com.hasancbngl.carreminderapp.core.designsystem.theme.AppTheme
import com.hasancbngl.carreminderapp.core.domain.tracking.DatedItem
import com.hasancbngl.carreminderapp.core.domain.tracking.ItemStatus
import com.hasancbngl.carreminderapp.core.domain.tracking.OilChangeItem
import com.hasancbngl.carreminderapp.core.domain.tracking.OilDueReason
import com.hasancbngl.carreminderapp.core.domain.tracking.TrackedItemType
import com.hasancbngl.carreminderapp.core.presentation.snackbar.ObserveSnackbars
import com.hasancbngl.carreminderapp.core.presentation.snackbar.SnackbarController
import com.hasancbngl.carreminderapp.core.presentation.tracking.agoText
import com.hasancbngl.carreminderapp.core.presentation.tracking.chipText
import com.hasancbngl.carreminderapp.core.presentation.tracking.kmProgressText
import com.hasancbngl.carreminderapp.core.presentation.tracking.progressFraction
import com.hasancbngl.carreminderapp.core.presentation.tracking.subtitleText
import com.hasancbngl.carreminderapp.core.presentation.tracking.titleText
import com.hasancbngl.carreminderapp.core.presentation.tracking.toKind
import com.hasancbngl.carreminderapp.core.presentation.tracking.toUiStatus
import com.hasancbngl.carreminderapp.core.presentation.util.ObserveAsEvents
import com.hasancbngl.carreminderapp.core.presentation.util.toGroupedText
import com.hasancbngl.carreminderapp.feature.cardetail.domain.NextDue
import com.hasancbngl.carreminderapp.feature.cardetail.presentation.generated.resources.*
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CarDetailRoot(
    onBack: () -> Unit,
    onHistoryClick: (Long) -> Unit,
    onEditClick: (Long) -> Unit,
    kmUpdateSheet: @Composable (carId: Long, sessionKey: Int, onDismiss: () -> Unit) -> Unit,
    viewModel: CarDetailViewModel = koinViewModel(),
    snackbarController: SnackbarController = koinInject(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    ObserveSnackbars(snackbarController, snackbarHostState)
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            CarDetailEvent.NotFound -> onBack()
        }
    }
    CarDetailScreen(
        state = state,
        sheetKm = viewModel.sheetKm,
        sheetNote = viewModel.sheetNote,
        snackbarHostState = snackbarHostState,
        onAction = viewModel::onAction,
        onBack = onBack,
        onHistoryClick = { onHistoryClick(state.carId) },
        onEditClick = { onEditClick(state.carId) },
        onUpdateKmClick = { viewModel.onAction(CarDetailAction.OnUpdateKmClick) },
    )
    state.kmSheetSession?.let { session ->
        kmUpdateSheet(state.carId, session) { viewModel.onAction(CarDetailAction.OnKmSheetDismiss) }
    }
}

@Composable
fun CarDetailScreen(
    state: CarDetailState,
    sheetKm: TextFieldState,
    sheetNote: TextFieldState,
    snackbarHostState: SnackbarHostState,
    onAction: (CarDetailAction) -> Unit,
    onBack: () -> Unit,
    onHistoryClick: () -> Unit,
    onEditClick: () -> Unit,
    onUpdateKmClick: () -> Unit,
) {
    AppScaffold(
        topBar = {
            AppTopAppBar(
                title = state.plate,
                subtitle = state.name,
                titleIsPlate = true,
                onNavigateBack = onBack,
                backContentDescription = stringResource(Res.string.back),
            ) {
                AppIconButton(AppIcons.History, stringResource(Res.string.history), onClick = onHistoryClick)
                AppIconButton(AppIcons.Edit, stringResource(Res.string.edit_car), onClick = onEditClick)
            }
        },
        snackbarHostState = snackbarHostState,
    ) { padding ->
        if (state.isLoading) return@AppScaffold
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, top = 4.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CurrentKmCard(state, onUpdateKmClick)
            state.oil?.let { oil ->
                OilCard(
                    title = oil.titleText(),
                    status = oil.status.toUiStatus(),
                    subtitle = oil.subtitleText(state.today),
                    chipText = oil.chipText(),
                    fraction = oil.progressFraction,
                    progressContentDescription = stringResource(Res.string.oil_progress_cd, oil.percentUsed),
                    kmText = oil.kmProgressText(),
                    markDoneText = stringResource(Res.string.mark_done),
                    onMarkDoneClick = { onAction(CarDetailAction.OnMarkDoneClick(TrackedItemType.OIL_CHANGE)) },
                )
            }
            AppCard {
                state.items.forEach { item ->
                    TrackedItemRow(
                        kind = item.type.toKind(),
                        status = item.status.toUiStatus(),
                        title = item.titleText(),
                        subtitle = item.subtitleText(state.today),
                        actionText = stringResource(if (item.type == TrackedItemType.MTV) Res.string.paid else Res.string.done),
                        onActionClick = { onAction(CarDetailAction.OnMarkDoneClick(item.type)) },
                        chipText = item.chipText(),
                    )
                }
            }
            if (!state.hasKasko) Hint(stringResource(Res.string.hint_no_kasko))
            if (!state.isMtvEnabled) Hint(stringResource(Res.string.hint_mtv_off))
            AppButton(
                text = stringResource(Res.string.view_history),
                onClick = onHistoryClick,
                variant = AppButtonVariant.Outlined,
                size = AppButtonSize.Large,
                leadingIcon = AppIcons.History,
                fullWidth = true,
            )
        }
    }
    state.sheet?.let { sheet ->
        MarkDoneSheet(
            sheet = sheet,
            plate = state.plate,
            name = state.name,
            currentKm = state.currentKm,
            today = state.today,
            km = sheetKm,
            note = sheetNote,
            onAction = onAction,
        )
    }
}

@Composable
private fun CurrentKmCard(state: CarDetailState, onUpdateKmClick: () -> Unit) {
    val ago = state.lastKmDate?.agoText(state.today)
    KmCard(
        label = stringResource(Res.string.current_km),
        kmText = stringResource(Res.string.km_value, state.currentKm.toGroupedText()),
        updatedText = when {
            ago == null -> ""
            state.isKmStale -> stringResource(Res.string.km_stale, ago)
            else -> stringResource(Res.string.km_updated, ago)
        },
        buttonText = stringResource(Res.string.update_km),
        onUpdateClick = onUpdateKmClick,
        stale = state.isKmStale,
    )
}

@Composable
private fun Hint(text: String) {
    AppSupportingText(text, modifier = Modifier.padding(horizontal = 4.dp))
}

private val previewToday = LocalDate(2026, 12, 21)

private fun previewState(stale: Boolean = false) = CarDetailState(
    isLoading = false,
    carId = 1,
    plate = "34 ABC 123",
    name = "Fiat Egea 2021",
    today = previewToday,
    currentKm = 93_400,
    lastKmDate = if (stale) LocalDate(2026, 12, 1) else LocalDate(2026, 12, 18),
    isKmStale = stale,
    oil = OilChangeItem(
        status = ItemStatus.DUE_SOON, daysLeft = 11, reason = OilDueReason.ESTIMATE, intervalKm = 10_000,
        kmDue = 94_000, kmLeft = 600, kmUsed = 9_400, percentUsed = 94, averageKmPerDay = 55.5,
        estimatedDate = LocalDate(2027, 1, 1), timeLimitDate = LocalDate(2027, 9, 1), dueDate = LocalDate(2027, 1, 1),
    ),
    items = listOf(
        DatedItem(TrackedItemType.MTV, LocalDate(2027, 1, 31), 41, ItemStatus.OK, isJanuaryMtv = true),
        DatedItem(TrackedItemType.INSURANCE, LocalDate(2027, 3, 14), 83, ItemStatus.OK),
        DatedItem(TrackedItemType.KASKO, LocalDate(2027, 5, 2), 132, ItemStatus.OK),
        DatedItem(TrackedItemType.VEHICLE_INSPECTION, LocalDate(2027, 8, 20), 242, ItemStatus.OK),
    ),
)

@Composable
private fun PreviewScreen(state: CarDetailState) = CarDetailScreen(
    state = state,
    sheetKm = rememberTextFieldState("93400"),
    sheetNote = rememberTextFieldState(),
    snackbarHostState = remember { SnackbarHostState() },
    onAction = {}, onBack = {}, onHistoryClick = {}, onEditClick = {}, onUpdateKmClick = {},
)

@Preview(name = "Normal", widthDp = 360, heightDp = 900)
@Composable
private fun CarDetailPreview() = AppTheme { PreviewScreen(previewState()) }

@Preview(name = "Stale km · no kasko · MTV off · dark", widthDp = 360, heightDp = 900)
@Composable
private fun CarDetailStaleDarkPreview() = AppTheme(darkTheme = true) {
    PreviewScreen(
        previewState(stale = true).let { s ->
            s.copy(hasKasko = false, isMtvEnabled = false, items = s.items.filter { it.type == TrackedItemType.INSURANCE || it.type == TrackedItemType.VEHICLE_INSPECTION })
        },
    )
}

@Preview(name = "Mark done · insurance", widthDp = 360, heightDp = 900)
@Composable
private fun MarkDoneSheetPreview() = AppTheme {
    val state = previewState()
    PreviewScreen(state.copy(sheet = MarkDoneSheetUi(state.items[1], previewToday, NextDue.OnDate(LocalDate(2028, 3, 14)))))
}
