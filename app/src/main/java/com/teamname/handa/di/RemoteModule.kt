package com.teamname.handa.di

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.teamname.handa.data.remote.DevReferenceDataDataSource
import com.teamname.handa.data.remote.DevReportRemoteDataSource
import com.teamname.handa.data.remote.FirestoreReferenceDataDataSource
import com.teamname.handa.data.remote.FirestoreReportDataSource
import com.teamname.handa.domain.repository.ReferenceDataRemoteDataSource
import com.teamname.handa.domain.repository.ReportRemoteDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Singleton

/**
 * Picks the real Firebase sources when a Firebase project is configured, and the development
 * sources otherwise - the same dev-mode rule the app uses for LocalAccountStore.
 */
@Module
@InstallIn(SingletonComponent::class)
object RemoteModule {

    @Provides
    @Singleton
    fun provideReportRemoteDataSource(
        @ApplicationContext context: Context,
        @IoDispatcher ioDispatcher: CoroutineDispatcher
    ): ReportRemoteDataSource =
        if (FirebaseApp.getApps(context).isEmpty()) {
            DevReportRemoteDataSource(ioDispatcher)
        } else {
            FirestoreReportDataSource(
                firestore = FirebaseFirestore.getInstance(),
                storage = FirebaseStorage.getInstance(),
                ioDispatcher = ioDispatcher
            )
        }

    @Provides
    @Singleton
    fun provideReferenceDataRemoteDataSource(
        @ApplicationContext context: Context,
        @IoDispatcher ioDispatcher: CoroutineDispatcher
    ): ReferenceDataRemoteDataSource =
        if (FirebaseApp.getApps(context).isEmpty()) {
            DevReferenceDataDataSource()
        } else {
            FirestoreReferenceDataDataSource(FirebaseFirestore.getInstance(), ioDispatcher)
        }
}
