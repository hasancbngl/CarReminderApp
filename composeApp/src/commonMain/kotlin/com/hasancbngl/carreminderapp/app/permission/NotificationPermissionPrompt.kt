package com.hasancbngl.carreminderapp.app.permission

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.hasancbngl.carreminderapp.app.AppAction
import com.hasancbngl.carreminderapp.app.AppState
import com.hasancbngl.carreminderapp.composeapp.generated.resources.Res
import com.hasancbngl.carreminderapp.composeapp.generated.resources.rationale_body
import com.hasancbngl.carreminderapp.composeapp.generated.resources.rationale_continue
import com.hasancbngl.carreminderapp.composeapp.generated.resources.rationale_not_now
import com.hasancbngl.carreminderapp.composeapp.generated.resources.rationale_title
import com.hasancbngl.carreminderapp.core.designsystem.component.AppAlertDialog
import com.hasancbngl.carreminderapp.core.designsystem.icon.AppIcons
import com.hasancbngl.carreminderapp.core.presentation.util.toTimeText
import org.jetbrains.compose.resources.stringResource

/**
 * First launch: the "Get reminders?" rationale, then the system prompt. Asked once; when the OS
 * needs no prompt the step is skipped silently.
 */
@Composable
internal fun NotificationPermissionPrompt(state: AppState, onAction: (AppAction) -> Unit) {
    val requester = rememberNotificationPermissionRequester { granted ->
        onAction(AppAction.OnPermissionResult(granted))
    }
    if (!state.showRationale) return
    if (!requester.isPromptNeeded) {
        LaunchedEffect(Unit) { onAction(AppAction.OnPermissionNotNeeded) }
        return
    }
    AppAlertDialog(
        icon = AppIcons.Bell,
        title = stringResource(Res.string.rationale_title),
        text = stringResource(Res.string.rationale_body, state.notificationTime.toTimeText()),
        confirmText = stringResource(Res.string.rationale_continue),
        onConfirm = {
            onAction(AppAction.OnRationaleContinue)
            requester.request()
        },
        dismissText = stringResource(Res.string.rationale_not_now),
        onDismiss = { onAction(AppAction.OnRationaleNotNow) },
    )
}
