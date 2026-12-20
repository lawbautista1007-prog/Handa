package com.teamname.handa.domain.model

/** Pure Kotlin domain model. No Android, Room or Firebase imports allowed in this layer. */
data class EvacuationCenter(
    val id: String,
    val name: String,
    val address: String,
    val capacity: Int,
    val currentOccupancy: Int,
    val contactNumber: String
) {
    val availableSlots: Int get() = (capacity - currentOccupancy).coerceAtLeast(0)
    val isFull: Boolean get() = availableSlots == 0
}
