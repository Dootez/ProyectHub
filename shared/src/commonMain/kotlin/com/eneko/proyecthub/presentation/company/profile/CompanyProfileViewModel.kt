package com.eneko.proyecthub.presentation.company.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eneko.proyecthub.core.result.UiState
import com.eneko.proyecthub.domain.model.CompanyProfile
import com.eneko.proyecthub.domain.repository.CompanyRepository
import com.eneko.proyecthub.domain.usecase.company.UpdateCompanyProfileUseCase
import com.eneko.proyecthub.presentation.common.launchUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Formulario reactivo del perfil de empresa. Mismo patrón que
 * `DeveloperProfileViewModel`:
 *  - [state] expone la carga inicial / éxito tras guardar.
 *  - [draft] es la copia editable que muta con cada cambio del usuario.
 */
class CompanyProfileViewModel(
    private val companyId: String,
    private val repository: CompanyRepository,
    private val updateProfile: UpdateCompanyProfileUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<CompanyProfile>>(UiState.Loading)
    val state: StateFlow<UiState<CompanyProfile>> = _state.asStateFlow()

    private val _draft = MutableStateFlow<CompanyProfile?>(null)
    val draft: StateFlow<CompanyProfile?> = _draft.asStateFlow()

    init { load() }

    private fun load() {
        viewModelScope.launchUiState(_state) {
            repository.getById(companyId).also { _draft.value = it }
        }
    }

    fun onNameChange(v: String) = mutate { it.copy(companyName = v) }
    fun onCifChange(v: String) = mutate { it.copy(cif = v) }
    fun onSectorChange(v: String) = mutate { it.copy(sector = v) }
    fun onEmployeeCountChange(v: Int) = mutate { it.copy(employeeCount = v) }

    private inline fun mutate(transform: (CompanyProfile) -> CompanyProfile) {
        _draft.value = _draft.value?.let(transform)
    }

    fun save() {
        val current = _draft.value ?: return
        viewModelScope.launchUiState(_state) { updateProfile(current) }
    }
}
