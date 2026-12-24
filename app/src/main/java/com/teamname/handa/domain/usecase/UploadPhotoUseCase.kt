package com.teamname.handa.domain.usecase

import com.teamname.handa.domain.model.SyncStatus
import com.teamname.handa.domain.repository.ReportRemoteDataSource
import com.teamname.handa.domain.repository.ReportRepository
import javax.inject.Inject

/**
 * Uploads the local photo of a report (if it has one) and returns the remote URL.
 * Returns the already known URL when there is nothing new to upload.
 */
class UploadPhotoUseCase @Inject constructor(
    private val repository: ReportRepository,
    private val remote: ReportRemoteDataSource
) {
    suspend operator fun invoke(reportId: String): String? {
        val report = repository.getReport(reportId) ?: return null
        if (report.syncStatus != SyncStatus.PENDING_UPLOAD) return report.photoRemoteUrl
        if (report.photoRemoteUrl != null) return report.photoRemoteUrl
        val localPath = report.photoLocalPath ?: return null
        return remote.uploadPhoto(report.id, localPath)
    }
}
