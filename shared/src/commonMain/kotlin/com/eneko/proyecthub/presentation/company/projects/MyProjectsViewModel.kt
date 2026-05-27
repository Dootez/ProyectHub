package com.eneko.proyecthub.presentation.company.projects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eneko.proyecthub.core.result.UiState
import com.eneko.proyecthub.domain.model.Project
import com.eneko.proyecthub.domain.usecase.company.GetMyProjectsUseCase
import com.eneko.proyecthub.presentation.common.launchRefresh
import com.eneko.proyecthub.presentation.common.launchUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Lista de ofertas publicadas por la empresa autenticada. */
class MyProjectsViewModel(
    private val companyId: String,
    private val getMyProjects: GetMyProjectsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<Project>>>(UiState.Loading)
    val state: StateFlow<UiState<List<Project>>> = _state.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    init { viewModelScope.launchUiState(_state) { getMyProjects(companyId) } }

    fun refresh() {
        viewModelScope.launchRefresh(_state, _isRefreshing) { getMyProjects(companyId) }
    }
}
