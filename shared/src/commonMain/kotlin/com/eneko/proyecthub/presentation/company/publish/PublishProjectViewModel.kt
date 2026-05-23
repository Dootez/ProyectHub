package com.eneko.proyecthub.presentation.company.publish

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eneko.proyecthub.core.result.DomainException
import com.eneko.proyecthub.core.result.UiState
import com.eneko.proyecthub.domain.model.Project
import com.eneko.proyecthub.domain.model.ProjectStatus
import com.eneko.proyecthub.domain.usecase.company.CreateProjectUseCase
import com.eneko.proyecthub.domain.usecase.company.UpdateProjectUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Formulario de publicación / edición. Si [existing] es nulo se trata de un
 * alta (FAB en la lista). Si trae id, es una edición y el `status` se
 * preserva.
 */
class PublishProjectViewModel(
    private val companyId: String,
    private val createProject: CreateProjectUseCase,
    private val updateProject: UpdateProjectUseCase,
    existing: Project? = null,
) : ViewModel() {

    private val isEditing: Boolean = existing != null

    private val _draft = MutableStateFlow(
        existing ?: Project(
            id = 0L,
            companyId = companyId,
            title = "",
            description = "",
            techStack = emptyList(),
            experienceLevel = "junior",
            budget = 0.0,
            status = ProjectStatus.PENDING,
        )
    )
    val draft: StateFlow<Project> = _draft.asStateFlow()

    private val _state = MutableStateFlow<UiState<Project>?>(null)
    val state: StateFlow<UiState<Project>?> = _state.asStateFlow()

    fun onTitleChange(v: String) { _draft.value = _draft.value.copy(title = v) }
    fun onDescriptionChange(v: String) { _draft.value = _draft.value.copy(description = v) }
    fun onBudgetChange(v: Double) { _draft.value = _draft.value.copy(budget = v) }
    fun onLevelChange(v: String) { _draft.value = _draft.value.copy(experienceLevel = v) }
    fun onTechStackChange(v: List<String>) { _draft.value = _draft.value.copy(techStack = v) }

    fun save() {
        val current = _draft.value
        _state.value = UiState.Loading
        viewModelScope.launch {
            _state.value = try {
                UiState.Success(
                    if (isEditing) updateProject(current) else createProject(current)
                )
            } catch (e: DomainException) {
                UiState.Error(e.message ?: "Error desconocido.")
            } catch (e: Throwable) {
                UiState.Error(e.message ?: "Error inesperado.")
            }
        }
    }
}
