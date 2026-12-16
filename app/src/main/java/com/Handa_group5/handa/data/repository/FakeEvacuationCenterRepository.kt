package com.teamname.handa.data.repository

import com.teamname.handa.di.IoDispatcher
import com.teamname.handa.domain.model.EvacuationCenter
import com.teamname.handa.domain.repository.EvacuationCenterRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject
import javax.inject.Singleton

/** Week 1-2 placeholder with sample data so the full architecture can be demonstrated end to end. */
@Singleton
class FakeEvacuationCenterRepository @Inject constructor(
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : EvacuationCenterRepository {

    private val centers = MutableStateFlow(
        listOf(
            EvacuationCenter("c1", "Barangay Covered Court (sample)", "Sample Street, Batangas", 200, 40, "0900-000-0001"),
            EvacuationCenter("c2", "Elementary School Gym (sample)", "School Road, Batangas", 350, 350, "0900-000-0002"),
            EvacuationCenter("c3", "Parish Hall (sample)", "Church Street, Batangas", 120, 15, "0900-000-0003")
        )
    )

    override fun observeCenters(): Flow<List<EvacuationCenter>> = centers.flowOn(ioDispatcher)
}
