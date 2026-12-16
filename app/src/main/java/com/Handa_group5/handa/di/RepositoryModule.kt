package com.teamname.handa.di

import com.teamname.handa.data.repository.FakeEvacuationCenterRepository
import com.teamname.handa.domain.repository.EvacuationCenterRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Binds domain repository interfaces to their data-layer implementations.
 * Week 5-6: swap FakeEvacuationCenterRepository for the Room-backed implementation.
 * Nothing in the domain or presentation layers has to change.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindEvacuationCenterRepository(
        impl: FakeEvacuationCenterRepository
    ): EvacuationCenterRepository
}
