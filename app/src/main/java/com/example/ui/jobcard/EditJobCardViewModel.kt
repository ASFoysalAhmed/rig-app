package com.example.ui.jobcard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.models.*
import com.example.repository.WorkshopRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class EditJobCardUiState {
    object Loading : EditJobCardUiState()
    data class Success(val data: JobCardEditDataSlimResponse) : EditJobCardUiState()
    data class Error(val message: String) : EditJobCardUiState()
}

class EditJobCardViewModel(private val repository: WorkshopRepository = WorkshopRepository()) : ViewModel() {

    private val _uiState = MutableStateFlow<EditJobCardUiState>(EditJobCardUiState.Loading)
    val uiState: StateFlow<EditJobCardUiState> = _uiState.asStateFlow()

    private var currentJobId: Int = -1

    var selectedCustomerId = MutableStateFlow<Int?>(null)
    var selectedVehicleId = MutableStateFlow<Int?>(null)
    var selectedMechanicIds = MutableStateFlow<Set<Int>>(emptySet())
    var selectedStatus = MutableStateFlow<String>("pending")
    // Note: To keep track of problem items, we can use a MutableStateFlow of List<ProblemItem>
    var problemItems = MutableStateFlow<List<ProblemItem>>(emptyList())
    var notes = MutableStateFlow("")
    var vehicleOdometer = MutableStateFlow("")

    val saveState = MutableStateFlow<Boolean?>(null)

    fun loadJobCard(jobId: Int) {
        currentJobId = jobId
        viewModelScope.launch {
            _uiState.value = EditJobCardUiState.Loading
            val result = repository.getJobCardEditDataSlim(jobId)
            if (result.isSuccess) {
                val data = result.getOrNull()!!
                _uiState.value = EditJobCardUiState.Success(data)
                
                selectedCustomerId.value = data.lookups.selectedCustomerId
                selectedVehicleId.value = data.jobCard.vehicleId
                selectedMechanicIds.value = data.jobCard.mechanicTeam?.mapNotNull { it.id }?.toSet() ?: emptySet()
                if (data.jobCard.mechanicId != null) {
                    selectedMechanicIds.value = selectedMechanicIds.value + data.jobCard.mechanicId
                }
                selectedStatus.value = data.jobCard.status ?: "pending"
                problemItems.value = data.jobCard.problemItems ?: emptyList()
                notes.value = data.jobCard.notes ?: ""
                vehicleOdometer.value = data.jobCard.vehicleOdometer?.toString() ?: ""
            } else {
                _uiState.value = EditJobCardUiState.Error(result.exceptionOrNull()?.message ?: "Unknown error")
            }
        }
    }

    fun onCustomerChanged(customerId: Int) {
        selectedCustomerId.value = customerId
        selectedVehicleId.value = null
        viewModelScope.launch {
            val currentState = _uiState.value
            if (currentState is EditJobCardUiState.Success) {
                val result = repository.getJobCardEditDataSlim(currentJobId, customerId)
                if (result.isSuccess) {
                    val newData = result.getOrNull()!!
                    _uiState.value = EditJobCardUiState.Success(
                        currentState.data.copy(
                            lookups = currentState.data.lookups.copy(
                                selectedCustomerVehicles = newData.lookups.selectedCustomerVehicles
                            )
                        )
                    )
                }
            }
        }
    }

    fun saveChanges() {
        val odo = vehicleOdometer.value.toIntOrNull()
        val request = UpdateJobCardRequest(
            customerId = selectedCustomerId.value,
            vehicleId = selectedVehicleId.value,
            mechanicIds = selectedMechanicIds.value.toList().takeIf { it.isNotEmpty() },
            status = selectedStatus.value,
            problemItems = problemItems.value,
            notes = notes.value,
            vehicleOdometer = odo
        )

        viewModelScope.launch {
            val res = repository.updateJobCard(currentJobId, request)
            if (res.isSuccess) {
                saveState.value = true
                loadJobCard(currentJobId)
            } else {
                saveState.value = false
            }
        }
    }
}
