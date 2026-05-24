package com.eneko.proyecthub.presentation.developer.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eneko.proyecthub.core.result.DomainException
import com.eneko.proyecthub.core.result.UiState
import com.eneko.proyecthub.domain.model.Application
import com.eneko.proyecthub.domain.model.Project
import com.eneko.proyecthub.domain.repository.ProjectRepository
import com.eneko.proyecthub.domain.usecase.developer.ApplyToProjectUseCase
import com.eneko.proyecthub.presentation.common.launchUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Detalle de un proyecto desde la vista del Developer. Carga el [Project]
 * por id y permite postular vía [ApplyToProjectUseCase].
 *
 *  - [project]: estado de carga del proyecto.
 *  - [applyState]: `null` mientras el usuario aún no ha pulsado "Postular";
 *    luego transiciona `Loading → Success/Error`. Cuando llega `Success`, la
 *    UI puede mostrar confirmación y deshabilitar el botón para evitar dobles
 *    inserciones (que el constraint `unique_developer_project_application`
 *    bloquearía con un `Conflict`).
 */
class ProjectDetailViewModel(
    private val projectId: Long,
    private val developerId: String,
    private val projects: ProjectRepository,
    private val apply: ApplyToProjectUseCase,
) : ViewModel() {

    private val _project = MutableStateFlow<UiState<Project>>(UiState.Loading)
    val project: StateFlow<UiState<Project>> = _project.asStateFlow()

    private val _applyState = MutableStateFlow<UiState<Application>?>(null)
    val applyState: StateFlow<UiState<Application>?> = _applyState.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launchUiState(_project) { projects.getById(projectId) }
    }

    fun applyNow() {
        _applyState.value = UiState.Loading
        viewModelScope.launch {
            _applyState.value = try {
                UiState.Success(apply(projectId, developerId))
            } catch (e: DomainException) {
                UiState.Error(e.message ?: "Error desconocido.")
            } catch (e: Throwable) {
                UiState.Error(e.message ?: "Error inesperado.")
            }
        }
    }
}
