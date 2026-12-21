package com.teamname.handa.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "incident_reports")
data class IncidentReportEntity(
    @PrimaryKey val id: String,
    val ownerId: String,
    val barangayId: String,
    val category: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val photoLocalPath: String?,
    val photoRemoteUrl: String?,
    val status: String,
    val createdAt: Long,
    val updatedAt: Long,
    @ColumnInfo(name = "sync_status") val syncStatus: String
)
