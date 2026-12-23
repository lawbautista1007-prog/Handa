package com.teamname.handa.presentation.screens.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.teamname.handa.domain.model.ReportCategory
import com.teamname.handa.domain.usecase.CreateReportInput
import com.teamname.handa.domain.usecase.CreateReportUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

data class ReportFormUiState(
    val category: ReportCategory = ReportCategory.FLOOD,
    val description: String = "",
    val latitudeText: String = "",
    val longitudeText: String = "",
    val photoLocalPath: String? = null,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null
)

sealed interface ReportFormEvent {
    data class Submitted(val reportId: String) : ReportFormEvent
}

@HiltViewModel
class ReportFormViewModel @Inject constructor(
    private val createReport: CreateReportUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportFormUiState())
    val uiState: StateFlow<ReportFormUiState> = _uiState.asStateFlow()

    private val _events = Channel<ReportFormEvent>(Channel.BUFFERED)
    val events: Flow<ReportFormEvent> = _events.receiveAsFlow()

    fun onCategorySelected(category: ReportCategory) =
        _uiState.update { it.copy(category = category, errorMessage = null) }

    fun onDescriptionChanged(value: String) =
        _uiState.update { it.copy(description = value, errorMessage = null) }

    fun onLatitudeChanged(value: String) =
        _uiState.update { it.copy(latitudeText = value, errorMessage = null) }

    fun onLongitudeChanged(value: String) =
        _uiState.update { it.copy(longitudeText = value, errorMessage = null) }

    fun onLocationPicked(latitude: Double, longitude: Double) = _uiState.update {
        it.copy(
            latitudeText = String.format(Locale.US, "%.6f", latitude),
            longitudeText = String.format(Locale.US, "%.6f", longitude),
            errorMessage = null
        )
    }

    fun onPhotoPicked(path: String) =
        _uiState.update { it.copy(photoLocalPath = path, errorMessage = null) }

    fun onPhotoRemoved() = _uiState.update { it.copy(photoLocalPath = null) }

    fun onError(message: String) = _uiState.update { it.copy(errorMessage = message) }

    fun submit() {
        val current = _uiState.value
        if (current.isSubmitting) return

        val description = current.description.trim()
        if (description.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Describe the incident first.") }
            return
        }
        val latitude = current.latitudeText.trim().replace(',', '.').toDoubleOrNull()
        val longitude = current.longitudeText.trim().replace(',', '.').toDoubleOrNull()
        if (latitude == null || longitude == null || latitude !in -90.0..90.0 || longitude !in -180.0..180.0) {
            _uiState.update {
                it.copy(errorMessage = "Enter a valid latitude (-90 to 90) and longitude (-180 to 180), or use your GPS.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            try {
                val report = createReport(
                    CreateReportInput(
                        category = current.category,
                        description = description,
                        latitude = latitude,
                        longitude = longitude,
                        photoLocalPath = current.photoLocalPath
                    )
                )
                _uiState.update { it.copy(isSubmitting = false) }
                _events.send(ReportFormEvent.Submitted(report.id))
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = e.message ?: "Could not save the report. Please try again."
                    )
                }
            }
        }
    }
}
