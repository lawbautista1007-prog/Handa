package com.teamname.handa.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.teamname.handa.data.local.dao.AlertDao
import com.teamname.handa.data.local.dao.ChecklistDao
import com.teamname.handa.data.local.dao.EvacuationCenterDao
import com.teamname.handa.data.local.dao.HotlineDao
import com.teamname.handa.data.local.dao.IncidentReportDao
import com.teamname.handa.data.local.entity.AlertEntity
import com.teamname.handa.data.local.entity.ChecklistItemEntity
import com.teamname.handa.data.local.entity.EvacuationCenterEntity
import com.teamname.handa.data.local.entity.HotlineEntity
import com.teamname.handa.data.local.entity.IncidentReportEntity

/** Single Room database. Every screen reads from here, so the UI upgrades itself after a sync. */
@Database(
    entities = [
        EvacuationCenterEntity::class,
        HotlineEntity::class,
        AlertEntity::class,
        IncidentReportEntity::class,
        ChecklistItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class HandaDatabase : RoomDatabase() {
    abstract fun evacuationCenterDao(): EvacuationCenterDao
    abstract fun hotlineDao(): HotlineDao
    abstract fun alertDao(): AlertDao
    abstract fun incidentReportDao(): IncidentReportDao
    abstract fun checklistDao(): ChecklistDao
}
