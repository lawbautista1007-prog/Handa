package com.teamname.handa.domain.usecase

import com.teamname.handa.domain.model.EvacuationCenter
import com.teamname.handa.domain.repository.EvacuationCenterRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** Business rule: centers with free slots are listed first, then alphabetically. */
class GetEvacuationCentersUseCase @Inject constructor(
    private val repository: EvacuationCenterRepository
) {
    operator fun invoke(): Flow<List<EvacuationCenter>> =
        repository.observeCenters().map { list ->
            list.sortedWith(compareBy<EvacuationCenter> { it.isFull }.thenBy { it.name })
        }
}
