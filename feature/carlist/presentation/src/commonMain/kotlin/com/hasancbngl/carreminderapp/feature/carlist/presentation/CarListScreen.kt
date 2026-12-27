package com.hasancbngl.carreminderapp.feature.carlist.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hasancbngl.carreminderapp.core.designsystem.component.AppButton
import com.hasancbngl.carreminderapp.core.designsystem.component.AppButtonSize
import com.hasancbngl.carreminderapp.core.designsystem.component.AppFab
import com.hasancbngl.carreminderapp.core.designsystem.component.AppIconButton
import com.hasancbngl.carreminderapp.core.designsystem.component.AppLargeTitleBar
import com.hasancbngl.carreminderapp.core.designsystem.component.AppScaffold
import com.hasancbngl.carreminderapp.core.designsystem.component.AppSupportingText
import com.hasancbngl.carreminderapp.core.designsystem.component.CarCard
import com.hasancbngl.carreminderapp.core.designsystem.component.EmptyState
import com.hasancbngl.carreminderapp.core.designsystem.component.EmptyStateArt
import com.hasancbngl.carreminderapp.core.designsystem.component.SupportingTextSize
import com.hasancbngl.carreminderapp.core.designsystem.icon.AppIcons
import com.hasancbngl.carreminderapp.core.designsystem.theme.AppTheme
import com.hasancbngl.carreminderapp.core.domain.tracking.DatedItem
import com.hasancbngl.carreminderapp.core.domain.tracking.ItemStatus
import com.hasancbngl.carreminderapp.core.domain.tracking.TrackedItemType
import com.hasancbngl.carreminderapp.core.presentation.snackbar.ObserveSnackbars
import com.hasancbngl.carreminderapp.core.presentation.snackbar.SnackbarController
import com.hasancbngl.carreminderapp.core.presentation.tracking.agoText
import com.hasancbngl.carreminderapp.core.presentation.tracking.chipText
import com.hasancbngl.carreminderapp.core.presentation.tracking.subtitleText
import com.hasancbngl.carreminderapp.core.presentation.tracking.titleText
import com.hasancbngl.carreminderapp.core.presentation.tracking.toKind
import com.hasancbngl.carreminderapp.core.presentation.tracking.toUiStatus
import com.hasancbngl.carreminderapp.feature.carlist.presentation.generated.resources.Res
import com.hasancbngl.carreminderapp.feature.carlist.presentation.generated.resources.add_car
import com.hasancbngl.carreminderapp.feature.carlist.presentation.generated.resources.empty_body
import com.hasancbngl.carreminderapp.feature.carlist.presentation.generated.resources.empty_title
import com.hasancbngl.carreminderapp.feature.carlist.presentation.generated.resources.km_last_updated
import com.hasancbngl.carreminderapp.feature.carlist.presentation.generated.resources.my_cars
import com.hasancbngl.carreminderapp.feature.carlist.presentation.generated.resources.settings
import com.hasancbngl.carreminderapp.feature.carlist.presentation.generated.resources.summary_cars
import com.hasancbngl.carreminderapp.feature.carlist.presentation.generated.resources.summary_due_soon
import com.hasancbngl.carreminderapp.feature.carlist.presentation.generated.resources.summary_overdue
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CarListRoot(
    onAddCarClick: () -> Unit,
    onCarClick: (Long) -> Unit,
    onSettingsClick: () -> Unit,
    viewModel: CarListViewModel = koinViewModel(),
    snackbarController: SnackbarController = koinInject(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    ObserveSnackbars(snackbarController, snackbarHostState)
    CarListScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onAddCarClick = onAddCarClick,
        onCarClick = onCarClick,
        onSettingsClick = onSettingsClick,
    )
}

@Composable
fun CarListScreen(
    state: CarListState,
    snackbarHostState: SnackbarHostState,
    onAddCarClick: () -> Unit,
    onCarClick: (Long) -> Unit,
    onSettingsClick: () -> Unit,
) {
    val showFab = !state.isLoading && state.cars.isNotEmpty()
    AppScaffold(
        topBar = {
            AppLargeTitleBar(stringResource(Res.string.my_cars)) {
                AppIconButton(AppIcons.Gear, stringResource(Res.string.settings), onClick = onSettingsClick)
            }
        },
        floatingActionButton = {
            if (showFab) AppFab(stringResource(Res.string.add_car), AppIcons.Plus, onClick = onAddCarClick)
        },
        snackbarHostState = snackbarHostState,
    ) { padding ->
        when {
            state.isLoading -> Unit
            state.cars.isEmpty() -> EmptyCars(onAddCarClick, Modifier.padding(padding))
            else -> CarCards(state, onCarClick, padding)
        }
    }
}

@Composable
private fun EmptyCars(onAddCarClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp, bottom = 80.dp),
        contentAlignment = Alignment.Center,
    ) {
        EmptyState(
            icon = AppIcons.Car,
            title = stringResource(Res.string.empty_title),
            body = stringResource(Res.string.empty_body),
            art = EmptyStateArt.Primary,
        ) {
            AppButton(
                text = stringResource(Res.string.add_car),
                onClick = onAddCarClick,
                size = AppButtonSize.Large,
                leadingIcon = AppIcons.Plus,
            )
        }
    }
}

@Composable
private fun CarCards(state: CarListState, onCarClick: (Long) -> Unit, padding: PaddingValues) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(top = padding.calculateTopPadding()),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp + padding.calculateBottomPadding()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "summary") {
            AppSupportingText(
                text = summaryText(state.cars.size, state.overdueCount, state.dueSoonCount),
                size = SupportingTextSize.Body,
                modifier = Modifier.padding(bottom = 4.dp),
            )
        }
        items(state.cars, key = { it.id }) { car ->
            CarCard(
                plate = car.plate,
                name = car.name,
                urgentKind = car.urgentItem.type.toKind(),
                urgentStatus = car.urgentItem.status.toUiStatus(),
                urgentTitle = car.urgentItem.titleText(),
                urgentSubtitle = car.urgentItem.subtitleText(state.today),
                chipText = car.urgentItem.chipText(),
                onClick = { onCarClick(car.id) },
                nudgeText = car.staleKmDate?.let {
                    stringResource(Res.string.km_last_updated, it.agoText(state.today))
                },
            )
        }
    }
}

/** "3 cars · 1 overdue · 2 due soon"; zero counts are left out. */
@Composable
private fun summaryText(cars: Int, overdue: Int, dueSoon: Int): String = listOfNotNull(
    pluralStringResource(Res.plurals.summary_cars, cars, cars),
    if (overdue > 0) pluralStringResource(Res.plurals.summary_overdue, overdue, overdue) else null,
    if (dueSoon > 0) pluralStringResource(Res.plurals.summary_due_soon, dueSoon, dueSoon) else null,
).joinToString(" · ")

private val previewToday = LocalDate(2026, 12, 21)

private fun previewCar(id: Long, plate: String, name: String, type: TrackedItemType, due: LocalDate, days: Int, status: ItemStatus) =
    CarCardUi(id, plate, name, DatedItem(type, due, days, status), staleKmDate = null)

@Preview(name = "3 cars", widthDp = 360, heightDp = 640)
@Composable
private fun CarListPreview() = AppTheme {
    CarListScreen(
        state = CarListState(
            isLoading = false,
            today = previewToday,
            overdueCount = 1,
            dueSoonCount = 1,
            cars = listOf(
                previewCar(2, "06 KLM 482", "Renault Clio 2019", TrackedItemType.VEHICLE_INSPECTION, LocalDate(2026, 12, 16), -5, ItemStatus.OVERDUE)
                    .copy(staleKmDate = LocalDate(2026, 12, 1)),
                previewCar(1, "34 ABC 123", "Fiat Egea 2021", TrackedItemType.MTV, LocalDate(2027, 1, 4), 14, ItemStatus.DUE_SOON),
                previewCar(3, "35 RTY 77", "Toyota Corolla 2023", TrackedItemType.INSURANCE, LocalDate(2027, 2, 23), 64, ItemStatus.OK),
            ),
        ),
        snackbarHostState = remember { SnackbarHostState() },
        onAddCarClick = {},
        onCarClick = {},
        onSettingsClick = {},
    )
}

@Preview(name = "First launch · empty", widthDp = 360, heightDp = 640)
@Composable
private fun CarListEmptyPreview() = AppTheme {
    CarListScreen(CarListState(isLoading = false), remember { SnackbarHostState() }, {}, {}, {})
}

@Preview(name = "Empty · dark", widthDp = 360, heightDp = 640)
@Composable
private fun CarListEmptyDarkPreview() = AppTheme(darkTheme = true) {
    CarListScreen(CarListState(isLoading = false), remember { SnackbarHostState() }, {}, {}, {})
}
