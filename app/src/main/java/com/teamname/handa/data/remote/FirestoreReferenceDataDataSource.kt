package com.teamname.handa.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.teamname.handa.di.IoDispatcher
import com.teamname.handa.domain.model.EvacuationCenter
import com.teamname.handa.domain.model.Hotline
import com.teamname.handa.domain.repository.ReferenceDataRemoteDataSource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Reads the official reference data:
 *  /barangays/{barangayId}/evacuationCenters/{centerId}
 *  /barangays/{barangayId}/hotlines/{hotlineId}
 * Queried as collection groups so one refresh covers every barangay the user may switch to.
 */
class FirestoreReferenceDataDataSource @Inject constructor(
    private val firestore: FirebaseFirestore,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ReferenceDataRemoteDataSource {

    override suspend fun fetchEvacuationCenters(): List<EvacuationCenter> =
        withContext(ioDispatcher) {
            firestore.collectionGroup("evacuationCenters").get().await().documents.mapNotNull { doc ->
                val name = doc.getString("name") ?: return@mapNotNull null
                val geo = doc.getGeoPoint("geoPoint")
                EvacuationCenter(
                    id = doc.id,
                    name = name,
                    address = doc.getString("address").orEmpty(),
                    capacity = (doc.getLong("capacity") ?: 0L).toInt(),
                    currentOccupancy = (doc.getLong("currentOccupancy") ?: 0L).toInt(),
                    contactNumber = doc.getString("contactNumber").orEmpty(),
                    barangayId = doc.reference.parent.parent?.id.orEmpty(),
                    latitude = geo?.latitude ?: 0.0,
                    longitude = geo?.longitude ?: 0.0,
                    updatedAt = doc.getLong("updatedAt") ?: 0L
                )
            }
        }

    override suspend fun fetchHotlines(): List<Hotline> =
        withContext(ioDispatcher) {
            firestore.collectionGroup("hotlines").get().await().documents.mapNotNull { doc ->
                val label = doc.getString("label") ?: return@mapNotNull null
                val number = doc.getString("number") ?: return@mapNotNull null
                Hotline(
                    id = doc.id,
                    barangayId = doc.reference.parent.parent?.id.orEmpty(),
                    label = label,
                    number = number,
                    category = doc.getString("category").orEmpty(),
                    updatedAt = doc.getLong("updatedAt") ?: 0L
                )
            }
        }
}
