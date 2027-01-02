package com.teamname.handa.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.teamname.handa.data.local.entity.ChecklistItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChecklistDao {

    @Query("SELECT * FROM checklist_items ORDER BY category DESC, id")
    fun observeAll(): Flow<List<ChecklistItemEntity>>

    @Query("UPDATE checklist_items SET isChecked = :isChecked WHERE id = :id")
    suspend fun setChecked(id: Int, isChecked: Boolean)
}
