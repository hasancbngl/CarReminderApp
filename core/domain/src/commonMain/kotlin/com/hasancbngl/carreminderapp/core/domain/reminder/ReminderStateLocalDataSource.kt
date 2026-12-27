package com.hasancbngl.carreminderapp.core.domain.reminder

import kotlinx.coroutines.flow.Flow
import kotlin.time.Instant

/**
 * Remembers which oil km alerts (see [oilAlertKey]) were scheduled and when they fire, so each
 * alert goes out once per oil change cycle.
 */
interface ReminderStateLocalDataSource {
    fun observeSentOilAlerts(): Flow<Map<String, Instant>>

    suspend fun addSentOilAlerts(alerts: Map<String, Instant>)
}
