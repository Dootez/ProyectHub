package com.eneko.proyecthub.domain.usecase.company

import com.eneko.proyecthub.domain.model.Project
import com.eneko.proyecthub.domain.repository.ProjectRepository

/** Edita el contenido de una oferta sin alterar su estado de moderación. */
class UpdateProjectUseCase(private val repository: ProjectRepository) {
    suspend operator fun invoke(project: Project): Project = repository.updateContent(project)
}
