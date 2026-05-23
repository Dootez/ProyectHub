package com.eneko.proyecthub.presentation.developer.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eneko.proyecthub.core.result.UiState
import com.eneko.proyecthub.domain.model.DeveloperProfile
import com.eneko.proyecthub.domain.repository.DeveloperRepository
import com.eneko.proyecthub.domain.usecase.developer.UpdateDeveloperProfileUseCase
import com.eneko.proyecthub.presentation.common.launchUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Formulario reactivo del perfil del Developer.
 *
 *  - [state]: estado de carga del perfil real.
 *  - [draft]: copia editable que muta con cada cambio del usuario.
 *
 * `save()` re-utiliza [state] como destino del `UiState` resultado del update.
 */
class DeveloperProfileViewModel(
    private val developerId: String,
    private val repository: DeveloperRepository,
    private val updateProfile: UpdateDeveloperProfileUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<DeveloperProfile>>(UiState.Loading)
    val state: StateFlow<UiState<DeveloperProfile>> = _state.asStateFlow()

    private val _draft = MutableStateFlow<DeveloperProfile?>(null)
    val draft: StateFlow<DeveloperProfile?> = _draft.asStateFlow()

    init { load() }

    private fun load() {
        viewModelScope.launchUiState(_state) {
            repository.getById(developerId).also { _draft.value = it }
        }
    }

    fun onFirstNameChange(v: String) = mutate { it.copy(firstName = v) }
    fun onLastNameChange(v: String) = mutate { it.copy(lastName = v) }
    fun onPhoneChange(v: String) = mutate { it.copy(phone = v) }
    fun onContactEmailChange(v: String) = mutate { it.copy(contactEmail = v) }
    fun onAvatarUrlChange(v: String) = mutate { it.copy(avatarUrl = v.ifBlank { null }) }

    private inline fun mutate(transform: (DeveloperProfile) -> DeveloperProfile) {
        _draft.value = _draft.value?.let(transform)
    }

    fun save() {
        val current = _draft.value ?: return
        viewModelScope.launchUiState(_state) { updateProfile(current) }
    }
}
