package com.example.ui.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.models.DashboardMetrics
import com.example.repository.CommerceRepository
import com.example.repository.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DashboardViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CommerceRepository(application)

    private val _dashboardState = MutableStateFlow<Resource<DashboardMetrics>>(Resource.Loading)
    val dashboardState: StateFlow<Resource<DashboardMetrics>> = _dashboardState.asStateFlow()

    val currentCurrency: StateFlow<String> = repository.currentCurrency.stateIn(
        scope = viewModelScope,
        started = kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000),
        initialValue = "USD"
    )

    val currentBusinessName: StateFlow<String> = repository.currentBusinessName.stateIn(
        scope = viewModelScope,
        started = kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000),
        initialValue = "CommerceInsight AI"
    )

    init {
        loadDashboardData()
    }

    fun loadDashboardData(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            repository.getDashboardData(forceRefresh).collect {
                _dashboardState.value = it
            }
        }
    }
}
