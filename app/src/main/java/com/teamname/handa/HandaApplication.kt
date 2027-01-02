package com.teamname.handa

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.teamname.handa.di.ApplicationScope
import com.teamname.handa.domain.repository.NetworkMonitor
import com.teamname.handa.domain.repository.SyncScheduler
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Entry point for Hilt's dependency container and for WorkManager's Hilt worker factory. */
@HiltAndroidApp
class HandaApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var syncScheduler: SyncScheduler

    @Inject
    lateinit var networkMonitor: NetworkMonitor

    @Inject
    @ApplicationScope
    lateinit var appScope: CoroutineScope

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()

        // Periodic refresh of evacuation centers and hotlines (kept if already scheduled).
        syncScheduler.scheduleReferenceRefresh()

        // Upload anything that was created or deleted while offline.
        syncScheduler.schedulePendingUploads()

        // When connectivity returns, enqueue the sync queue again.
        appScope.launch {
            networkMonitor.isOnline
                .distinctUntilChanged()
                .filter { isOnline -> isOnline }
                .collect { syncScheduler.schedulePendingUploads() }
        }
    }
}
