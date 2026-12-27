package com.hasancbngl.carreminderapp.feature.settings.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hasancbngl.carreminderapp.core.designsystem.component.AppCard
import com.hasancbngl.carreminderapp.core.designsystem.component.AppFormSection
import com.hasancbngl.carreminderapp.core.designsystem.component.AppScaffold
import com.hasancbngl.carreminderapp.core.designsystem.component.AppSegmentedButtonRow
import com.hasancbngl.carreminderapp.core.designsystem.component.AppSupportingText
import com.hasancbngl.carreminderapp.core.designsystem.component.AppTopAppBar
import com.hasancbngl.carreminderapp.core.designsystem.component.SectionHeader
import com.hasancbngl.carreminderapp.core.designsystem.component.SettingsRow
import com.hasancbngl.carreminderapp.core.designsystem.component.SettingsTimeRow
import com.hasancbngl.carreminderapp.core.designsystem.icon.AppIcons
import com.hasancbngl.carreminderapp.core.designsystem.theme.AppTheme
import com.hasancbngl.carreminderapp.core.domain.settings.AppLanguage
import com.hasancbngl.carreminderapp.core.presentation.util.toGroupedText
import com.hasancbngl.carreminderapp.core.presentation.util.toShortDateText
import com.hasancbngl.carreminderapp.core.presentation.util.toTimeText
import com.hasancbngl.carreminderapp.feature.settings.presentation.generated.resources.*
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SettingsRoot(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SettingsScreen(
        state = state,
        versionName = appVersionName(),
        isDeviceTurkish = isDeviceLanguageTurkish(),
        onAction = viewModel::onAction,
        onBack = onBack,
    )
}

@Composable
fun SettingsScreen(
    state: SettingsState,
    versionName: String,
    isDeviceTurkish: Boolean,
    onAction: (SettingsAction) -> Unit,
    onBack: () -> Unit,
) {
    AppScaffold(
        topBar = {
            AppTopAppBar(
                title = stringResource(Res.string.settings),
                onNavigateBack = onBack,
                backContentDescription = stringResource(Res.string.back),
            )
        },
    ) { padding ->
        if (state.isLoading) return@AppScaffold
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SectionHeader(stringResource(Res.string.section_language))
            AppFormSection {
                val languages = AppLanguage.entries
                AppSegmentedButtonRow(
                    options = languages.map { it.optionText() },
                    selectedIndex = languages.indexOf(state.language),
                    onSelect = { onAction(SettingsAction.OnLanguageSelect(languages[it])) },
                )
                AppSupportingText(
                    stringResource(
                        Res.string.now_showing,
                        state.language.showingText(isDeviceTurkish),
                        stringResource(Res.string.format_sample, 9_400.toGroupedText(), SAMPLE_DATE.toShortDateText()),
                    ),
                )
            }
            SectionHeader(stringResource(Res.string.section_reminders))
            AppCard {
                SettingsTimeRow(
                    title = stringResource(Res.string.notification_time),
                    time = state.notificationTime,
                    timeText = state.notificationTime.toTimeText(),
                    onTimeChange = { onAction(SettingsAction.OnNotificationTimeChange(it)) },
                    subtitle = stringResource(Res.string.notification_time_sub),
                )
                SettingsRow(
                    icon = AppIcons.Calendar,
                    title = stringResource(Res.string.schedule),
                    subtitle = stringResource(Res.string.schedule_sub),
                )
            }
            SectionHeader(stringResource(Res.string.section_about))
            AppCard {
                SettingsRow(
                    icon = AppIcons.Info,
                    title = stringResource(Res.string.app_name),
                    subtitle = stringResource(Res.string.about_sub, versionName),
                )
            }
        }
    }
}

@Composable
private fun AppLanguage.optionText(): String = when (this) {
    AppLanguage.DEVICE -> stringResource(Res.string.language_device)
    AppLanguage.TURKISH -> LANGUAGE_NAME_TURKISH
    AppLanguage.ENGLISH -> LANGUAGE_NAME_ENGLISH
}

/** "Device (English)", "Türkçe", "English". Language names are written in their own language. */
@Composable
private fun AppLanguage.showingText(isDeviceTurkish: Boolean): String = when (this) {
    AppLanguage.DEVICE -> stringResource(
        Res.string.language_device_named,
        if (isDeviceTurkish) LANGUAGE_NAME_TURKISH else LANGUAGE_NAME_ENGLISH,
    )
    AppLanguage.TURKISH -> LANGUAGE_NAME_TURKISH
    AppLanguage.ENGLISH -> LANGUAGE_NAME_ENGLISH
}

private const val LANGUAGE_NAME_TURKISH = "Türkçe"
private const val LANGUAGE_NAME_ENGLISH = "English"
private val SAMPLE_DATE = LocalDate(2027, 3, 14)

@Preview(name = "Settings", widthDp = 360, heightDp = 700)
@Composable
private fun SettingsPreview() = AppTheme {
    SettingsScreen(SettingsState(isLoading = false), "1.0", isDeviceTurkish = false, onAction = {}, onBack = {})
}

@Preview(name = "Türkçe selected · dark", widthDp = 360, heightDp = 700)
@Composable
private fun SettingsTurkishDarkPreview() = AppTheme(darkTheme = true) {
    SettingsScreen(SettingsState(isLoading = false, language = AppLanguage.TURKISH), "1.0", false, {}, {})
}
