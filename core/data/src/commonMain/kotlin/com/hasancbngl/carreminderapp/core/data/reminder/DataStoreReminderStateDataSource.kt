package com.hasancbngl.carreminderapp.core.data.reminder

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import co.touchlab.kermit.Logger
import com.hasancbngl.carreminderapp.core.domain.reminder.ReminderStateLocalDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlin.time.Instant

/** Stored next to the settings, in the same DataStore file. */
class DataStoreReminderStateDataSource(
    private val dataStore: DataStore<Preferences>,
) : ReminderStateLocalDataSource {

    override fun observeSentOilAlerts(): Flow<Map<String, Instant>> = dataStore.data
        .catch { e ->
            Logger.e(e) { "Reading reminder state failed" }
            emit(emptyPreferences())
        }
        .map { prefs -> prefs[SENT_OIL_ALERTS].orEmpty().mapNotNull(::decode).toMap() }
        .distinctUntilChanged()

    override suspend fun addSentOilAlerts(alerts: Map<String, Instant>) {
        if (alerts.isEmpty()) return
        dataStore.edit { prefs ->
            val kept = prefs[SENT_OIL_ALERTS].orEmpty().filter { decode(it)?.first !in alerts.keys }
            prefs[SENT_OIL_ALERTS] = kept.toSet() + alerts.map { (key, at) -> "$key$SEPARATOR${at.toEpochMilliseconds()}" }
        }
    }

    private companion object {
        val SENT_OIL_ALERTS = stringSetPreferencesKey("sent_oil_alerts")
        const val SEPARATOR = '|'

        /** "<key>|<epoch millis>"; anything else is ignored. */
        fun decode(value: String): Pair<String, Instant>? {
            val key = value.substringBeforeLast(SEPARATOR, missingDelimiterValue = "")
            val millis = value.substringAfterLast(SEPARATOR).toLongOrNull()
            if (key.isEmpty() || millis == null) return null
            return key to Instant.fromEpochMilliseconds(millis)
        }
    }
}
