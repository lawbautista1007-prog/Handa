package com.teamname.handa.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.teamname.handa.domain.usecase.RefreshReferenceDataUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * Periodic (every 6 hours) refresh of evacuation centers and hotlines.
 * Needs a connection and a battery that is not low; retries with exponential backoff.
 */
@HiltWorker
class RefreshReferenceDataWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val refreshReferenceData: RefreshReferenceDataUseCase
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            refreshReferenceData()
            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < MAX_ATTEMPTS) Result.retry() else Result.failure()
        }
    }

    companion object {
        const val MAX_ATTEMPTS = 3
    }
}
