package com.eneko.proyecthub.presentation.developer.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eneko.proyecthub.core.result.UiState
import com.eneko.proyecthub.domain.model.Project
import com.eneko.proyecthub.domain.repository.ApplicationRepository
import com.eneko.proyecthub.domain.usecase.developer.GetValidatedProjectsUseCase
import com.eneko.proyecthub.presentation.common.launchRefresh
import com.eneko.proyecthub.presentation.common.launchUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FeedFilters(
    val skills: List<String> = emptyList(),
    val experienceLevel: String? = null,
    val minBudget: Double? = null,
)

class HomeFeedViewModel(
    private val getProjects: GetValidatedProjectsUseCase,
    private val applicationRepository: ApplicationRepository,
    private val developerId: String,
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<Project>>>(UiState.Loading)
    val state: StateFlow<UiState<List<Project>>> = _state.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _filters = MutableStateFlow(FeedFilters())
    val filters: StateFlow<FeedFilters> = _filters.asStateFlow()

    /**
     * IDs de proyectos a los que este developer ya se ha postulado.
     * Se carga junto con los proyectos del feed y se actualiza optimistamente
     * cuando el developer se postula desde [ProjectDetailScreen].
     */
    private val _appliedProjectIds = MutableStateFlow<Set<Long>>(emptySet())
    val appliedProjectIds: StateFlow<Set<Long>> = _appliedProjectIds.asStateFlow()

    /**
     * IDs de proyectos que el developer ha visitado en esta sesión.
     * No persiste en BBDD — solo es visual para orientar la navegación.
     */
    private val _visitedProjectIds = MutableStateFlow<Set<Long>>(emptySet())
    val visitedProjectIds: StateFlow<Set<Long>> = _visitedProjectIds.asStateFlow()

    init { initialLoad() }

    fun updateFilters(newFilters: FeedFilters) {
        _filters.value = newFilters
        // Cambio de filtros = consulta distinta, pinta Loading para que se
        // note que el feed se está re-construyendo.
        initialLoad()
    }

    /** Pull-to-refresh: no transiciona a Loading; el indicador de PTR comunica el progreso. */
    fun refresh() {
        viewModelScope.launchRefresh(_state, _isRefreshing) { fetch() }
        loadAppliedIds()
    }

    /** Marca un proyecto como visitado localmente. */
    fun markVisited(projectId: Long) {
        _visitedProjectIds.value = _visitedProjectIds.value + projectId
    }

    private fun initialLoad() {
        viewModelScope.launchUiState(_state) { fetch() }
        loadAppliedIds()
    }

    private fun loadAppliedIds() {
        viewModelScope.launch {
            try {
                val apps = applicationRepository.getByDeveloper(developerId)
                _appliedProjectIds.value = apps.map { it.projectId }.toSet()
            } catch (_: Exception) {
                // Si falla, simplemente no mostramos etiquetas "Ya aplicado".
                // No interrumpir el feed principal por este error secundario.
            }
        }
    }

    private suspend fun fetch(): List<Project> {
        val f = _filters.value
        return getProjects(
            skills = f.skills,
            experienceLevel = f.experienceLevel,
            minBudget = f.minBudget,
        )
    }
}
