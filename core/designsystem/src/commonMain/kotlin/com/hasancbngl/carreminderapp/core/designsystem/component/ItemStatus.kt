package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.hasancbngl.carreminderapp.core.designsystem.theme.AppTheme

/** The three statuses every tracked item shows (Foundations · Status rules). */
enum class ItemStatus { Ok, DueSoon, Overdue }

internal val ItemStatus.containerColor: Color
    @Composable @ReadOnlyComposable get() = when (this) {
        ItemStatus.Ok -> AppTheme.colors.statusOkContainer
        ItemStatus.DueSoon -> AppTheme.colors.statusSoonContainer
        ItemStatus.Overdue -> AppTheme.colors.statusOverContainer
    }

internal val ItemStatus.contentColor: Color
    @Composable @ReadOnlyComposable get() = when (this) {
        ItemStatus.Ok -> AppTheme.colors.statusOkOn
        ItemStatus.DueSoon -> AppTheme.colors.statusSoonOn
        ItemStatus.Overdue -> AppTheme.colors.statusOverOn
    }
