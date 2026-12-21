package com.teamname.handa.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.teamname.handa.data.local.entity.EvacuationCenterEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EvacuationCenterDao {

    @Query("SELECT * FROM evacuation_centers ORDER BY name")
    fun observeAll(): Flow<List<EvacuationCenterEntity>>

    @Upsert
    suspend fun upsertAll(centers: List<EvacuationCenterEntity>)

    @Query("DELETE FROM evacuation_centers")
    suspend fun clear()

    /** Swap the whole cache in one transaction, so the UI never flashes an empty list. */
    @Transaction
    suspend fun replaceAll(centers: List<EvacuationCenterEntity>) {
        clear()
        upsertAll(centers)
    }
}
