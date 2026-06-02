package com.example.ui.jobcard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.models.JobCard
import com.example.repository.WorkshopRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class JobCardsListViewModel : ViewModel() {
    private val repository = WorkshopRepository()

    private val _jobCards = MutableStateFlow<List<JobCard>>(emptyList())
    val jobCards = _jobCards.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    // Filters
    val searchQuery = MutableStateFlow("")
    val statusFilter = MutableStateFlow<String?>(null)

    init {
        loadJobCards()
    }

    fun loadJobCards() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val search = searchQuery.value.ifBlank { null }
            val status = statusFilter.value
            val result = repository.getJobCards(search = search, status = status)
            if (result.isSuccess) {
                _jobCards.value = result.getOrNull() ?: emptyList()
            } else {
                val errorMsg = result.exceptionOrNull()?.message ?: "Failed to fetch job cards"
                if (errorMsg.contains("unable to resolve host", ignoreCase = true) || errorMsg.contains("UnknownHostException", ignoreCase = true)) {
                    _error.value = "Network error: Unable to connect to server. Please check your internet connection or server address in Settings."
                } else {
                    _error.value = errorMsg
                }
            }
            _isLoading.value = false
        }
    }

    fun setStatusFilter(status: String?) {
        statusFilter.value = status
        loadJobCards()
    }

    fun setSearchQuery(query: String) {
        searchQuery.value = query
        // Normally we'd debounce this, let's just trigger load on explicit action or button click
    }
}
