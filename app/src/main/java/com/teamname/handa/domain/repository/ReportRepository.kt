package com.teamname.handa.domain.repository

import com.teamname.handa.domain.model.IncidentReport
import kotlinx.coroutines.flow.Flow

interface ReportRepository {
    /** Reports that are not marked for deletion, newest first. */
    fun observeReports(): Flow<List<IncidentReport>>

    fun observeReport(id: String): Flow<IncidentReport?>

    suspend fun getReport(id: String): IncidentReport?

    /** Saves a new report. It starts as PENDING_UPLOAD. */
    suspend fun create(report: IncidentReport)

    /** Soft-deletes a report locally: it is hidden from the list and removed remotely on sync. */
    suspend fun deleteOwn(id: String)

    /** Marks a report as uploaded and stores the remote photo URL, if any. */
    suspend fun markSynced(id: String, photoRemoteUrl: String?, now: Long)

    /** Removes the local row after the remote delete succeeded. */
    suspend fun remove(id: String)

    /** Reports waiting to upload or waiting to be deleted remotely. */
    fun observePending(): Flow<List<IncidentReport>>

    fun observePendingCount(): Flow<Int>

    suspend fun getPendingIds(): List<String>
}
