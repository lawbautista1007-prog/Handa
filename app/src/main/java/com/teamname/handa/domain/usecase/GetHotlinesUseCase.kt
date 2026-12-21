package com.teamname.handa.domain.usecase

import com.teamname.handa.domain.model.Hotline
import com.teamname.handa.domain.repository.HotlineRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** Hotlines sorted by category, then by label. Works fully offline. */
class GetHotlinesUseCase @Inject constructor(
    private val repository: HotlineRepository
) {
    operator fun invoke(): Flow<List<Hotline>> =
        repository.observeHotlines().map { list ->
            list.sortedWith(compareBy<Hotline> { it.category }.thenBy { it.label })
        }
}
