package com.hasancbngl.carreminderapp.feature.kmupdate.presentation

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hasancbngl.carreminderapp.core.designsystem.component.AppButton
import com.hasancbngl.carreminderapp.core.designsystem.component.AppButtonVariant
import com.hasancbngl.carreminderapp.core.designsystem.component.AppModalBottomSheet
import com.hasancbngl.carreminderapp.core.designsystem.component.AppSheetActions
import com.hasancbngl.carreminderapp.core.designsystem.component.AppSheetHeader
import com.hasancbngl.carreminderapp.core.designsystem.component.AppTextField
import com.hasancbngl.carreminderapp.core.designsystem.icon.AppIcons
import com.hasancbngl.carreminderapp.core.presentation.util.KmInputTransformation
import com.hasancbngl.carreminderapp.core.presentation.util.ObserveAsEvents
import com.hasancbngl.carreminderapp.core.presentation.util.rememberGroupedDigitsOutput
import com.hasancbngl.carreminderapp.core.presentation.util.toGroupedText
import com.hasancbngl.carreminderapp.core.presentation.util.toShortDateText
import com.hasancbngl.carreminderapp.feature.kmupdate.domain.KmUpdateError
import com.hasancbngl.carreminderapp.feature.kmupdate.presentation.generated.resources.Res
import com.hasancbngl.carreminderapp.feature.kmupdate.presentation.generated.resources.cancel
import com.hasancbngl.carreminderapp.feature.kmupdate.presentation.generated.resources.current_km
import com.hasancbngl.carreminderapp.feature.kmupdate.presentation.generated.resources.error_km_below_last
import com.hasancbngl.carreminderapp.feature.kmupdate.presentation.generated.resources.error_km_missing
import com.hasancbngl.carreminderapp.feature.kmupdate.presentation.generated.resources.km
import com.hasancbngl.carreminderapp.feature.kmupdate.presentation.generated.resources.last_entry
import com.hasancbngl.carreminderapp.feature.kmupdate.presentation.generated.resources.plate_and_name
import com.hasancbngl.carreminderapp.feature.kmupdate.presentation.generated.resources.save
import com.hasancbngl.carreminderapp.feature.kmupdate.presentation.generated.resources.update_km
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * The Km update sheet, shown over Car detail. [sessionKey] changes every time the sheet opens, so
 * each opening starts with an empty field.
 */
@Composable
fun KmUpdateRoot(
    carId: Long,
    sessionKey: Int,
    onDismiss: () -> Unit,
    viewModel: KmUpdateViewModel = koinViewModel(key = "km-update-$carId-$sessionKey") { parametersOf(carId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            KmUpdateEvent.Saved -> onDismiss()
        }
    }
    KmUpdateSheet(state, viewModel.km, viewModel::onAction, onDismiss)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KmUpdateSheet(
    state: KmUpdateState,
    km: TextFieldState,
    onAction: (KmUpdateAction) -> Unit,
    onDismiss: () -> Unit,
) {
    // The prototype focuses the km field as soon as the sheet opens.
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }
    AppModalBottomSheet(onDismissRequest = onDismiss) {
        AppSheetHeader(
            icon = AppIcons.Gauge,
            title = stringResource(Res.string.update_km),
            subtitle = stringResource(Res.string.plate_and_name, state.plate, state.name),
        )
        AppTextField(
            state = km,
            label = stringResource(Res.string.current_km),
            suffix = stringResource(Res.string.km),
            placeholder = state.currentKm.toGroupedText(),
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done,
            onKeyboardAction = { onAction(KmUpdateAction.OnSaveClick) },
            helperText = state.lastEntry?.let {
                stringResource(Res.string.last_entry, it.km.toGroupedText(), it.date.toShortDateText())
            },
            errorText = when (val error = state.error) {
                null -> null
                KmUpdateError.Missing -> stringResource(Res.string.error_km_missing)
                is KmUpdateError.BelowLastEntry -> stringResource(Res.string.error_km_below_last, error.lastKm.toGroupedText())
            },
            inputTransformation = remember { KmInputTransformation() },
            outputTransformation = rememberGroupedDigitsOutput(),
            modifier = Modifier.focusRequester(focusRequester),
        )
        AppSheetActions {
            AppButton(stringResource(Res.string.cancel), onClick = onDismiss, variant = AppButtonVariant.Text)
            AppButton(
                text = stringResource(Res.string.save),
                onClick = { onAction(KmUpdateAction.OnSaveClick) },
                isLoading = state.isSaving,
            )
        }
    }
}
