package com.teamname.handa.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.teamname.handa.domain.usecase.SyncReportUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * Second link of the upload chain. Writes the report document with the photo URL from
 * UploadPhotoWorker, or deletes the document when the report was soft-deleted.
 */
@HiltWorker
class UploadReportWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val syncReport: SyncReportUseCase
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val reportId = inputData.getString(UploadPhotoWorker.KEY_REPORT_ID) ?: return Result.failure()
        val photoUrl = inputData.getString(UploadPhotoWorker.KEY_PHOTO_URL)
        return try {
            syncReport(reportId, photoUrl)
            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < MAX_ATTEMPTS) Result.retry() else Result.failure()
        }
    }

    companion object {
        const val KEY_REPORT_ID = UploadPhotoWorker.KEY_REPORT_ID
        const val MAX_ATTEMPTS = 5
    }
}
