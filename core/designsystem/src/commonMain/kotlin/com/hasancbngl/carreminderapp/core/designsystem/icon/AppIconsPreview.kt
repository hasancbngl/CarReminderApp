package com.hasancbngl.carreminderapp.core.designsystem.icon

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hasancbngl.carreminderapp.core.designsystem.theme.AppTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IconGallery() {
    FlowRow(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        AppIcons.all.forEach { icon ->
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(name = "Icons · light", widthDp = 360)
@Composable
private fun AppIconsLightPreview() {
    AppTheme(darkTheme = false) { IconGallery() }
}

@Preview(name = "Icons · dark", widthDp = 360)
@Composable
private fun AppIconsDarkPreview() {
    AppTheme(darkTheme = true) { IconGallery() }
}
