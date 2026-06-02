package com.example.ui.jobcard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.models.*
import com.example.repository.WorkshopRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed class QuickAddUiState {
    object Idle : QuickAddUiState()
    object Loading : QuickAddUiState()
    data class FoundExisting(val vehicle: Vehicle, val customer: Customer) : QuickAddUiState()
    data class NeedsNew(val plate: String) : QuickAddUiState()
    data class SubmitSuccess(val jobCardId: Int) : QuickAddUiState()
    data class Error(val message: String) : QuickAddUiState()
}

class QuickAddViewModel : ViewModel() {
    private val repository = WorkshopRepository()

    private val _uiState = MutableStateFlow<QuickAddUiState>(QuickAddUiState.Idle)
    val uiState = _uiState.asStateFlow()

    // Form states for New
    val selectedExistingCustomerId = MutableStateFlow<Int?>(null)
    val customerVehicles = MutableStateFlow<List<Vehicle>>(emptyList())
    val selectedCustomerVehicleId = MutableStateFlow<Int?>(null)
    val newCustomerName = MutableStateFlow("")
    val newCustomerPhone = MutableStateFlow("")
    val newCustomerEmail = MutableStateFlow("")
    val newCustomerAddress = MutableStateFlow("")

    val newVehicleMake = MutableStateFlow("")
    val newVehicleModel = MutableStateFlow("")
    val newVehicleYear = MutableStateFlow("")
    val newVehicleOdometer = MutableStateFlow("")
    
    // Problems
    val problemItems = MutableStateFlow<List<ProblemItem>>(emptyList())
    val currentProblemInput = MutableStateFlow("")
    
    val notes = MutableStateFlow("")

    // Generic Job Card details
    val status = MutableStateFlow("pending")
    val selectedMechanicId = MutableStateFlow<Int?>(null)
    val selectedMechanicTeam = MutableStateFlow<Set<Int>>(emptySet())
    val checkIn = MutableStateFlow("")
    val checkOut = MutableStateFlow("")
    
    val mechanics = MutableStateFlow<List<Mechanic>>(emptyList())
    val customers = MutableStateFlow<List<Customer>>(emptyList())
    // Add fetching on init
    init {
        viewModelScope.launch {
            val result = repository.getMechanics()
            if (result.isSuccess) {
                mechanics.value = result.getOrNull() ?: emptyList()
            }
        }
        viewModelScope.launch {
            val res = repository.getCustomers()
            if (res.isSuccess) {
                customers.value = res.getOrNull() ?: emptyList()
            }
        }
    }
    
    fun onCustomerSelected(customerId: Int?) {
        selectedExistingCustomerId.value = customerId
        selectedCustomerVehicleId.value = null
        if (customerId != null) {
            viewModelScope.launch {
                val res = repository.getCustomerVehicles(customerId)
                if (res.isSuccess) {
                    customerVehicles.value = res.getOrNull() ?: emptyList()
                } else {
                    customerVehicles.value = emptyList()
                }
            }
        } else {
            customerVehicles.value = emptyList()
        }
    }

    fun searchPlate(plate: String) {
        viewModelScope.launch {
            _uiState.value = QuickAddUiState.Loading
            val plateClean = plate.replace(Regex("[^A-Z0-9]"), "").uppercase()
            val vehicleResult = repository.findVehicleByPlate(plateClean)
            
            if (vehicleResult.isSuccess) {
                val vehicle = vehicleResult.getOrNull()
                if (vehicle != null && vehicle.customerId != null) {
                    val customerResult = repository.loadCustomer(vehicle.customerId)
                    if (customerResult.isSuccess) {
                        _uiState.value = QuickAddUiState.FoundExisting(vehicle, customerResult.getOrNull()!!)
                    } else {
                        // Customer load failed, maybe fallback to needs new, or error
                        _uiState.value = QuickAddUiState.Error("Found vehicle but failed to load customer.")
                    }
                } else {
                    _uiState.value = QuickAddUiState.NeedsNew(plateClean)
                }
            } else {
                _uiState.value = QuickAddUiState.NeedsNew(plateClean)
            }
        }
    }

    fun addProblem() {
        val problem = currentProblemInput.value.trim()
        if (problem.isNotEmpty()) {
            val current = problemItems.value.toMutableList()
            current.add(ProblemItem(name = problem, quantity = 1))
            problemItems.value = current
            currentProblemInput.value = ""
        }
    }
    
    fun removeProblem(item: ProblemItem) {
        val current = problemItems.value.toMutableList()
        current.remove(item)
        problemItems.value = current
    }

    fun submitJobCard() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.value = QuickAddUiState.Loading
            try {
                val request = when (state) {
                    is QuickAddUiState.FoundExisting -> {
                        JobCardCreateRequest(
                            customerId = state.customer.id,
                            vehicleId = state.vehicle.id,
                            mechanicId = selectedMechanicId.value,
                            mechanicTeam = selectedMechanicTeam.value.toList().takeIf { it.isNotEmpty() },
                            problemItems = problemItems.value,
                            notes = notes.value,
                            status = status.value,
                            checkIn = checkIn.value.takeIf { it.isNotBlank() },
                            checkOut = checkOut.value.takeIf { it.isNotBlank() }
                        )
                    }
                    is QuickAddUiState.NeedsNew -> {
                        val newCustomer = if (selectedExistingCustomerId.value == null) {
                            Customer(
                                name = newCustomerName.value,
                                phone = newCustomerPhone.value,
                                email = newCustomerEmail.value,
                                address = newCustomerAddress.value
                            )
                        } else null
                        
                        val newVehicle = if (selectedCustomerVehicleId.value == null) {
                            Vehicle(
                                numberPlate = state.plate,
                                make = newVehicleMake.value,
                                model = newVehicleModel.value,
                                year = newVehicleYear.value,
                                vin = "",
                                odometer = newVehicleOdometer.value.toIntOrNull()
                            )
                        } else null
                        
                        JobCardCreateRequest(
                            customerId = selectedExistingCustomerId.value,
                            vehicleId = selectedCustomerVehicleId.value,
                            newCustomer = newCustomer,
                            newVehicle = newVehicle,
                            mechanicId = selectedMechanicId.value,
                            mechanicTeam = selectedMechanicTeam.value.toList().takeIf { it.isNotEmpty() },
                            problemItems = problemItems.value,
                            notes = notes.value,
                            status = status.value,
                            checkIn = checkIn.value.takeIf { it.isNotBlank() },
                            checkOut = checkOut.value.takeIf { it.isNotBlank() }
                        )
                    }
                    else -> throw IllegalStateException("Invalid state for submit")
                }

                val result = repository.createJobCard(request)
                if (result.isSuccess) {
                    val jobCard = result.getOrNull()
                    if (jobCard?.id != null) {
                        _uiState.value = QuickAddUiState.SubmitSuccess(jobCard.id)
                    } else {
                        _uiState.value = QuickAddUiState.Error("Job card created but ID is null")
                    }
                } else {
                    val errorMsg = result.exceptionOrNull()?.message ?: "Unknown error"
                    if (errorMsg.contains("unable to resolve host", ignoreCase = true) || errorMsg.contains("UnknownHostException", ignoreCase = true)) {
                        _uiState.value = QuickAddUiState.Error("Network error: Unable to connect to server.")
                    } else {
                        _uiState.value = QuickAddUiState.Error(errorMsg)
                    }
                }
            } catch (e: Exception) {
                val errorMsg = e.message ?: "Exception occurred"
                if (errorMsg.contains("unable to resolve host", ignoreCase = true) || errorMsg.contains("UnknownHostException", ignoreCase = true)) {
                    _uiState.value = QuickAddUiState.Error("Network error: Unable to connect to server.")
                } else {
                    _uiState.value = QuickAddUiState.Error(errorMsg)
                }
            }
        }
    }

    fun reset() {
        _uiState.value = QuickAddUiState.Idle
        // Reset fields
        selectedExistingCustomerId.value = null
        selectedCustomerVehicleId.value = null
        customerVehicles.value = emptyList()
        newCustomerName.value = ""
        newCustomerPhone.value = ""
        newCustomerEmail.value = ""
        newCustomerAddress.value = ""
        newVehicleMake.value = ""
        newVehicleModel.value = ""
        newVehicleYear.value = ""
        newVehicleOdometer.value = ""
        problemItems.value = emptyList()
        notes.value = ""
        status.value = "pending"
        selectedMechanicId.value = null
        selectedMechanicTeam.value = emptySet()
        checkIn.value = ""
        checkOut.value = ""
    }
}
