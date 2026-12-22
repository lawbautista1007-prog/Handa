package com.teamname.handa.presentation.screens.home

import com.teamname.handa.domain.model.EvacuationCenter

data class HomeUiState(
    val isLoading: Boolean = true,
    val centers: List<EvacuationCenter> = emptyList(),
    val isOffline: Boolean = false,
    val pendingSyncCount: Int = 0,
    val errorMessage: String? = null
)
