package com.teamname.handa.data.remote

import com.teamname.handa.domain.model.EvacuationCenter
import com.teamname.handa.domain.model.Hotline
import com.teamname.handa.domain.repository.ReferenceDataRemoteDataSource
import javax.inject.Inject

/**
 * Development fallback: nothing to pull, so the seeded local rows stay in place.
 */
class DevReferenceDataDataSource @Inject constructor() : ReferenceDataRemoteDataSource {
    override suspend fun fetchEvacuationCenters(): List<EvacuationCenter> = emptyList()

    override suspend fun fetchHotlines(): List<Hotline> = emptyList()
}
