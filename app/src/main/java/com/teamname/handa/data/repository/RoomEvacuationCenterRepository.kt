package com.teamname.handa.data.repository

import com.teamname.handa.data.local.dao.EvacuationCenterDao
import com.teamname.handa.data.mapper.toDomain
import com.teamname.handa.data.mapper.toEntity
import com.teamname.handa.di.IoDispatcher
import com.teamname.handa.domain.model.EvacuationCenter
import com.teamname.handa.domain.repository.EvacuationCenterRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/** Room is the single source of truth: the UI never reads the network directly. */
@Singleton
class RoomEvacuationCenterRepository @Inject constructor(
    private val dao: EvacuationCenterDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : EvacuationCenterRepository {

    override fun observeCenters(): Flow<List<EvacuationCenter>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }.flowOn(ioDispatcher)

    override suspend fun replaceAll(centers: List<EvacuationCenter>) {
        withContext(ioDispatcher) { dao.replaceAll(centers.map { it.toEntity() }) }
    }
}
