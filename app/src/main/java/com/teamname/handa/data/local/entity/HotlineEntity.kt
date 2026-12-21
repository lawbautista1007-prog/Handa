package com.teamname.handa.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hotlines")
data class HotlineEntity(
    @PrimaryKey val id: String,
    val barangayId: String,
    val label: String,
    val number: String,
    val category: String,
    val updatedAt: Long
)
