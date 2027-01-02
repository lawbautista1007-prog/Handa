package com.teamname.handa.domain.usecase

import com.teamname.handa.domain.model.IncidentReport
import com.teamname.handa.domain.model.ReportCategory
import com.teamname.handa.domain.model.ReportStatus
import com.teamname.handa.domain.model.SyncStatus
import com.teamname.handa.domain.repository.ReportRepository
import com.teamname.handa.domain.repository.SessionProvider
import com.teamname.handa.domain.repository.SyncScheduler
import java.util.UUID
import javax.inject.Inject

data class CreateReportInput(
    val category: ReportCategory,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val photoLocalPath: String? = null
)

/**
 * Creates an incident report that works offline:
 * it is stored in Room as PENDING_UPLOAD and a constrained WorkManager job is enqueued,
 * so the upload happens by itself once the network returns.
 */
class CreateReportUseCase @Inject constructor(
    private val repository: ReportRepository,
    private val session: SessionProvider,
    private val scheduler: SyncScheduler
) {
    suspend operator fun invoke(input: CreateReportInput): IncidentReport {
        val now = System.currentTimeMillis()
        val report = IncidentReport(
            id = UUID.randomUUID().toString(),
            ownerId = session.currentUserId(),
            barangayId = session.currentBarangayId(),
            category = input.category,
            description = input.description.trim(),
            latitude = input.latitude,
            longitude = input.longitude,
            photoLocalPath = input.photoLocalPath,
            status = ReportStatus.SUBMITTED,
            createdAt = now,
            updatedAt = now,
            syncStatus = SyncStatus.PENDING_UPLOAD
        )
        repository.create(report)
        scheduler.scheduleReportUpload(report.id)
        return report
    }
}

/** Soft-deletes a report. The row stays as PENDING_DELETE until the remote delete succeeds. */
class DeleteReportUseCase @Inject constructor(
    private val repository: ReportRepository,
    private val scheduler: SyncScheduler
) {
    suspend operator fun invoke(reportId: String) {
        repository.deleteOwn(reportId)
        scheduler.scheduleReportUpload(reportId)
    }
}

class ObserveReportsUseCase @Inject constructor(
    private val repository: ReportRepository
) {
    operator fun invoke() = repository.observeReports()
}

class GetReportUseCase @Inject constructor(
    private val repository: ReportRepository
) {
    operator fun invoke(id: String) = repository.observeReport(id)
}

class GetPendingSyncCountUseCase @Inject constructor(
    private val repository: ReportRepository
) {
    operator fun invoke() = repository.observePendingCount()
}

class GetPendingSyncItemsUseCase @Inject constructor(
    private val repository: ReportRepository
) {
    operator fun invoke() = repository.observePending()
}

class SyncNowUseCase @Inject constructor(
    private val scheduler: SyncScheduler
) {
    operator fun invoke() = scheduler.schedulePendingUploads()
}

class ObserveNetworkUseCase @Inject constructor(
    private val networkMonitor: com.teamname.handa.domain.repository.NetworkMonitor
) {
    operator fun invoke() = networkMonitor.isOnline
}
