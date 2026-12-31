package com.hasancbngl.carreminderapp.feature.onboarding.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hasancbngl.carreminderapp.core.designsystem.component.AppButton
import com.hasancbngl.carreminderapp.core.designsystem.component.AppButtonSize
import com.hasancbngl.carreminderapp.core.designsystem.component.AppButtonVariant
import com.hasancbngl.carreminderapp.core.designsystem.component.AppPageIndicator
import com.hasancbngl.carreminderapp.core.designsystem.component.AppScaffold
import com.hasancbngl.carreminderapp.core.designsystem.theme.AppTheme
import com.hasancbngl.carreminderapp.feature.onboarding.presentation.generated.resources.Res
import com.hasancbngl.carreminderapp.feature.onboarding.presentation.generated.resources.get_started
import com.hasancbngl.carreminderapp.feature.onboarding.presentation.generated.resources.next
import com.hasancbngl.carreminderapp.feature.onboarding.presentation.generated.resources.page_of
import com.hasancbngl.carreminderapp.feature.onboarding.presentation.generated.resources.skip
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun OnboardingRoot(viewModel: OnboardingViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    OnboardingScreen(state = state, onAction = viewModel::onAction)
}

/**
 * Four swipeable pages. Skip (hidden on the last page) jumps to the last page; the footer shows
 * the page dots and Next, and on the last page a full-width Get started.
 */
@Composable
fun OnboardingScreen(
    state: OnboardingState,
    onAction: (OnboardingAction) -> Unit,
    initialPage: Int = 0,
) {
    val pagerState = rememberPagerState(initialPage = initialPage) { ONBOARDING_PAGE_COUNT }
    val scope = rememberCoroutineScope()
    val isLastPage by remember { derivedStateOf { pagerState.currentPage == ONBOARDING_PAGE_COUNT - 1 } }
    AppScaffold { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            Column(modifier = Modifier.widthIn(max = 560.dp).fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (!isLastPage) {
                        AppButton(
                            text = stringResource(Res.string.skip),
                            onClick = { scope.goTo(pagerState, ONBOARDING_PAGE_COUNT - 1) },
                            variant = AppButtonVariant.Text,
                        )
                    }
                }
                HorizontalPager(state = pagerState, modifier = Modifier.weight(1f).fillMaxWidth()) { page ->
                    OnboardingPageContent(page)
                }
                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 76.dp).padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (isLastPage) {
                        AppButton(
                            text = stringResource(Res.string.get_started),
                            onClick = { onAction(OnboardingAction.OnGetStartedClick) },
                            size = AppButtonSize.Large,
                            fullWidth = true,
                            isLoading = state.isFinishing,
                        )
                    } else {
                        AppPageIndicator(
                            pageCount = ONBOARDING_PAGE_COUNT,
                            currentPage = pagerState.currentPage,
                            onDotClick = { scope.goTo(pagerState, it) },
                            dotContentDescription = { stringResource(Res.string.page_of, it + 1, ONBOARDING_PAGE_COUNT) },
                        )
                        AppButton(
                            text = stringResource(Res.string.next),
                            onClick = { scope.goTo(pagerState, pagerState.currentPage + 1) },
                            size = AppButtonSize.Large,
                        )
                    }
                }
            }
        }
    }
}

private fun CoroutineScope.goTo(pagerState: PagerState, page: Int) {
    launch { pagerState.animateScrollToPage(page.coerceIn(0, ONBOARDING_PAGE_COUNT - 1)) }
}

@Preview(name = "First page", widthDp = 390, heightDp = 844) @Composable
private fun OnboardingFirstPagePreview() = AppTheme { OnboardingScreen(OnboardingState(), onAction = {}) }

@Preview(name = "Last page", widthDp = 390, heightDp = 844) @Composable
private fun OnboardingLastPagePreview() = AppTheme { OnboardingScreen(OnboardingState(), onAction = {}, initialPage = 3) }

@Preview(name = "Last page · finishing · dark", widthDp = 390, heightDp = 844) @Composable
private fun OnboardingFinishingPreview() = AppTheme(darkTheme = true) {
    OnboardingScreen(OnboardingState(isFinishing = true), onAction = {}, initialPage = 3)
}

@Preview(name = "Tablet", widthDp = 840, heightDp = 1000) @Composable
private fun OnboardingTabletPreview() = AppTheme { OnboardingScreen(OnboardingState(), onAction = {}) }
