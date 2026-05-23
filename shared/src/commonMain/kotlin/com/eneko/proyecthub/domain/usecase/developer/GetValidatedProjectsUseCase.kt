package com.eneko.proyecthub.domain.usecase.developer

import com.eneko.proyecthub.domain.model.Project
import com.eneko.proyecthub.domain.repository.ProjectRepository

/**
 * Feed del Developer. Sólo proyectos `validated`, filtrables por skills (array
 * `tech_stack`, operador PostgREST `cs`), nivel exacto y presupuesto mínimo.
 */
class GetValidatedProjectsUseCase(private val repository: ProjectRepository) {
    suspend operator fun invoke(
        skills: List<String> = emptyList(),
        experienceLevel: String? = null,
        minBudget: Double? = null,
    ): List<Project> = repository.getValidatedProjects(skills, experienceLevel, minBudget)
}
