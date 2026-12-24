package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import com.hasancbngl.carreminderapp.core.designsystem.theme.tabularNums

/** Row title: 500 15/20 (`.row .title`, `.hist .title`). */
@Composable
internal fun rowTitleStyle(): TextStyle =
    MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp, lineHeight = 20.sp, letterSpacing = 0.sp)

/** Row secondary text: 400 13/18 with tabular figures (`.row .sub`, `.hist .meta`). */
@Composable
internal fun rowSubtitleStyle(): TextStyle =
    MaterialTheme.typography.bodySmall.copy(letterSpacing = 0.sp).tabularNums()
