package com.eneko.proyecthub.presentation.company.candidates

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eneko.proyecthub.core.result.DomainException
import com.eneko.proyecthub.core.result.UiState
import com.eneko.proyecthub.domain.model.ApplicationStatus
import com.eneko.proyecthub.domain.usecase.company.Candidate
import com.eneko.proyecthub.domain.usecase.company.GetCandidatesUseCase
import com.eneko.proyecthub.domain.usecase.company.UpdateApplicationStatusUseCase
import com.eneko.proyecthub.presentation.common.launchRefresh
import com.eneko.proyecthub.presentation.common.launchUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CandidatesViewModel(
    private val projectId: Long,
    private val getCandidates: GetCandidatesUseCase,
    private val updateStatus: UpdateApplicationStatusUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<Candidate>>>(UiState.Loading)
    val state: StateFlow<UiState<List<Candidate>>> = _state.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    init { viewModelScope.launchUiState(_state) { getCandidates(projectId) } }

    fun refresh() {
        viewModelScope.launchRefresh(_state, _isRefreshing) { getCandidates(projectId) }
    }

    fun changeStatus(candidate: Candidate, target: ApplicationStatus) {
        val current = (_state.value as? UiState.Success)?.data ?: return
        _state.value = UiState.Success(
            current.map {
                if (it.application.id == candidate.application.id) {
                    it.copy(application = it.application.copy(status = target))
                } else it
            }
        )
        viewModelScope.launch {
            try {
                updateStatus(candidate.application.id, target)
            } catch (e: DomainException) {
                _state.value = UiState.Success(current)
                _state.value = UiState.Error(e.message ?: "Error desconocido.")
            }
        }
    }

    /**
     * Reflejo local de la transición `unread → read` que realiza
     * [com.eneko.proyecthub.domain.usecase.company.ViewCandidateProfileUseCase]
     * al abrir el CV. Llamarlo justo antes de navegar al detalle.
     */
    fun markLocallyAsRead(candidate: Candidate) {
        val current = (_state.value as? UiState.Success)?.data ?: return
        if (candidate.application.status != ApplicationStatus.UNREAD) return
        _state.value = UiState.Success(
            current.map {
                if (it.application.id == candidate.application.id) {
                    it.copy(application = it.application.copy(status = ApplicationStatus.READ))
                } else it
            }
        )
    }
}
