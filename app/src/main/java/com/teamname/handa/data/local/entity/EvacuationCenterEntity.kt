package com.teamname.handa.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "evacuation_centers")
data class EvacuationCenterEntity(
    @PrimaryKey val id: String,
    val barangayId: String,
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val capacity: Int,
    val currentOccupancy: Int,
    val contactNumber: String,
    val updatedAt: Long
)
