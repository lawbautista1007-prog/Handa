package com.teamname.handa.domain.repository

/**
 * Schedules background sync work. Implemented with WorkManager in the data/work layer,
 * so use cases stay free of Android imports.
 */
interface SyncScheduler {
    /** Enqueues a constrained upload for one report (photo first, then the document). */
    fun scheduleReportUpload(reportId: String)

    /** Enqueues every report that still waits to upload or delete. */
    fun schedulePendingUploads()

    /** Periodic refresh of reference data (evacuation centers, hotlines). */
    fun scheduleReferenceRefresh()
}
