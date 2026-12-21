package com.teamname.handa.data.repository

import com.teamname.handa.data.local.dao.ChecklistDao
import com.teamname.handa.data.mapper.toDomain
import com.teamname.handa.di.IoDispatcher
import com.teamname.handa.domain.model.ChecklistItem
import com.teamname.handa.domain.repository.ChecklistRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomChecklistRepository @Inject constructor(
    private val dao: ChecklistDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ChecklistRepository {

    override fun observeChecklist(): Flow<List<ChecklistItem>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }.flowOn(ioDispatcher)

    override suspend fun toggleItem(id: Int, isChecked: Boolean) {
        withContext(ioDispatcher) { dao.setChecked(id, isChecked) }
    }
}
