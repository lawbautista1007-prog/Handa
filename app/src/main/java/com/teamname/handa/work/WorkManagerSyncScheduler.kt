package com.teamname.handa.work

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.teamname.handa.di.ApplicationScope
import com.teamname.handa.domain.repository.ReportRepository
import com.teamname.handa.domain.repository.SyncScheduler
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * WorkManager side of Week 7-8:
 *  - per-report upload chain: UploadPhotoWorker -> UploadReportWorker (unique work upload_{reportId})
 *  - periodic reference data refresh every 6 hours (kept if already scheduled)
 * Network is required for every job, so offline work waits and runs when connectivity returns.
 */
@Singleton
class WorkManagerSyncScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    @ApplicationScope private val appScope: CoroutineScope,
    private val reportRepository: ReportRepository
) : SyncScheduler {

    private val workManager: WorkManager
        get() = WorkManager.getInstance(context)

    override fun scheduleReportUpload(reportId: String) {
        val photoRequest = OneTimeWorkRequestBuilder<UploadPhotoWorker>()
            .setInputData(workDataOf(UploadPhotoWorker.KEY_REPORT_ID to reportId))
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .setRequiresStorageNotLow(true)
                    .build()
            )
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, BACKOFF_SECONDS, TimeUnit.SECONDS)
            .addTag(TAG_REPORT_UPLOAD)
            .build()

        val reportRequest = OneTimeWorkRequestBuilder<UploadReportWorker>()
            .setInputData(workDataOf(UploadReportWorker.KEY_REPORT_ID to reportId))
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, BACKOFF_SECONDS, TimeUnit.SECONDS)
            .addTag(TAG_REPORT_UPLOAD)
            .build()

        workManager
            .beginUniqueWork(uniqueUploadName(reportId), ExistingWorkPolicy.APPEND_OR_REPLACE, photoRequest)
            .then(reportRequest)
            .enqueue()
    }

    override fun schedulePendingUploads() {
        appScope.launch {
            reportRepository.getPendingIds().forEach { reportId -> scheduleReportUpload(reportId) }
        }
    }

    override fun scheduleReferenceRefresh() {
        val request = PeriodicWorkRequestBuilder<RefreshReferenceDataWorker>(6, TimeUnit.HOURS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .setRequiresBatteryNotLow(true)
                    .build()
            )
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, BACKOFF_SECONDS, TimeUnit.SECONDS)
            .build()

        workManager.enqueueUniquePeriodicWork(
            REFRESH_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    companion object {
        const val TAG_REPORT_UPLOAD = "report_upload"
        const val REFRESH_WORK_NAME = "refresh_reference_data"
        private const val BACKOFF_SECONDS = 15L

        fun uniqueUploadName(reportId: String) = "upload_$reportId"
    }
}
