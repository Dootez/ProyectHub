package com.eneko.proyecthub.presentation.company.candidate

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eneko.proyecthub.core.result.UiState
import com.eneko.proyecthub.domain.model.DeveloperProfile
import com.eneko.proyecthub.domain.usecase.company.ViewCandidateProfileUseCase
import com.eneko.proyecthub.presentation.common.launchUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Pantalla de detalle del candidato.
 *
 * **Importante**: al instanciar el ViewModel se invoca el caso de uso
 * [ViewCandidateProfileUseCase], que primero marca la postulación como `read`
 * en BBDD (UPDATE atómico) y después carga el perfil del developer.
 */
class CandidateDetailViewModel(
    private val developerId: String,
    private val projectId: Long,
    private val viewCandidateProfile: ViewCandidateProfileUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<DeveloperProfile>>(UiState.Loading)
    val state: StateFlow<UiState<DeveloperProfile>> = _state.asStateFlow()

    init {
        viewModelScope.launchUiState(_state) {
            viewCandidateProfile(developerId = developerId, projectId = projectId)
        }
    }
}
