package com.teamname.handa.di

import com.teamname.handa.data.local.session.DefaultSessionProvider
import com.teamname.handa.data.network.AndroidNetworkMonitor
import com.teamname.handa.data.repository.RoomAlertRepository
import com.teamname.handa.data.repository.RoomChecklistRepository
import com.teamname.handa.data.repository.RoomEvacuationCenterRepository
import com.teamname.handa.data.repository.RoomHotlineRepository
import com.teamname.handa.data.repository.RoomReportRepository
import com.teamname.handa.domain.repository.AlertRepository
import com.teamname.handa.domain.repository.ChecklistRepository
import com.teamname.handa.domain.repository.EvacuationCenterRepository
import com.teamname.handa.domain.repository.HotlineRepository
import com.teamname.handa.domain.repository.NetworkMonitor
import com.teamname.handa.domain.repository.ReportRepository
import com.teamname.handa.domain.repository.SessionProvider
import com.teamname.handa.domain.repository.SyncScheduler
import com.teamname.handa.work.WorkManagerSyncScheduler
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Binds domain repository interfaces to their data-layer implementations.
 * Week 5-6 swapped FakeEvacuationCenterRepository for the Room-backed repositories.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindEvacuationCenterRepository(
        impl: RoomEvacuationCenterRepository
    ): EvacuationCenterRepository

    @Binds
    @Singleton
    abstract fun bindHotlineRepository(
        impl: RoomHotlineRepository
    ): HotlineRepository

    @Binds
    @Singleton
    abstract fun bindAlertRepository(
        impl: RoomAlertRepository
    ): AlertRepository

    @Binds
    @Singleton
    abstract fun bindReportRepository(
        impl: RoomReportRepository
    ): ReportRepository

    @Binds
    @Singleton
    abstract fun bindChecklistRepository(
        impl: RoomChecklistRepository
    ): ChecklistRepository

    @Binds
    @Singleton
    abstract fun bindNetworkMonitor(
        impl: AndroidNetworkMonitor
    ): NetworkMonitor

    @Binds
    @Singleton
    abstract fun bindSyncScheduler(
        impl: WorkManagerSyncScheduler
    ): SyncScheduler

    @Binds
    @Singleton
    abstract fun bindSessionProvider(
        impl: DefaultSessionProvider
    ): SessionProvider
}
