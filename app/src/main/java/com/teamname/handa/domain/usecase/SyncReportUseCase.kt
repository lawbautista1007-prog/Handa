package com.teamname.handa.domain.usecase

import com.teamname.handa.domain.model.SyncStatus
import com.teamname.handa.domain.repository.ReportRemoteDataSource
import com.teamname.handa.domain.repository.ReportRepository
import javax.inject.Inject

/**
 * One sync step for one report, called by the upload worker:
 *  - PENDING_UPLOAD: push the document (photo URL already uploaded), then mark it SYNCED.
 *  - PENDING_DELETE: delete it remotely, then remove the local row.
 *  - SYNCED: nothing to do.
 * Exceptions bubble up so the worker can retry with backoff.
 */
class SyncReportUseCase @Inject constructor(
    private val repository: ReportRepository,
    private val remote: ReportRemoteDataSource
) {
    suspend operator fun invoke(reportId: String, uploadedPhotoUrl: String? = null) {
        val report = repository.getReport(reportId) ?: return
        when (report.syncStatus) {
            SyncStatus.PENDING_UPLOAD -> {
                val photoUrl = uploadedPhotoUrl ?: report.photoRemoteUrl
                remote.pushReport(report, photoUrl)
                repository.markSynced(report.id, photoUrl, System.currentTimeMillis())
            }
            SyncStatus.PENDING_DELETE -> {
                remote.deleteReport(report.id)
                repository.remove(report.id)
            }
            SyncStatus.SYNCED -> Unit
        }
    }
}

/** Pulls fresh reference data into Room. Empty remote answers keep the cached copy. */
class RefreshReferenceDataUseCase @Inject constructor(
    private val centerRepository: com.teamname.handa.domain.repository.EvacuationCenterRepository,
    private val hotlineRepository: com.teamname.handa.domain.repository.HotlineRepository,
    private val remote: com.teamname.handa.domain.repository.ReferenceDataRemoteDataSource
) {
    suspend operator fun invoke() {
        val centers = remote.fetchEvacuationCenters()
        if (centers.isNotEmpty()) centerRepository.replaceAll(centers)
        val hotlines = remote.fetchHotlines()
        if (hotlines.isNotEmpty()) hotlineRepository.replaceAll(hotlines)
    }
}
