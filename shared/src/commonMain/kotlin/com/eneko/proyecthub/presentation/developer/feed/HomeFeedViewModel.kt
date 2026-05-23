package com.eneko.proyecthub.presentation.developer.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eneko.proyecthub.core.result.UiState
import com.eneko.proyecthub.domain.model.Project
import com.eneko.proyecthub.domain.usecase.developer.GetValidatedProjectsUseCase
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

    private val _filters = MutableStateFlow(FeedFilters())
    val filters: StateFlow<FeedFilters> = _filters.asStateFlow()

    init { reload() }

    fun updateFilters(newFilters: FeedFilters) {
        _filters.value = newFilters
        reload()
    }

    private fun reload() {
        val f = _filters.value
        viewModelScope.launchUiState(_state) {
            getProjects(skills = f.skills, experienceLevel = f.experienceLevel, minBudget = f.minBudget)
        }
    }
}
