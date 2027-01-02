package com.teamname.handa.domain.model

/** Role stored on the user profile. Only an administrator may change it. */
enum class UserRole(val raw: String) {
    RESIDENT("resident"),
    OFFICIAL("official"),
    ADMIN("admin");

    companion object {
        /** Unknown values fall back to the least-privileged role. */
        fun fromRaw(raw: String): UserRole = entries.firstOrNull { it.raw == raw } ?: RESIDENT
    }
}
