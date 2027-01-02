package com.teamname.handa.domain.repository

/**
 * Gives the current user's id and barangay to use cases without touching Firebase directly.
 * The default implementation is a development stub until the auth session module lands.
 */
interface SessionProvider {
    suspend fun currentUserId(): String
    suspend fun currentBarangayId(): String
}
