package com.eneko.proyecthub.domain.usecase.company

import com.eneko.proyecthub.domain.model.Project
import com.eneko.proyecthub.domain.repository.ProjectRepository

class GetMyProjectsUseCase(private val repository: ProjectRepository) {
    suspend operator fun invoke(companyId: String): List<Project> =
        repository.getByCompany(companyId)
}
