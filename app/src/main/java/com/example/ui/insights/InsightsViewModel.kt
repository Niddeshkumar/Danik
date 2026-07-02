package com.example.ui.insights

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.models.InsightCard
import com.example.repository.CommerceRepository
import com.example.repository.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class InsightsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CommerceRepository(application)

    private val _insightsState = MutableStateFlow<Resource<List<InsightCard>>>(Resource.Loading)
    val insightsState: StateFlow<Resource<List<InsightCard>>> = _insightsState.asStateFlow()

    init {
        loadInsights()
    }

    fun loadInsights(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            repository.getAiInsights(forceRefresh).collect {
                _insightsState.value = it
            }
        }
    }
}
