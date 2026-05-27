package com.eneko.proyecthub.presentation.developer.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eneko.proyecthub.core.result.UiState
import com.eneko.proyecthub.domain.model.Project
import com.eneko.proyecthub.domain.usecase.developer.GetValidatedProjectsUseCase
import com.eneko.proyecthub.presentation.common.launchRefresh
import com.eneko.proyecthub.presentation.common.launchUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class FeedFilters(
    val skills: List<String> = emptyList(),
    val experienceLevel: String? = null,
    val minBudget: Double? = null,
)

class HomeFeedViewModel(
    private val getProjects: GetValidatedProjectsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<Project>>>(UiState.Loading)
    val state: StateFlow<UiState<List<Project>>> = _state.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _filters = MutableStateFlow(FeedFilters())
    val filters: StateFlow<FeedFilters> = _filters.asStateFlow()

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
    }

    private fun initialLoad() {
        viewModelScope.launchUiState(_state) { fetch() }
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
