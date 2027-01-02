package com.teamname.handa.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.teamname.handa.data.local.entity.IncidentReportEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface IncidentReportDao {

    /** Active reports: soft-deleted rows (PENDING_DELETE) are hidden from the list. */
    @Query("SELECT * FROM incident_reports WHERE sync_status != 'PENDING_DELETE' ORDER BY createdAt DESC")
    fun observeActive(): Flow<List<IncidentReportEntity>>

    @Query("SELECT * FROM incident_reports WHERE id = :id")
    fun observeById(id: String): Flow<IncidentReportEntity?>

    @Query("SELECT * FROM incident_reports WHERE id = :id")
    suspend fun getById(id: String): IncidentReportEntity?

    @Upsert
    suspend fun upsert(report: IncidentReportEntity)

    @Query("UPDATE incident_reports SET sync_status = 'PENDING_DELETE', updatedAt = :now WHERE id = :id")
    suspend fun markPendingDelete(id: String, now: Long)

    @Query("UPDATE incident_reports SET sync_status = 'SYNCED', photoRemoteUrl = :photoRemoteUrl, updatedAt = :now WHERE id = :id")
    suspend fun markSynced(id: String, photoRemoteUrl: String?, now: Long)

    @Query("DELETE FROM incident_reports WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM incident_reports WHERE sync_status IN ('PENDING_UPLOAD', 'PENDING_DELETE') ORDER BY createdAt")
    fun observePending(): Flow<List<IncidentReportEntity>>

    @Query("SELECT COUNT(*) FROM incident_reports WHERE sync_status IN ('PENDING_UPLOAD', 'PENDING_DELETE')")
    fun observePendingCount(): Flow<Int>

    @Query("SELECT id FROM incident_reports WHERE sync_status IN ('PENDING_UPLOAD', 'PENDING_DELETE') ORDER BY createdAt")
    suspend fun getPendingIds(): List<String>
}
