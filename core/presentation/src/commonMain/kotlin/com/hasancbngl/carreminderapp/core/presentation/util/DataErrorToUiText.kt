package com.hasancbngl.carreminderapp.core.presentation.util

import com.hasancbngl.carreminderapp.core.domain.util.DataError
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.Res
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.error_already_exists
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.error_disk_full
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.error_not_found
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.error_unknown

fun DataError.toUiText(): UiText {
    val id = when (this) {
        DataError.Local.DISK_FULL -> Res.string.error_disk_full
        DataError.Local.NOT_FOUND -> Res.string.error_not_found
        DataError.Local.ALREADY_EXISTS -> Res.string.error_already_exists
        DataError.Local.UNKNOWN -> Res.string.error_unknown
    }
    return UiText.Resource(id)
}
