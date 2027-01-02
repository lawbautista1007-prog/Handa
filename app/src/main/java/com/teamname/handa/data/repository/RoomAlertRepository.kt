package com.teamname.handa.data.repository

import com.teamname.handa.data.local.dao.AlertDao
import com.teamname.handa.data.mapper.toDomain
import com.teamname.handa.data.mapper.toEntity
import com.teamname.handa.di.IoDispatcher
import com.teamname.handa.domain.model.Alert
import com.teamname.handa.domain.repository.AlertRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomAlertRepository @Inject constructor(
    private val dao: AlertDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : AlertRepository {

    override fun observeAlerts(): Flow<List<Alert>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }.flowOn(ioDispatcher)

    override fun observeAlert(id: String): Flow<Alert?> =
        dao.observeById(id).map { it?.toDomain() }.flowOn(ioDispatcher)

    override suspend fun markRead(id: String) {
        withContext(ioDispatcher) { dao.markRead(id) }
    }

    override suspend fun insert(alert: Alert) {
        withContext(ioDispatcher) { dao.upsert(alert.toEntity()) }
    }
}
