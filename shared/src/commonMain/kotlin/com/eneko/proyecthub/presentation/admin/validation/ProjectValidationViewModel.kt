package com.eneko.proyecthub.presentation.admin.validation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eneko.proyecthub.core.result.DomainException
import com.eneko.proyecthub.core.result.UiState
import com.eneko.proyecthub.domain.model.Project
import com.eneko.proyecthub.domain.model.ProjectStatus
import com.eneko.proyecthub.domain.usecase.admin.GetPendingProjectsUseCase
import com.eneko.proyecthub.domain.usecase.admin.ValidateProjectUseCase
import com.eneko.proyecthub.presentation.common.launchRefresh
import com.eneko.proyecthub.presentation.common.launchUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProjectValidationViewModel(
    private val getPending: GetPendingProjectsUseCase,
    private val validate: ValidateProjectUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<Project>>>(UiState.Loading)
    val state: StateFlow<UiState<List<Project>>> = _state.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    init { viewModelScope.launchUiState(_state) { getPending() } }

    fun refresh() {
        viewModelScope.launchRefresh(_state, _isRefreshing) { getPending() }
    }
    fun approve(project: Project) = decide(project, ProjectStatus.VALIDATED)
    fun reject(project: Project) = decide(project, ProjectStatus.REJECTED)

    private fun decide(project: Project, target: ProjectStatus) {
        val current = (_state.value as? UiState.Success)?.data ?: return
        // Optimistic update.
        _state.value = UiState.Success(current.filterNot { it.id == project.id })
        viewModelScope.launch {
            try {
                validate(project.id, target)
            } catch (e: DomainException) {
                _state.value = UiState.Success(current)
                _state.value = UiState.Error(e.message ?: "Error desconocido.")
            } catch (e: Throwable) {
                _state.value = UiState.Success(current)
                _state.value = UiState.Error(e.message ?: "Error inesperado.")
            }
        }
    }
}
