package com.teamname.handa.domain.model

enum class ReportCategory(val label: String) {
    FLOOD("Flood"),
    FIRE("Fire"),
    LANDSLIDE("Landslide"),
    ROAD_BLOCKED("Road blocked"),
    MEDICAL("Medical"),
    OTHER("Other");

    companion object {
        fun fromRaw(raw: String): ReportCategory = entries.firstOrNull { it.name == raw } ?: OTHER
    }
}

enum class ReportStatus(val label: String) {
    SUBMITTED("Submitted"),
    ACKNOWLEDGED("Acknowledged"),
    RESOLVED("Resolved");

    companion object {
        fun fromRaw(raw: String): ReportStatus = entries.firstOrNull { it.name == raw } ?: SUBMITTED
    }
}

/** Local sync state of a report. Reports are created offline as PENDING_UPLOAD. */
enum class SyncStatus {
    SYNCED,
    PENDING_UPLOAD,
    PENDING_DELETE
}

data class IncidentReport(
    val id: String,
    val ownerId: String,
    val barangayId: String,
    val category: ReportCategory,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val photoLocalPath: String? = null,
    val photoRemoteUrl: String? = null,
    val status: ReportStatus = ReportStatus.SUBMITTED,
    val createdAt: Long,
    val updatedAt: Long,
    val syncStatus: SyncStatus = SyncStatus.PENDING_UPLOAD
)
