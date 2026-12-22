package com.teamname.handa.presentation.screens.alerts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.teamname.handa.domain.model.Alert
import com.teamname.handa.domain.usecase.GetAlertUseCase
import com.teamname.handa.domain.usecase.MarkAlertReadUseCase
import com.teamname.handa.presentation.components.LoadingIndicator
import com.teamname.handa.presentation.components.formatTimestamp
import com.teamname.handa.presentation.navigation.Destination
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AlertDetailUiState(
    val isLoading: Boolean = true,
    val alert: Alert? = null
)

@HiltViewModel
class AlertDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    getAlert: GetAlertUseCase,
    private val markAlertRead: MarkAlertReadUseCase
) : ViewModel() {

    private val alertId: String = checkNotNull(savedStateHandle[Destination.AlertDetail.ARG_ALERT_ID])

    val uiState: StateFlow<AlertDetailUiState> = getAlert(alertId)
        .map { AlertDetailUiState(isLoading = false, alert = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AlertDetailUiState())

    init {
        // Opening an alert marks it as read.
        viewModelScope.launch { markAlertRead(alertId) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertDetailScreen(
    onBack: () -> Unit,
    viewModel: AlertDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Alert Detail") },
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
            val alert = state.alert
            when {
                state.isLoading -> LoadingIndicator()
                alert == null -> Text("Alert not found.", Modifier.padding(16.dp))
                else -> Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SeverityBadge(alert.severity)
                    Text(alert.title, style = MaterialTheme.typography.headlineSmall)
                    Text(formatTimestamp(alert.receivedAt), style = MaterialTheme.typography.labelMedium)
                    Text(alert.message, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = "Type: ${alert.type.name.replace('_', ' ')}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}
