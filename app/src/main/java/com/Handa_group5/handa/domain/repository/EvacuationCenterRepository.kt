package com.teamname.handa.domain.repository

import com.teamname.handa.domain.model.EvacuationCenter
import kotlinx.coroutines.flow.Flow

interface EvacuationCenterRepository {
    /** Single source of truth stream. Later backed by a Room Flow. */
    fun observeCenters(): Flow<List<EvacuationCenter>>
}
