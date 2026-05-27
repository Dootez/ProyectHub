package com.eneko.proyecthub.presentation.developer.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eneko.proyecthub.core.result.UiState
import com.eneko.proyecthub.domain.model.Certification
import com.eneko.proyecthub.domain.model.DeveloperProfile
import com.eneko.proyecthub.domain.model.Education
import com.eneko.proyecthub.domain.model.ExperienceItem
import com.eneko.proyecthub.domain.model.InterestLink
import com.eneko.proyecthub.domain.model.Language
import com.eneko.proyecthub.domain.model.PortfolioProject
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
 * Para los 6 arrays JSONB del CV expone helpers `addX(item)` y
 * `removeX(index)` que devuelven el draft con la lista mutada. `save()`
 * envía el draft completo al repositorio.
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

    // ----- Campos básicos -----
    fun onFirstNameChange(v: String) = mutate { it.copy(firstName = v) }
    fun onLastNameChange(v: String) = mutate { it.copy(lastName = v) }
    fun onPhoneChange(v: String) = mutate { it.copy(phone = v) }
    fun onContactEmailChange(v: String) = mutate { it.copy(contactEmail = v) }
    fun onAvatarUrlChange(v: String) = mutate { it.copy(avatarUrl = v.ifBlank { null }) }

    // ----- CV: añadir / actualizar / quitar items por categoría -----
    fun addEducation(item: Education) = mutate { it.copy(education = it.education + item) }
    fun updateEducation(index: Int, item: Education) =
        mutate { it.copy(education = it.education.replaceAt(index, item)) }
    fun removeEducation(index: Int) = mutate { it.copy(education = it.education.removeAt(index)) }

    fun addCertification(item: Certification) =
        mutate { it.copy(certifications = it.certifications + item) }
    fun updateCertification(index: Int, item: Certification) =
        mutate { it.copy(certifications = it.certifications.replaceAt(index, item)) }
    fun removeCertification(index: Int) =
        mutate { it.copy(certifications = it.certifications.removeAt(index)) }

    fun addLanguage(item: Language) = mutate { it.copy(languages = it.languages + item) }
    fun updateLanguage(index: Int, item: Language) =
        mutate { it.copy(languages = it.languages.replaceAt(index, item)) }
    fun removeLanguage(index: Int) = mutate { it.copy(languages = it.languages.removeAt(index)) }

    fun addExperience(item: ExperienceItem) = mutate { it.copy(experience = it.experience + item) }
    fun updateExperience(index: Int, item: ExperienceItem) =
        mutate { it.copy(experience = it.experience.replaceAt(index, item)) }
    fun removeExperience(index: Int) = mutate { it.copy(experience = it.experience.removeAt(index)) }

    fun addProject(item: PortfolioProject) = mutate { it.copy(projects = it.projects + item) }
    fun updateProject(index: Int, item: PortfolioProject) =
        mutate { it.copy(projects = it.projects.replaceAt(index, item)) }
    fun removeProject(index: Int) = mutate { it.copy(projects = it.projects.removeAt(index)) }

    fun addInterestLink(item: InterestLink) =
        mutate { it.copy(interestLinks = it.interestLinks + item) }
    fun updateInterestLink(index: Int, item: InterestLink) =
        mutate { it.copy(interestLinks = it.interestLinks.replaceAt(index, item)) }
    fun removeInterestLink(index: Int) =
        mutate { it.copy(interestLinks = it.interestLinks.removeAt(index)) }

    private inline fun mutate(transform: (DeveloperProfile) -> DeveloperProfile) {
        _draft.value = _draft.value?.let(transform)
    }

    fun save() {
        val current = _draft.value ?: return
        viewModelScope.launchUiState(_state) { updateProfile(current) }
    }
}

private fun <T> List<T>.removeAt(index: Int): List<T> =
    if (index in indices) toMutableList().also { it.removeAt(index) } else this

private fun <T> List<T>.replaceAt(index: Int, value: T): List<T> =
    if (index in indices) toMutableList().also { it[index] = value } else this
