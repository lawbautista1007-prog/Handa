package com.teamname.handa.data.repository

import com.teamname.handa.data.local.dao.IncidentReportDao
import com.teamname.handa.data.mapper.toDomain
import com.teamname.handa.data.mapper.toEntity
import com.teamname.handa.di.IoDispatcher
import com.teamname.handa.domain.model.IncidentReport
import com.teamname.handa.domain.repository.ReportRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomReportRepository @Inject constructor(
    private val dao: IncidentReportDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ReportRepository {

    override fun observeReports(): Flow<List<IncidentReport>> =
        dao.observeActive().map { entities -> entities.map { it.toDomain() } }.flowOn(ioDispatcher)

    override fun observeReport(id: String): Flow<IncidentReport?> =
        dao.observeById(id).map { it?.toDomain() }.flowOn(ioDispatcher)

    override suspend fun getReport(id: String): IncidentReport? =
        withContext(ioDispatcher) { dao.getById(id)?.toDomain() }

    override suspend fun create(report: IncidentReport) {
        withContext(ioDispatcher) { dao.upsert(report.toEntity()) }
    }

    override suspend fun deleteOwn(id: String) {
        withContext(ioDispatcher) { dao.markPendingDelete(id, System.currentTimeMillis()) }
    }

    override suspend fun markSynced(id: String, photoRemoteUrl: String?, now: Long) {
        withContext(ioDispatcher) { dao.markSynced(id, photoRemoteUrl, now) }
    }

    override suspend fun remove(id: String) {
        withContext(ioDispatcher) { dao.deleteById(id) }
    }

    override fun observePending(): Flow<List<IncidentReport>> =
        dao.observePending().map { entities -> entities.map { it.toDomain() } }.flowOn(ioDispatcher)

    override fun observePendingCount(): Flow<Int> =
        dao.observePendingCount().flowOn(ioDispatcher)

    override suspend fun getPendingIds(): List<String> =
        withContext(ioDispatcher) { dao.getPendingIds() }
}
