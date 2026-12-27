package com.hasancbngl.carreminderapp.core.presentation.snackbar

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.Res
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.snackbar_undo
import com.hasancbngl.carreminderapp.core.presentation.util.ObserveAsEvents
import com.hasancbngl.carreminderapp.core.presentation.util.UiText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

/**
 * A snackbar message. [undo] is offered as the "Undo" action; it runs in the app scope, so it
 * still works after the screen that sent the message is gone.
 */
class SnackbarMessage(
    val text: UiText,
    val undo: (suspend () -> Unit)? = null,
)

/**
 * App-wide queue of snackbar messages. A screen sends a message and may close right away: the
 * screen shown next (the one that is STARTED) picks it up and shows it.
 */
class SnackbarController(
    private val appScope: CoroutineScope,
) {
    private val channel = Channel<SnackbarMessage>(Channel.BUFFERED)
    val messages: Flow<SnackbarMessage> = channel.receiveAsFlow()

    fun show(message: SnackbarMessage) {
        channel.trySend(message)
    }

    /** Runs the message's undo in the app scope. */
    fun undo(message: SnackbarMessage) {
        val undo = message.undo ?: return
        appScope.launch { undo() }
    }
}

/** Shows the controller's messages in [hostState] while the calling screen is STARTED. */
@Composable
fun ObserveSnackbars(controller: SnackbarController, hostState: SnackbarHostState) {
    val scope = rememberCoroutineScope()
    ObserveAsEvents(controller.messages, key1 = hostState) { message ->
        scope.launch {
            hostState.currentSnackbarData?.dismiss()
            val result = hostState.showSnackbar(
                message = message.text.asStringAsync(),
                actionLabel = if (message.undo != null) getString(Res.string.snackbar_undo) else null,
                duration = SnackbarDuration.Short,
            )
            if (result == SnackbarResult.ActionPerformed) controller.undo(message)
        }
    }
}
