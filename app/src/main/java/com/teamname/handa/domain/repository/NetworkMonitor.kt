package com.teamname.handa.domain.repository

import kotlinx.coroutines.flow.Flow

/** Emits true when the device has a working internet connection. */
interface NetworkMonitor {
    val isOnline: Flow<Boolean>
}
