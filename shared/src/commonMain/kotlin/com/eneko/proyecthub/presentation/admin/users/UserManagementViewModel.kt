package com.eneko.proyecthub.presentation.admin.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eneko.proyecthub.core.result.UiState
import com.eneko.proyecthub.domain.model.Profile
import com.eneko.proyecthub.domain.model.UserRole
import com.eneko.proyecthub.domain.usecase.admin.GetUsersUseCase
import com.eneko.proyecthub.presentation.common.launchUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class UserManagementViewModel(
    private val getUsers: GetUsersUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<Profile>>>(UiState.Loading)
    val state: StateFlow<UiState<List<Profile>>> = _state.asStateFlow()

    private var page: Int = 0
    private var role: UserRole? = null
    private var newestFirst: Boolean = true

    init { reload() }

    fun setRoleFilter(role: UserRole?) { this.role = role; page = 0; reload() }
    fun setOrder(newestFirst: Boolean) { this.newestFirst = newestFirst; page = 0; reload() }
    fun nextPage() { page += 1; reload() }

    private fun reload() {
        viewModelScope.launchUiState(_state) {
            getUsers(page = page, role = role, newestFirst = newestFirst)
        }
    }
}
