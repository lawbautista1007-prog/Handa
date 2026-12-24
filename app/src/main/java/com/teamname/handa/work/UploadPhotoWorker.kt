package com.teamname.handa.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.teamname.handa.domain.usecase.UploadPhotoUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * First link of the upload chain. Uploads the report photo (if any) and passes the remote URL
 * to UploadReportWorker. Runs only when the network is connected and storage is not low.
 */
@HiltWorker
class UploadPhotoWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val uploadPhoto: UploadPhotoUseCase
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val reportId = inputData.getString(KEY_REPORT_ID) ?: return Result.failure()
        return try {
            val photoUrl = uploadPhoto(reportId)
            val output = if (photoUrl != null) workDataOf(KEY_PHOTO_URL to photoUrl) else Data.EMPTY
            Result.success(output)
        } catch (e: Exception) {
            if (runAttemptCount < MAX_ATTEMPTS) Result.retry() else Result.failure()
        }
    }

    companion object {
        const val KEY_REPORT_ID = "reportId"
        const val KEY_PHOTO_URL = "photoUrl"
        const val MAX_ATTEMPTS = 3
    }
}
