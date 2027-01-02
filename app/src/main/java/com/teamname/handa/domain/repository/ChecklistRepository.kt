package com.teamname.handa.domain.repository

import com.teamname.handa.domain.model.ChecklistItem
import kotlinx.coroutines.flow.Flow

interface ChecklistRepository {
    fun observeChecklist(): Flow<List<ChecklistItem>>

    suspend fun toggleItem(id: Int, isChecked: Boolean)
}
