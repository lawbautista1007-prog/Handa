package com.teamname.handa.domain.model

enum class AlertType(val raw: String) {
    EVACUATION_ORDER("EVACUATION_ORDER"),
    ADVISORY("ADVISORY"),
    SUSPENSION("SUSPENSION"),
    ALL_CLEAR("ALL_CLEAR");

    companion object {
        fun fromRaw(raw: String): AlertType = entries.firstOrNull { it.raw == raw } ?: ADVISORY
    }
}

enum class AlertSeverity(val raw: String) {
    INFO("INFO"),
    WARNING("WARNING"),
    EVACUATE("EVACUATE");

    companion object {
        fun fromRaw(raw: String): AlertSeverity = entries.firstOrNull { it.raw == raw } ?: INFO
    }
}

/** An alert saved locally when it arrives, so past alerts stay readable offline. */
data class Alert(
    val id: String,
    val barangayId: String,
    val type: AlertType,
    val title: String,
    val message: String,
    val severity: AlertSeverity,
    val receivedAt: Long,
    val isRead: Boolean = false
)
