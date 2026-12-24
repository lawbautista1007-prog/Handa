package com.teamname.handa

import com.teamname.handa.domain.model.EvacuationCenter
import com.teamname.handa.domain.model.Hotline
import com.teamname.handa.domain.model.IncidentReport
import com.teamname.handa.domain.model.ReportCategory
import com.teamname.handa.domain.model.SyncStatus
import com.teamname.handa.domain.repository.EvacuationCenterRepository
import com.teamname.handa.domain.repository.HotlineRepository
import com.teamname.handa.domain.repository.ReferenceDataRemoteDataSource
import com.teamname.handa.domain.repository.ReportRemoteDataSource
import com.teamname.handa.domain.repository.ReportRepository
import com.teamname.handa.domain.repository.SessionProvider
import com.teamname.handa.domain.repository.SyncScheduler
import com.teamname.handa.domain.usecase.CreateReportInput
import com.teamname.handa.domain.usecase.CreateReportUseCase
import com.teamname.handa.domain.usecase.DeleteReportUseCase
import com.teamname.handa.domain.usecase.GetPendingSyncCountUseCase
import com.teamname.handa.domain.usecase.RefreshReferenceDataUseCase
import com.teamname.handa.domain.usecase.SyncReportUseCase
import com.teamname.handa.domain.usecase.UploadPhotoUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalPersistenceAndSyncTest {

    private val repository = FakeReportRepository()
    private val scheduler = RecordingScheduler()
    private val session = FakeSession()
    private val remote = FakeReportRemote()

    private val createReport = CreateReportUseCase(repository, session, scheduler)
    private val deleteReport = DeleteReportUseCase(repository, scheduler)
    private val syncReport = SyncReportUseCase(repository, remote)
    private val uploadPhoto = UploadPhotoUseCase(repository, remote)

    @Test
    fun `new report is saved offline as pending upload and scheduled`() = runTest {
        val report = createReport(
            CreateReportInput(ReportCategory.FLOOD, "  Knee-deep flood on Purok 2  ", 13.75, 121.05)
        )

        val saved = repository.getReport(report.id)!!
        assertEquals(SyncStatus.PENDING_UPLOAD, saved.syncStatus)
        assertEquals("Knee-deep flood on Purok 2", saved.description)
        assertEquals("local_user", saved.ownerId)
        assertEquals("san_isidro", saved.barangayId)
        assertEquals(listOf(report.id), scheduler.uploaded)
        assertEquals(1, GetPendingSyncCountUseCase(repository)().first())
    }

    @Test
    fun `delete is a soft delete that stays in the sync queue`() = runTest {
        val report = createReport(CreateReportInput(ReportCategory.FIRE, "Smoke", 13.75, 121.05))

        deleteReport(report.id)

        assertEquals(SyncStatus.PENDING_DELETE, repository.getReport(report.id)!!.syncStatus)
        assertTrue(repository.observeReports().first().isEmpty())
        assertEquals(listOf(report.id), repository.getPendingIds())
        assertEquals(2, scheduler.uploaded.size)
    }

    @Test
    fun `pending upload pushes the report with its photo url and marks it synced`() = runTest {
        val report = createReport(
            CreateReportInput(ReportCategory.ROAD_BLOCKED, "Fallen tree", 13.75, 121.05, "/tmp/photo.jpg")
        )

        val photoUrl = uploadPhoto(report.id)
        syncReport(report.id, photoUrl)

        assertEquals(listOf(report.id to "/tmp/photo.jpg"), remote.photosUploaded)
        assertEquals(1, remote.pushed.size)
        assertEquals(photoUrl, remote.pushed.single().second)
        assertEquals(SyncStatus.SYNCED, repository.getReport(report.id)!!.syncStatus)
        assertEquals(0, GetPendingSyncCountUseCase(repository)().first())
    }

    @Test
    fun `report without a photo uploads no photo`() = runTest {
        val report = createReport(CreateReportInput(ReportCategory.MEDICAL, "Injured", 13.75, 121.05))

        assertNull(uploadPhoto(report.id))
        assertTrue(remote.photosUploaded.isEmpty())
    }

    @Test
    fun `pending delete removes the remote report and the local row`() = runTest {
        val report = createReport(CreateReportInput(ReportCategory.OTHER, "Other", 13.75, 121.05))
        deleteReport(report.id)

        syncReport(report.id)

        assertEquals(listOf(report.id), remote.deleted)
        assertNull(repository.getReport(report.id))
        assertEquals(0, repository.observePendingCount().first())
    }

    @Test
    fun `sync does nothing for an already synced report`() = runTest {
        val report = createReport(CreateReportInput(ReportCategory.FLOOD, "Flood", 13.75, 121.05))
        syncReport(report.id)

        syncReport(report.id)

        assertEquals(1, remote.pushed.size)
        assertTrue(remote.deleted.isEmpty())
    }

    @Test
    fun `reference refresh keeps cached data when remote returns nothing`() = runTest {
        val centers = FakeCenterRepository()
        val hotlines = FakeHotlineRepository()
        val remoteSource = FakeReferenceRemote(emptyList(), emptyList())

        RefreshReferenceDataUseCase(centers, hotlines, remoteSource)()

        assertEquals(0, centers.replaceCount)
        assertEquals(0, hotlines.replaceCount)
    }

    @Test
    fun `reference refresh replaces cached data when remote returns data`() = runTest {
        val centers = FakeCenterRepository()
        val hotlines = FakeHotlineRepository()
        val remoteSource = FakeReferenceRemote(
            centers = listOf(EvacuationCenter("c9", "New Center", "Street", 100, 10, "000")),
            hotlines = listOf(Hotline("h9", "san_isidro", "Barangay Hall", "123", "Barangay"))
        )

        RefreshReferenceDataUseCase(centers, hotlines, remoteSource)()

        assertEquals(1, centers.replaceCount)
        assertEquals("c9", centers.replaced.single().id)
        assertEquals(1, hotlines.replaceCount)
    }

    private class FakeSession : SessionProvider {
        override suspend fun currentUserId() = "local_user"
        override suspend fun currentBarangayId() = "san_isidro"
    }

    private class RecordingScheduler : SyncScheduler {
        val uploaded = mutableListOf<String>()
        override fun scheduleReportUpload(reportId: String) {
            uploaded += reportId
        }

        override fun schedulePendingUploads() = Unit
        override fun scheduleReferenceRefresh() = Unit
    }

    private class FakeReportRepository : ReportRepository {
        private val reports = MutableStateFlow<List<IncidentReport>>(emptyList())

        override fun observeReports(): Flow<List<IncidentReport>> =
            reports.map { list -> list.filter { it.syncStatus != SyncStatus.PENDING_DELETE } }

        override fun observeReport(id: String): Flow<IncidentReport?> =
            reports.map { list -> list.firstOrNull { it.id == id } }

        override suspend fun getReport(id: String): IncidentReport? =
            reports.value.firstOrNull { it.id == id }

        override suspend fun create(report: IncidentReport) {
            reports.update { it + report }
        }

        override suspend fun deleteOwn(id: String) {
            reports.update { list ->
                list.map {
                    if (it.id == id) it.copy(syncStatus = SyncStatus.PENDING_DELETE) else it
                }
            }
        }

        override suspend fun markSynced(id: String, photoRemoteUrl: String?, now: Long) {
            reports.update { list ->
                list.map {
                    if (it.id == id) {
                        it.copy(syncStatus = SyncStatus.SYNCED, photoRemoteUrl = photoRemoteUrl)
                    } else {
                        it
                    }
                }
            }
        }

        override suspend fun remove(id: String) {
            reports.update { list -> list.filterNot { it.id == id } }
        }

        override fun observePending(): Flow<List<IncidentReport>> =
            reports.map { list -> list.filter { it.syncStatus != SyncStatus.SYNCED } }

        override fun observePendingCount(): Flow<Int> =
            observePending().map { it.size }

        override suspend fun getPendingIds(): List<String> =
            reports.value.filter { it.syncStatus != SyncStatus.SYNCED }.map { it.id }
    }

    private class FakeReportRemote : ReportRemoteDataSource {
        val photosUploaded = mutableListOf<Pair<String, String>>()
        val pushed = mutableListOf<Pair<IncidentReport, String?>>()
        val deleted = mutableListOf<String>()

        override suspend fun uploadPhoto(reportId: String, localPath: String): String {
            photosUploaded += reportId to localPath
            return "https://photos.example/$reportId.jpg"
        }

        override suspend fun pushReport(report: IncidentReport, photoRemoteUrl: String?) {
            pushed += report to photoRemoteUrl
        }

        override suspend fun deleteReport(reportId: String) {
            deleted += reportId
        }
    }

    private class FakeCenterRepository : EvacuationCenterRepository {
        var replaceCount = 0
        val replaced = mutableListOf<EvacuationCenter>()

        override fun observeCenters(): Flow<List<EvacuationCenter>> =
            MutableStateFlow(replaced.toList())

        override suspend fun replaceAll(centers: List<EvacuationCenter>) {
            replaceCount++
            replaced.clear()
            replaced.addAll(centers)
        }
    }

    private class FakeHotlineRepository : HotlineRepository {
        var replaceCount = 0
        val replaced = mutableListOf<Hotline>()

        override fun observeHotlines(): Flow<List<Hotline>> = MutableStateFlow(replaced.toList())

        override suspend fun replaceAll(hotlines: List<Hotline>) {
            replaceCount++
            replaced.clear()
            replaced.addAll(hotlines)
        }
    }

    private class FakeReferenceRemote(
        private val centers: List<EvacuationCenter>,
        private val hotlines: List<Hotline>
    ) : ReferenceDataRemoteDataSource {
        override suspend fun fetchEvacuationCenters() = centers
        override suspend fun fetchHotlines() = hotlines
    }
}
