package com.teamname.handa.presentation.screens.reports

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.teamname.handa.domain.model.IncidentReport
import com.teamname.handa.domain.usecase.DeleteReportUseCase
import com.teamname.handa.domain.usecase.GetReportUseCase
import com.teamname.handa.presentation.components.LoadingIndicator
import com.teamname.handa.presentation.components.SyncStatusBadge
import com.teamname.handa.presentation.components.formatTimestamp
import com.teamname.handa.presentation.navigation.Destination
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

data class ReportDetailUiState(
    val isLoading: Boolean = true,
    val report: IncidentReport? = null,
    val isDeleting: Boolean = false
)

@HiltViewModel
class ReportDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    getReport: GetReportUseCase,
    private val deleteReport: DeleteReportUseCase
) : ViewModel() {

    private val reportId: String = checkNotNull(savedStateHandle[Destination.ReportDetail.ARG_REPORT_ID])

    val uiState: StateFlow<ReportDetailUiState> = getReport(reportId)
        .map { ReportDetailUiState(isLoading = false, report = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReportDetailUiState())

    private val _events = Channel<Unit>(Channel.BUFFERED)
    val deletedEvents: Flow<Unit> = _events.receiveAsFlow()

    fun onDelete() {
        viewModelScope.launch {
            deleteReport(reportId)
            _events.send(Unit)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportDetailScreen(
    onBack: () -> Unit,
    onDeleted: () -> Unit,
    viewModel: ReportDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.deletedEvents.collect { onDeleted() }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete this report?") },
            text = { Text("It is removed from this phone now and deleted from the server on the next sync.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.onDelete()
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Report Detail") },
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
            val report = state.report
            when {
                state.isLoading -> LoadingIndicator()
                report == null -> Text("Report not found.", Modifier.padding(16.dp))
                else -> Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(report.category.label, style = MaterialTheme.typography.headlineSmall)
                        SyncStatusBadge(report.syncStatus)
                    }
                    Text(report.description, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = String.format(
                            Locale.US,
                            "Location: %.5f, %.5f",
                            report.latitude,
                            report.longitude
                        ),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Photo: ${if (report.photoLocalPath != null) "attached" else "none"}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    report.photoRemoteUrl?.let { url ->
                        Text("Uploaded photo: $url", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("Status: ${report.status.label}", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "Created: ${formatTimestamp(report.createdAt)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "Updated: ${formatTimestamp(report.updatedAt)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedButton(
                        onClick = { showDeleteDialog = true },
                        enabled = !state.isDeleting
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                        Text("  Delete report")
                    }
                }
            }
        }
    }
}
