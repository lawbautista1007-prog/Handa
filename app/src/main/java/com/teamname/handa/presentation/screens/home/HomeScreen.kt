package com.teamname.handa.presentation.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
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
fun HomeScreen(viewModel: HomeViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Evacuation Centers") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding)) {
            OfflineBanner(isOffline = false) // wired to NetworkMonitor in Week 7-8
            when {
                state.isLoading -> LoadingIndicator()
                state.errorMessage != null -> Text(state.errorMessage!!, Modifier.padding(16.dp), color = MaterialTheme.colorScheme.error)
                else -> CenterList(state.centers)
            }
        }
    }
}

@Composable
private fun CenterList(centers: List<EvacuationCenter>) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(centers, key = { it.id }) { CenterCard(it) }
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
            Text("Contact: ${center.contactNumber}", style = MaterialTheme.typography.bodyMedium)
        }
    }
}
