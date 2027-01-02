package com.teamname.handa.domain.repository

import com.teamname.handa.domain.model.Hotline
import kotlinx.coroutines.flow.Flow

interface HotlineRepository {
    /** Single source of truth stream backed by Room. */
    fun observeHotlines(): Flow<List<Hotline>>

    suspend fun replaceAll(hotlines: List<Hotline>)
}
