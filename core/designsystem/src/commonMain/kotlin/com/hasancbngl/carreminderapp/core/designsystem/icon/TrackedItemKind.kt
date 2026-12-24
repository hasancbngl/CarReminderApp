package com.hasancbngl.carreminderapp.core.designsystem.icon

import androidx.compose.ui.graphics.vector.ImageVector

/** The five tracked items, as the design system draws them (ui.js `ITEM_ICON`). */
enum class TrackedItemKind { Insurance, Kasko, Inspection, Oil, Mtv }

val TrackedItemKind.icon: ImageVector
    get() = when (this) {
        TrackedItemKind.Insurance -> AppIcons.Shield
        TrackedItemKind.Kasko -> AppIcons.ShieldPlus
        TrackedItemKind.Inspection -> AppIcons.Clip
        TrackedItemKind.Oil -> AppIcons.Drop
        TrackedItemKind.Mtv -> AppIcons.Receipt
    }
