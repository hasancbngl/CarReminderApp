package com.hasancbngl.carreminderapp.core.presentation.util

import assertk.assertThat
import assertk.assertions.hasSize
import assertk.assertions.isEmpty
import assertk.assertions.isInstanceOf
import assertk.assertions.isSameInstanceAs
import com.hasancbngl.carreminderapp.core.domain.util.DataError
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.Res
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.error_already_exists
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.error_disk_full
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.error_not_found
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.error_unknown
import kotlin.test.Test

class DataErrorToUiTextTest {

    private fun DataError.resource(): UiText.Resource {
        val uiText = toUiText()
        assertThat(uiText).isInstanceOf<UiText.Resource>()
        return uiText as UiText.Resource
    }

    @Test
    fun `disk full maps to the disk full message`() {
        assertThat(DataError.Local.DISK_FULL.resource().id).isSameInstanceAs(Res.string.error_disk_full)
    }

    @Test
    fun `not found maps to the not found message`() {
        assertThat(DataError.Local.NOT_FOUND.resource().id).isSameInstanceAs(Res.string.error_not_found)
    }

    @Test
    fun `already exists maps to the duplicate plate message`() {
        assertThat(DataError.Local.ALREADY_EXISTS.resource().id).isSameInstanceAs(Res.string.error_already_exists)
    }

    @Test
    fun `unknown maps to the generic message`() {
        assertThat(DataError.Local.UNKNOWN.resource().id).isSameInstanceAs(Res.string.error_unknown)
    }

    @Test
    fun `every local error gets its own message and no format args`() {
        val resources = DataError.Local.entries.map { it.resource() }

        assertThat(resources.map { it.id }.toSet()).hasSize(DataError.Local.entries.size)
        resources.forEach { assertThat(it.args.toList()).isEmpty() }
    }
}
