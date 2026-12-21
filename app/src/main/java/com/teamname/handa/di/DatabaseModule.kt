package com.teamname.handa.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.teamname.handa.data.local.HandaDatabase
import com.teamname.handa.data.local.SeedData
import com.teamname.handa.data.local.dao.AlertDao
import com.teamname.handa.data.local.dao.ChecklistDao
import com.teamname.handa.data.local.dao.EvacuationCenterDao
import com.teamname.handa.data.local.dao.HotlineDao
import com.teamname.handa.data.local.dao.IncidentReportDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Room database, DAOs and first-run seed data (Week 5-6). */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): HandaDatabase =
        Room.databaseBuilder(context, HandaDatabase::class.java, "handa.db")
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    SeedData.insertDefaults(db)
                }
            })
            .build()

    @Provides
    fun provideEvacuationCenterDao(db: HandaDatabase): EvacuationCenterDao = db.evacuationCenterDao()

    @Provides
    fun provideHotlineDao(db: HandaDatabase): HotlineDao = db.hotlineDao()

    @Provides
    fun provideAlertDao(db: HandaDatabase): AlertDao = db.alertDao()

    @Provides
    fun provideIncidentReportDao(db: HandaDatabase): IncidentReportDao = db.incidentReportDao()

    @Provides
    fun provideChecklistDao(db: HandaDatabase): ChecklistDao = db.checklistDao()
}
