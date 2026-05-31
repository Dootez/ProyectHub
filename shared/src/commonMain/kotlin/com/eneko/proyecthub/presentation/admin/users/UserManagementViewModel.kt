package com.eneko.proyecthub.presentation.admin.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eneko.proyecthub.core.result.UiState
import com.eneko.proyecthub.domain.model.Profile
import com.eneko.proyecthub.domain.model.UserRole
import com.eneko.proyecthub.domain.usecase.admin.BanUserUseCase
import com.eneko.proyecthub.domain.usecase.admin.GetUsersUseCase
import com.eneko.proyecthub.presentation.common.launchRefresh
import com.eneko.proyecthub.presentation.common.launchUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UserManagementViewModel(
    private val getUsers: GetUsersUseCase,
    private val banUser: BanUserUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<Profile>>>(UiState.Loading)
    val state: StateFlow<UiState<List<Profile>>> = _state.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    /**
     * Error puntual de la operación ban/unban. Se muestra como Snackbar
     * sin ocultar la lista de usuarios.
     */
    private val _banError = MutableStateFlow<String?>(null)
    val banError: StateFlow<String?> = _banError.asStateFlow()

    private var page: Int = 0
    private var role: UserRole? = null
    private var newestFirst: Boolean = true

    init { reload() }

    fun setRoleFilter(role: UserRole?) { this.role = role; page = 0; reload() }
    fun setOrder(newestFirst: Boolean) { this.newestFirst = newestFirst; page = 0; reload() }
    fun nextPage() { page += 1; reload() }
    fun refresh() { viewModelScope.launchRefresh(_state, _isRefreshing) { fetch() } }
    fun dismissBanError() { _banError.value = null }

    /**
     * Alterna el estado de baneo de un usuario de forma optimista.
     *
     * La lista refleja el cambio visualmente de inmediato. Si la llamada falla
     * (p. ej. por RLS), se revierte y se muestra el error como Snackbar.
     */
    fun toggleBan(profile: Profile) {
        val current = (_state.value as? UiState.Success)?.data ?: return
        val newBanned = !profile.banned
        // Actualización optimista
        _state.value = UiState.Success(
            current.map { if (it.id == profile.id) it.copy(banned = newBanned) else it }
        )
        viewModelScope.launch {
            try {
                banUser(profile.id, newBanned)
            } catch (e: Exception) {
                // Revertir y notificar
                _state.value = UiState.Success(current)
                _banError.value = if (newBanned) {
                    "No se pudo banear a ${profile.email}."
                } else {
                    "No se pudo desbanear a ${profile.email}."
                }
            }
        }
    }

    private fun reload() {
        viewModelScope.launchUiState(_state) { fetch() }
    }

    private suspend fun fetch() = getUsers(page = page, role = role, newestFirst = newestFirst)
}
