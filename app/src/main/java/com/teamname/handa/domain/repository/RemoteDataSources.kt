package com.teamname.handa.domain.repository

import com.teamname.handa.domain.model.EvacuationCenter
import com.teamname.handa.domain.model.Hotline
import com.teamname.handa.domain.model.IncidentReport

/** Remote report storage (Firestore document + Storage photo). */
interface ReportRemoteDataSource {
    /** Uploads the report photo and returns its download URL. */
    suspend fun uploadPhoto(reportId: String, localPath: String): String

    /** Writes (or overwrites) the report document. */
    suspend fun pushReport(report: IncidentReport, photoRemoteUrl: String?)

    suspend fun deleteReport(reportId: String)
}

/** Remote source for official reference data (evacuation centers and hotlines). */
interface ReferenceDataRemoteDataSource {
    suspend fun fetchEvacuationCenters(): List<EvacuationCenter>

    suspend fun fetchHotlines(): List<Hotline>
}
