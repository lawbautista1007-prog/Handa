package com.teamname.handa.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "alerts")
data class AlertEntity(
    @PrimaryKey val id: String,
    val barangayId: String,
    val type: String,
    val title: String,
    val message: String,
    val severity: String,
    val receivedAt: Long,
    val isRead: Boolean
)
