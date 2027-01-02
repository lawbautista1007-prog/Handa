package com.teamname.handa.data.remote

import com.teamname.handa.di.IoDispatcher
import com.teamname.handa.domain.model.IncidentReport
import com.teamname.handa.domain.repository.ReportRemoteDataSource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Development fallback used when there is no Firebase project (no google-services.json).
 * It simulates the upload so the offline -> sync queue -> synced flow can be demonstrated.
 */
class DevReportRemoteDataSource @Inject constructor(
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ReportRemoteDataSource {

    override suspend fun uploadPhoto(reportId: String, localPath: String): String =
        withContext(ioDispatcher) {
            delay(300)
            "dev://reports/$reportId/photo.jpg"
        }

    override suspend fun pushReport(report: IncidentReport, photoRemoteUrl: String?) {
        withContext(ioDispatcher) { delay(400) }
    }

    override suspend fun deleteReport(reportId: String) {
        withContext(ioDispatcher) { delay(200) }
    }
}
