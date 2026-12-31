package com.hasancbngl.carreminderapp.feature.onboarding.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hasancbngl.carreminderapp.core.designsystem.component.AppCard
import com.hasancbngl.carreminderapp.core.designsystem.component.AppCardTone
import com.hasancbngl.carreminderapp.core.designsystem.component.AppDivider
import com.hasancbngl.carreminderapp.core.designsystem.component.AppIconTile
import com.hasancbngl.carreminderapp.core.designsystem.component.IllustrationCarCard
import com.hasancbngl.carreminderapp.core.designsystem.component.IllustrationChip
import com.hasancbngl.carreminderapp.core.designsystem.component.IllustrationRow
import com.hasancbngl.carreminderapp.core.designsystem.component.ItemStatus
import com.hasancbngl.carreminderapp.core.designsystem.component.NotificationPreview
import com.hasancbngl.carreminderapp.core.designsystem.component.OnboardingPage
import com.hasancbngl.carreminderapp.core.designsystem.icon.AppIcons
import com.hasancbngl.carreminderapp.core.designsystem.icon.TrackedItemKind
import com.hasancbngl.carreminderapp.core.designsystem.theme.AppTheme
import com.hasancbngl.carreminderapp.core.domain.tracking.TrackedItemType
import com.hasancbngl.carreminderapp.core.presentation.tracking.daysChipText
import com.hasancbngl.carreminderapp.core.presentation.tracking.titleText
import com.hasancbngl.carreminderapp.core.presentation.tracking.toKind
import com.hasancbngl.carreminderapp.core.presentation.util.toShortDateText
import com.hasancbngl.carreminderapp.core.presentation.util.toTimeText
import com.hasancbngl.carreminderapp.feature.onboarding.presentation.generated.resources.Res
import com.hasancbngl.carreminderapp.feature.onboarding.presentation.generated.resources.app_name
import com.hasancbngl.carreminderapp.feature.onboarding.presentation.generated.resources.items_body
import com.hasancbngl.carreminderapp.feature.onboarding.presentation.generated.resources.items_title
import com.hasancbngl.carreminderapp.feature.onboarding.presentation.generated.resources.mark_done
import com.hasancbngl.carreminderapp.feature.onboarding.presentation.generated.resources.notif_due_body_ends
import com.hasancbngl.carreminderapp.feature.onboarding.presentation.generated.resources.notif_due_title
import com.hasancbngl.carreminderapp.feature.onboarding.presentation.generated.resources.notif_km_body
import com.hasancbngl.carreminderapp.feature.onboarding.presentation.generated.resources.notif_km_title
import com.hasancbngl.carreminderapp.feature.onboarding.presentation.generated.resources.remind_body
import com.hasancbngl.carreminderapp.feature.onboarding.presentation.generated.resources.remind_title
import com.hasancbngl.carreminderapp.feature.onboarding.presentation.generated.resources.sample_car
import com.hasancbngl.carreminderapp.feature.onboarding.presentation.generated.resources.sample_car_short
import com.hasancbngl.carreminderapp.feature.onboarding.presentation.generated.resources.sample_plate
import com.hasancbngl.carreminderapp.feature.onboarding.presentation.generated.resources.status_body
import com.hasancbngl.carreminderapp.feature.onboarding.presentation.generated.resources.status_title
import com.hasancbngl.carreminderapp.feature.onboarding.presentation.generated.resources.welcome_body
import com.hasancbngl.carreminderapp.feature.onboarding.presentation.generated.resources.welcome_title
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** The four carousel pages of design/system/splash.html · A. */
internal const val ONBOARDING_PAGE_COUNT = 4

// Fixed sample dates for the illustrations (formatted per language, never "today").
private val SampleDue = LocalDate(2027, 3, 14)
private val SampleNextDue = LocalDate(2028, 3, 14)
private val SampleInspection = LocalDate(2027, 8, 20)
private val ReminderTime = LocalTime(10, 0)

@Composable
internal fun OnboardingPageContent(page: Int, modifier: Modifier = Modifier) {
    when (page) {
        0 -> WelcomePage(modifier)
        1 -> ItemsPage(modifier)
        2 -> StatusPage(modifier)
        else -> RemindersPage(modifier)
    }
}

@Composable
private fun WelcomePage(modifier: Modifier) {
    OnboardingPage(
        title = stringResource(Res.string.welcome_title),
        body = stringResource(Res.string.welcome_body),
        modifier = modifier,
    ) {
        AppIconTile()
        IllustrationCarCard(
            plate = stringResource(Res.string.sample_plate),
            name = stringResource(Res.string.sample_car),
            kind = TrackedItemKind.Oil,
            status = ItemStatus.DueSoon,
            title = TrackedItemType.OIL_CHANGE.titleText(),
            subtitle = SampleDue.toShortDateText(),
            chipText = daysChipText(5),
        )
    }
}

@Composable
private fun ItemsPage(modifier: Modifier) {
    OnboardingPage(
        title = stringResource(Res.string.items_title),
        body = stringResource(Res.string.items_body),
        modifier = modifier,
    ) {
        AppCard(tone = AppCardTone.Raised) {
            TrackedItemType.entries.forEachIndexed { index, type ->
                if (index > 0) AppDivider()
                IllustrationRow(kind = type.toKind(), status = ItemStatus.Ok, title = type.titleText(), showCheck = true)
            }
        }
    }
}

@Composable
private fun StatusPage(modifier: Modifier) {
    OnboardingPage(
        title = stringResource(Res.string.status_title),
        body = stringResource(Res.string.status_body),
        modifier = modifier,
    ) {
        val insurance = TrackedItemType.INSURANCE.titleText()
        AppCard(tone = AppCardTone.Raised) {
            IllustrationRow(TrackedItemKind.Insurance, ItemStatus.Overdue, insurance, chipText = daysChipText(-3))
            AppDivider()
            IllustrationRow(TrackedItemKind.Oil, ItemStatus.DueSoon, TrackedItemType.OIL_CHANGE.titleText(), chipText = daysChipText(5))
            AppDivider()
            IllustrationRow(
                kind = TrackedItemKind.Inspection,
                status = ItemStatus.Ok,
                title = TrackedItemType.VEHICLE_INSPECTION.titleText(),
                subtitle = SampleInspection.toShortDateText(),
                actionLabel = stringResource(Res.string.mark_done),
            )
        }
        IllustrationChip(
            text = insurance,
            icon = AppIcons.Check,
            mutedText = "${SampleDue.toShortDateText()} →",
            trailingText = SampleNextDue.toShortDateText(),
            pill = true,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RemindersPage(modifier: Modifier) {
    OnboardingPage(
        title = stringResource(Res.string.remind_title),
        body = stringResource(Res.string.remind_body),
        modifier = modifier,
    ) {
        val appName = stringResource(Res.string.app_name)
        val time = ReminderTime.toTimeText()
        val insurance = TrackedItemType.INSURANCE.titleText()
        NotificationPreview(
            appName = appName,
            title = pluralStringResource(Res.plurals.notif_due_title, 7, insurance, 7),
            body = stringResource(
                Res.string.notif_due_body_ends,
                stringResource(Res.string.sample_plate),
                stringResource(Res.string.sample_car_short),
                SampleDue.toShortDateText(),
            ),
            time = time,
        )
        NotificationPreview(
            appName = appName,
            title = stringResource(Res.string.notif_km_title),
            body = stringResource(Res.string.notif_km_body),
            time = time,
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(14, 7, 3).forEach { IllustrationChip(text = daysChipText(it), icon = AppIcons.Bell) }
            IllustrationChip(text = time, icon = AppIcons.Clock)
        }
    }
}

@Preview(name = "Page 1 · Welcome", widthDp = 390, heightDp = 700) @Composable
private fun WelcomePagePreview() = AppTheme { OnboardingPageContent(0) }

@Preview(name = "Page 2 · Items", widthDp = 390, heightDp = 700) @Composable
private fun ItemsPagePreview() = AppTheme { OnboardingPageContent(1) }

@Preview(name = "Page 3 · Status", widthDp = 390, heightDp = 700) @Composable
private fun StatusPagePreview() = AppTheme { OnboardingPageContent(2) }

@Preview(name = "Page 4 · Reminders", widthDp = 390, heightDp = 700) @Composable
private fun RemindersPagePreview() = AppTheme { OnboardingPageContent(3) }

@Preview(name = "Page 4 · Reminders · dark", widthDp = 390, heightDp = 700) @Composable
private fun RemindersPageDarkPreview() = AppTheme(darkTheme = true) { OnboardingPageContent(3) }
