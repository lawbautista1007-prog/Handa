package com.teamname.handa.domain.model

/** An emergency hotline that stays available offline once cached. */
data class Hotline(
    val id: String,
    val barangayId: String,
    val label: String,
    val number: String,
    val category: String,
    val updatedAt: Long = 0L
)
