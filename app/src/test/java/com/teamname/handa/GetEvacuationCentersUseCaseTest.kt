package com.teamname.handa

import com.teamname.handa.domain.model.EvacuationCenter
import com.teamname.handa.domain.repository.EvacuationCenterRepository
import com.teamname.handa.domain.usecase.GetEvacuationCentersUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetEvacuationCentersUseCaseTest {

    private fun center(id: String, name: String, cap: Int, occ: Int) =
        EvacuationCenter(id, name, "addr", cap, occ, "000")

    @Test
    fun `full centers are sorted last`() = runTest {
        val repo = object : EvacuationCenterRepository {
            override fun observeCenters(): Flow<List<EvacuationCenter>> = flowOf(
                listOf(center("1", "A Full", 10, 10), center("2", "B Open", 10, 2))
            )

            override suspend fun replaceAll(centers: List<EvacuationCenter>) = Unit
        }
        val result = GetEvacuationCentersUseCase(repo)().first()
        assertEquals(listOf("2", "1"), result.map { it.id })
    }
}
