package com.teamname.handa.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.teamname.handa.data.local.entity.HotlineEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HotlineDao {

    @Query("SELECT * FROM hotlines ORDER BY category, label")
    fun observeAll(): Flow<List<HotlineEntity>>

    @Upsert
    suspend fun upsertAll(hotlines: List<HotlineEntity>)

    @Query("DELETE FROM hotlines")
    suspend fun clear()

    @Transaction
    suspend fun replaceAll(hotlines: List<HotlineEntity>) {
        clear()
        upsertAll(hotlines)
    }
}
