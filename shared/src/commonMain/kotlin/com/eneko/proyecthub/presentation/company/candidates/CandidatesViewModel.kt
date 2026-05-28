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

    /**
     * Error puntual de un cambio de estado. Se expone separado de [state] para
     * que un fallo en [changeStatus] NO borre la lista de candidatos de pantalla:
     * la UI muestra el error como Snackbar y la lista permanece visible.
     */
    private val _statusError = MutableStateFlow<String?>(null)
    val statusError: StateFlow<String?> = _statusError.asStateFlow()

    init { viewModelScope.launchUiState(_state) { getCandidates(projectId) } }

    fun refresh() {
        viewModelScope.launchRefresh(_state, _isRefreshing) { getCandidates(projectId) }
    }

    /**
     * Aplica un cambio de estado optimista y lo sincroniza con el backend.
     *
     * Si la llamada falla:
     *  - El cambio optimista se revierte (la lista vuelve al estado previo).
     *  - El error se comunica vía [statusError] como evento puntual (Snackbar).
     *  - [state] NO pasa a [UiState.Error]: la lista permanece visible y la
     *    empresa puede reintentar sin tener que recargar la pantalla.
     */
    fun changeStatus(candidate: Candidate, target: ApplicationStatus) {
        val previous = (_state.value as? UiState.Success)?.data ?: return
        // Actualización optimista inmediata.
        _state.value = UiState.Success(
            previous.map {
                if (it.application.id == candidate.application.id) {
                    it.copy(application = it.application.copy(status = target))
                } else it
            }
        )
        viewModelScope.launch {
            try {
                updateStatus(candidate.application.id, target)
            } catch (e: DomainException) {
                // Revertir la actualización optimista y notificar sin ocultar la lista.
                _state.value = UiState.Success(previous)
                _statusError.value = e.message ?: "No se pudo actualizar el estado."
            }
        }
    }

    /** Descarta el error de cambio de estado (llamar tras mostrarlo en la UI). */
    fun dismissStatusError() {
        _statusError.value = null
    }

    /**
     * Reflejo local de la transición `unread → read` que realiza
     * [com.eneko.proyecthub.domain.usecase.company.ViewCandidateProfileUseCase]
     * al abrir el CV. Solo tiene efecto si el estado actual es [ApplicationStatus.UNREAD].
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
