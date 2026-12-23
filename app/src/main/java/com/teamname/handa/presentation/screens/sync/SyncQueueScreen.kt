package com.teamname.handa.presentation.screens.sync

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.teamname.handa.domain.model.IncidentReport
import com.teamname.handa.domain.usecase.GetPendingSyncItemsUseCase
import com.teamname.handa.domain.usecase.ObserveNetworkUseCase
import com.teamname.handa.domain.usecase.SyncNowUseCase
import com.teamname.handa.presentation.components.LoadingIndicator
import com.teamname.handa.presentation.components.OfflineBanner
import com.teamname.handa.presentation.components.SyncStatusBadge
import com.teamname.handa.presentation.components.formatTimestamp
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class SyncQueueUiState(
    val isLoading: Boolean = true,
    val items: List<IncidentReport> = emptyList(),
    val isOffline: Boolean = false
)

@HiltViewModel
class SyncQueueViewModel @Inject constructor(
    getPendingSyncItems: GetPendingSyncItemsUseCase,
    observeNetwork: ObserveNetworkUseCase,
    private val syncNow: SyncNowUseCase
) : ViewModel() {

    val uiState: StateFlow<SyncQueueUiState> = combine(
        getPendingSyncItems().catch { emit(emptyList()) },
        observeNetwork().catch { emit(true) }
    ) { items, isOnline ->
        SyncQueueUiState(isLoading = false, items = items, isOffline = !isOnline)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SyncQueueUiState())

    fun onSyncNow() = syncNow()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyncQueueScreen(
    onBack: () -> Unit,
    onOpenReport: (String) -> Unit,
    viewModel: SyncQueueViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sync Queue") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            OfflineBanner(isOffline = state.isOffline, pendingCount = state.items.size)
            when {
                state.isLoading -> LoadingIndicator()
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = viewModel::onSyncNow,
                                enabled = !state.isOffline && state.items.isNotEmpty(),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (state.isOffline) "Waiting for a connection" else "Sync now")
                            }
                            if (state.items.isEmpty()) {
                                Text("Everything is synced. Reports you file offline will wait here.")
                            } else {
                                Text(
                                    "Uploads run in the background and wait for a connection. You can also sync now.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                    items(state.items, key = { it.id }) { report ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenReport(report.id) },
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(report.category.label, style = MaterialTheme.typography.titleMedium)
                                    SyncStatusBadge(report.syncStatus)
                                }
                                Text(report.description, style = MaterialTheme.typography.bodyMedium, maxLines = 2)
                                Text(
                                    text = formatTimestamp(report.createdAt),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
