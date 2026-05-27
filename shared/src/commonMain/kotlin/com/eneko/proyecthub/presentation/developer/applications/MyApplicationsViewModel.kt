package com.eneko.proyecthub.presentation.developer.applications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eneko.proyecthub.core.result.UiState
import com.eneko.proyecthub.domain.usecase.developer.DeveloperApplication
import com.eneko.proyecthub.domain.usecase.developer.GetMyApplicationsUseCase
import com.eneko.proyecthub.presentation.common.launchRefresh
import com.eneko.proyecthub.presentation.common.launchUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MyApplicationsViewModel(
    private val developerId: String,
    private val getApplications: GetMyApplicationsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<DeveloperApplication>>>(UiState.Loading)
    val state: StateFlow<UiState<List<DeveloperApplication>>> = _state.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    init { viewModelScope.launchUiState(_state) { getApplications(developerId) } }

    fun refresh() {
        viewModelScope.launchRefresh(_state, _isRefreshing) { getApplications(developerId) }
    }
}
