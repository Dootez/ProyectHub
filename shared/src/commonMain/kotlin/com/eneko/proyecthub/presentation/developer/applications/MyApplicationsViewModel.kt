package com.eneko.proyecthub.presentation.developer.applications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eneko.proyecthub.core.result.DomainException
import com.eneko.proyecthub.core.result.UiState
import com.eneko.proyecthub.domain.model.ApplicationStatus
import com.eneko.proyecthub.domain.usecase.developer.ArchiveApplicationUseCase
import com.eneko.proyecthub.domain.usecase.developer.DeveloperApplication
import com.eneko.proyecthub.domain.usecase.developer.GetArchivedApplicationsUseCase
import com.eneko.proyecthub.domain.usecase.developer.GetMyApplicationsUseCase
import com.eneko.proyecthub.presentation.common.launchRefresh
import com.eneko.proyecthub.presentation.common.launchUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MyApplicationsViewModel(
    private val developerId: String,
    private val getApplications: GetMyApplicationsUseCase,
    private val getArchivedApplications: GetArchivedApplicationsUseCase,
    private val archiveApplication: ArchiveApplicationUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<DeveloperApplication>>>(UiState.Loading)
    val state: StateFlow<UiState<List<DeveloperApplication>>> = _state.asStateFlow()

    private val _archivedState = MutableStateFlow<UiState<List<DeveloperApplication>>>(UiState.Loading)
    val archivedState: StateFlow<UiState<List<DeveloperApplication>>> = _archivedState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    /**
     * Filtro de estado seleccionado. Null = mostrar todos los estados.
     * La UI presenta los chips de filtro y actualiza este valor.
     */
    private val _statusFilter = MutableStateFlow<ApplicationStatus?>(null)
    val statusFilter: StateFlow<ApplicationStatus?> = _statusFilter.asStateFlow()

    /**
     * Si true, la UI muestra la sección de postulaciones archivadas
     * en lugar de la activa.
     */
    private val _showArchived = MutableStateFlow(false)
    val showArchived: StateFlow<Boolean> = _showArchived.asStateFlow()

    /**
     * Error puntual de la operación de archivo. Se muestra como Snackbar
     * sin reemplazar la lista.
     */
    private val _archiveError = MutableStateFlow<String?>(null)
    val archiveError: StateFlow<String?> = _archiveError.asStateFlow()

    init {
        viewModelScope.launchUiState(_state) { getApplications(developerId) }
    }

    fun refresh() {
        if (_showArchived.value) {
            viewModelScope.launchRefresh(_archivedState, _isRefreshing) {
                getArchivedApplications(developerId)
            }
        } else {
            viewModelScope.launchRefresh(_state, _isRefreshing) {
                getApplications(developerId)
            }
        }
    }

    /** Cambia el filtro de estado activo. Null = sin filtro. */
    fun setStatusFilter(status: ApplicationStatus?) {
        _statusFilter.value = status
    }

    /** Muestra u oculta la vista de archivados. Siempre recarga al activarla. */
    fun toggleShowArchived() {
        val next = !_showArchived.value
        _showArchived.value = next
        if (next) {
            // Recarga siempre al abrir la vista de archivados para que las
            // postulaciones recién archivadas aparezcan inmediatamente.
            viewModelScope.launchUiState(_archivedState) { getArchivedApplications(developerId) }
        }
    }

    /**
     * Archiva una postulación activa de forma optimista.
     * La elimina visualmente de la lista activa y recarga archivados si están visibles.
     */
    fun archive(item: DeveloperApplication) {
        val current = (_state.value as? UiState.Success)?.data ?: return
        // Eliminación optimista de la lista activa
        _state.value = UiState.Success(current.filter { it.application.id != item.application.id })
        viewModelScope.launch {
            try {
                archiveApplication(item.application.id, archived = true)
                // Invalidar la caché de archivados para que la vista de archivados
                // muestre la postulación recién movida la próxima vez que se abra.
                _archivedState.value = UiState.Loading
                if (_showArchived.value) {
                    viewModelScope.launchUiState(_archivedState) {
                        getArchivedApplications(developerId)
                    }
                }
            } catch (e: DomainException.NotFound) {
                // 406 de PostgREST: el UPDATE no afectó ninguna fila. Normalmente
                // indica que la política RLS no permite al developer actualizar
                // sus propias postulaciones. Ver SQL requerido en el README.
                _state.value = UiState.Success(current)
                _archiveError.value = "No tienes permiso para archivar esta postulación. " +
                    "Contacta al administrador si el problema persiste."
            } catch (e: Exception) {
                _state.value = UiState.Success(current)
                _archiveError.value = "No se pudo archivar la postulación."
            }
        }
    }

    /**
     * Restaura una postulación archivada de forma optimista.
     */
    fun unarchive(item: DeveloperApplication) {
        val current = (_archivedState.value as? UiState.Success)?.data ?: return
        _archivedState.value = UiState.Success(current.filter { it.application.id != item.application.id })
        viewModelScope.launch {
            try {
                archiveApplication(item.application.id, archived = false)
                // Recargar lista activa para incluir la restaurada
                viewModelScope.launchUiState(_state) { getApplications(developerId) }
            } catch (e: DomainException.NotFound) {
                _archivedState.value = UiState.Success(current)
                _archiveError.value = "No tienes permiso para restaurar esta postulación."
            } catch (e: Exception) {
                _archivedState.value = UiState.Success(current)
                _archiveError.value = "No se pudo restaurar la postulación."
            }
        }
    }

    fun dismissArchiveError() { _archiveError.value = null }
}
