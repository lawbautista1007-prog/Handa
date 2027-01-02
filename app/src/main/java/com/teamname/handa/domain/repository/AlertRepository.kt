package com.teamname.handa.domain.repository

import com.teamname.handa.domain.model.Alert
import kotlinx.coroutines.flow.Flow

interface AlertRepository {
    /** All saved alerts, newest first. */
    fun observeAlerts(): Flow<List<Alert>>

    fun observeAlert(id: String): Flow<Alert?>

    suspend fun markRead(id: String)

    /** Used by the FCM service (Week 9-10) to persist an incoming alert before it is shown. */
    suspend fun insert(alert: Alert)
}
