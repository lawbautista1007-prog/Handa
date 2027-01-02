package com.teamname.handa.presentation.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.teamname.handa.domain.usecase.GetEvacuationCentersUseCase
import com.teamname.handa.domain.usecase.GetPendingSyncCountUseCase
import com.teamname.handa.domain.usecase.ObserveNetworkUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    getEvacuationCenters: GetEvacuationCentersUseCase,
    observeNetwork: ObserveNetworkUseCase,
    getPendingSyncCount: GetPendingSyncCountUseCase
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        getEvacuationCenters().catch { emit(emptyList()) },
        observeNetwork().catch { emit(true) },
        getPendingSyncCount().catch { emit(0) }
    ) { centers, isOnline, pendingCount ->
        HomeUiState(
            isLoading = false,
            centers = centers,
            isOffline = !isOnline,
            pendingSyncCount = pendingCount
        )
    }
        .catch { emit(HomeUiState(isLoading = false, errorMessage = it.message ?: "Something went wrong")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())
}
