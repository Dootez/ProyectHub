package com.eneko.proyecthub.domain.usecase.developer

import com.eneko.proyecthub.domain.model.Application
import com.eneko.proyecthub.domain.repository.ApplicationRepository

/**
 * Postula al Developer autenticado a un proyecto. El constraint
 * `unique_developer_project_application` impide duplicados desde el servidor;
 * un duplicado se traduce a [com.eneko.proyecthub.core.result.DomainException.Conflict].
 */
class ApplyToProjectUseCase(private val repository: ApplicationRepository) {
    suspend operator fun invoke(projectId: Long, developerId: String): Application =
        repository.apply(projectId, developerId)
}
