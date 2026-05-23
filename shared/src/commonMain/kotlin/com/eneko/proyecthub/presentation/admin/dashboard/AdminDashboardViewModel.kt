package com.eneko.proyecthub.presentation.admin.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eneko.proyecthub.core.result.UiState
import com.eneko.proyecthub.domain.model.AdminMetrics
import com.eneko.proyecthub.domain.usecase.admin.GetAdminMetricsUseCase
import com.eneko.proyecthub.presentation.common.launchUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AdminDashboardViewModel(
    private val getMetrics: GetAdminMetricsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<AdminMetrics>>(UiState.Loading)
    val state: StateFlow<UiState<AdminMetrics>> = _state.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launchUiState(_state) { getMetrics() }
    }
}
