package com.example.ui.print

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.models.PrintPayloadResponse
import com.example.repository.WorkshopRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PrintPreviewViewModel : ViewModel() {
    private val repository = WorkshopRepository()

    private val _printPayload = MutableStateFlow<PrintPayloadResponse?>(null)
    val printPayload = _printPayload.asStateFlow()

    private val _jobCard = MutableStateFlow<com.example.models.JobCard?>(null)
    val jobCard = _jobCard.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    fun loadPayload(jobCardId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            // Load both concurrently if possible, or sequentially
            val jobCardResult = repository.getJobCard(jobCardId)
            if (jobCardResult.isSuccess) {
                _jobCard.value = jobCardResult.getOrNull()
            } else {
                val errorMsg = jobCardResult.exceptionOrNull()?.message ?: "Unknown error"
                if (errorMsg.contains("unable to resolve host", ignoreCase = true) || errorMsg.contains("UnknownHostException", ignoreCase = true)) {
                    _error.value = "Network error: Unable to connect to server."
                } else {
                    _error.value = errorMsg
                }
            }
            
            val result = repository.getPrintPayload(jobCardId)
            if (result.isSuccess) {
                _printPayload.value = result.getOrNull()
            }
            // We do not set error if getPrintPayload fails because we only need jobCard to render the preview.
            _isLoading.value = false
        }
    }
}
