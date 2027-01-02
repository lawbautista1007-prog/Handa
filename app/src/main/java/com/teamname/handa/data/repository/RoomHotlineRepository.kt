package com.teamname.handa.data.repository

import com.teamname.handa.data.local.dao.HotlineDao
import com.teamname.handa.data.mapper.toDomain
import com.teamname.handa.data.mapper.toEntity
import com.teamname.handa.di.IoDispatcher
import com.teamname.handa.domain.model.Hotline
import com.teamname.handa.domain.repository.HotlineRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomHotlineRepository @Inject constructor(
    private val dao: HotlineDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : HotlineRepository {

    override fun observeHotlines(): Flow<List<Hotline>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }.flowOn(ioDispatcher)

    override suspend fun replaceAll(hotlines: List<Hotline>) {
        withContext(ioDispatcher) { dao.replaceAll(hotlines.map { it.toEntity() }) }
    }
}
