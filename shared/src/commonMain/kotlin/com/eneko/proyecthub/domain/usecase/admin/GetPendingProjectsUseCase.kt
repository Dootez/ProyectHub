package com.eneko.proyecthub.domain.usecase.admin

import com.eneko.proyecthub.domain.model.Project
import com.eneko.proyecthub.domain.repository.ProjectRepository

/**
 * Feed de proyectos pendientes de validación. Puede venir vacío: el
 * `ViewModel` decidirá pintar el Empty State.
 */
class GetPendingProjectsUseCase(private val repository: ProjectRepository) {
    suspend operator fun invoke(): List<Project> = repository.getPendingProjects()
}
