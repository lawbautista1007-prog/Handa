package com.teamname.handa.presentation.screens.home

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.teamname.handa.domain.model.EvacuationCenter
import com.teamname.handa.presentation.components.LoadingIndicator
import com.teamname.handa.presentation.components.OfflineBanner

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNewReport: () -> Unit,
    onOpenHotlines: () -> Unit,
    onOpenAlerts: () -> Unit,
    onOpenChecklist: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenSyncQueue: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Evacuation Centers") },
                actions = {
                    IconButton(onClick = onOpenHotlines) {
                        Icon(Icons.Default.Phone, contentDescription = "Hotlines")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNewReport,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Report incident") }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            // Driven by NetworkMonitor + pending count from Room.
            OfflineBanner(isOffline = state.isOffline, pendingCount = state.pendingSyncCount)
            when {
                state.isLoading -> LoadingIndicator()
                state.errorMessage != null -> Text(
                    text = state.errorMessage.orEmpty(),
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.error
                )
                else -> CenterList(
                    centers = state.centers,
                    pendingCount = state.pendingSyncCount,
                    onOpenHotlines = onOpenHotlines,
                    onOpenAlerts = onOpenAlerts,
                    onOpenChecklist = onOpenChecklist,
                    onOpenReports = onOpenReports,
                    onOpenSyncQueue = onOpenSyncQueue
                )
            }
        }
    }
}

@Composable
private fun CenterList(
    centers: List<EvacuationCenter>,
    pendingCount: Int,
    onOpenHotlines: () -> Unit,
    onOpenAlerts: () -> Unit,
    onOpenChecklist: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenSyncQueue: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            QuickActions(
                pendingCount = pendingCount,
                onOpenHotlines = onOpenHotlines,
                onOpenAlerts = onOpenAlerts,
                onOpenChecklist = onOpenChecklist,
                onOpenReports = onOpenReports,
                onOpenSyncQueue = onOpenSyncQueue
            )
        }
        items(centers, key = { it.id }) { CenterCard(it) }
    }
}

@Composable
private fun QuickActions(
    pendingCount: Int,
    onOpenHotlines: () -> Unit,
    onOpenAlerts: () -> Unit,
    onOpenChecklist: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenSyncQueue: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedButton(onClick = onOpenAlerts) { Text("Alerts") }
        OutlinedButton(onClick = onOpenChecklist) { Text("Checklist") }
        OutlinedButton(onClick = onOpenReports) { Text("My reports") }
        OutlinedButton(onClick = onOpenHotlines) { Text("Hotlines") }
        OutlinedButton(onClick = onOpenSyncQueue) {
            Text(if (pendingCount > 0) "Sync ($pendingCount)" else "Sync")
        }
    }
}

@Composable
private fun CenterCard(center: EvacuationCenter) {
    Card(Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(center.name, style = MaterialTheme.typography.titleMedium)
            Text(center.address, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = if (center.isFull) "FULL" else "${center.availableSlots} slots available",
                style = MaterialTheme.typography.labelLarge,
                color = if (center.isFull) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            )
            Text("Hotline: ${center.contactNumber}", style = MaterialTheme.typography.bodySmall)
        }
    }
}
