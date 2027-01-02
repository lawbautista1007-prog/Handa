package com.teamname.handa.data.remote

import android.net.Uri
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.GeoPoint
import com.google.firebase.storage.FirebaseStorage
import com.teamname.handa.di.IoDispatcher
import com.teamname.handa.domain.model.IncidentReport
import com.teamname.handa.domain.repository.ReportRemoteDataSource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

/**
 * Firestore document /reports/{reportId} plus a Storage photo under reports/{reportId}/photo.jpg.
 * The photo is uploaded first and the document is written only when its URL is known.
 */
class FirestoreReportDataSource @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ReportRemoteDataSource {

    override suspend fun uploadPhoto(reportId: String, localPath: String): String =
        withContext(ioDispatcher) {
            val file = File(localPath)
            require(file.exists()) { "Photo file is missing: $localPath" }
            val ref = storage.reference.child("reports/$reportId/photo.jpg")
            ref.putFile(Uri.fromFile(file)).await()
            ref.downloadUrl.await().toString()
        }

    override suspend fun pushReport(report: IncidentReport, photoRemoteUrl: String?) {
        withContext(ioDispatcher) {
            val document = mapOf(
                "ownerId" to report.ownerId,
                "barangayId" to report.barangayId,
                "category" to report.category.name,
                "description" to report.description,
                "geoPoint" to GeoPoint(report.latitude, report.longitude),
                "photoUrl" to photoRemoteUrl,
                "status" to report.status.name,
                "createdAt" to report.createdAt,
                "updatedAt" to report.updatedAt
            )
            firestore.collection("reports").document(report.id).set(document).await()
        }
    }

    override suspend fun deleteReport(reportId: String) {
        withContext(ioDispatcher) {
            firestore.collection("reports").document(reportId).delete().await()
        }
    }
}
