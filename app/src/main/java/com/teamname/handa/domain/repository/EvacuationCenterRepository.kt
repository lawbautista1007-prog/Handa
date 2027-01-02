package com.teamname.handa.domain.repository

import com.teamname.handa.domain.model.EvacuationCenter
import kotlinx.coroutines.flow.Flow

interface EvacuationCenterRepository {
    /** Single source of truth stream backed by Room. */
    fun observeCenters(): Flow<List<EvacuationCenter>>

    /** Replaces the cached list with fresh remote data (called by the background refresh worker). */
    suspend fun replaceAll(centers: List<EvacuationCenter>)
}
