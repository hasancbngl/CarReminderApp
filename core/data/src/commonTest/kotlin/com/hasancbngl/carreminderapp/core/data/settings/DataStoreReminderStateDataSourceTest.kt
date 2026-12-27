package com.hasancbngl.carreminderapp.core.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import com.hasancbngl.carreminderapp.core.data.reminder.DataStoreReminderStateDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.time.Instant

class DataStoreReminderStateDataSourceTest {

    private class MemoryStore : DataStore<Preferences> {
        val state = MutableStateFlow(emptyPreferences())
        override val data: Flow<Preferences> get() = state
        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
            transform(state.value).also { state.value = it }
    }

    @Test
    fun sentAlertsAccumulateAndAnEmptyAddChangesNothing() = runTest {
        val source = DataStoreReminderStateDataSource(MemoryStore())
        assertThat(source.observeSentOilAlerts().first()).isEmpty()

        source.addSentOilAlerts(mapOf("oil-1-84000" to Instant.fromEpochMilliseconds(1)))
        source.addSentOilAlerts(mapOf("oil-2-10000" to Instant.fromEpochMilliseconds(2), "oil-1-84000" to Instant.fromEpochMilliseconds(3)))
        source.addSentOilAlerts(emptyMap())

        assertThat(source.observeSentOilAlerts().first()).isEqualTo(
            mapOf("oil-1-84000" to Instant.fromEpochMilliseconds(3), "oil-2-10000" to Instant.fromEpochMilliseconds(2)),
        )
    }

    @Test
    fun malformedStoredValuesAreIgnored() = runTest {
        val store = MemoryStore()
        store.state.value = emptyPreferences().toMutablePreferences().apply {
            this[androidx.datastore.preferences.core.stringSetPreferencesKey("sent_oil_alerts")] =
                setOf("no-separator", "|123", "oil-1-1|notanumber", "oil-1-2|42")
        }

        assertThat(DataStoreReminderStateDataSource(store).observeSentOilAlerts().first())
            .isEqualTo(mapOf("oil-1-2" to Instant.fromEpochMilliseconds(42)))
    }
}
