package com.eneko.proyecthub.domain.usecase.developer

import com.eneko.proyecthub.domain.repository.ApplicationRepository
import com.eneko.proyecthub.domain.repository.ProjectRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

/**
 * Historial de postulaciones archivadas del Developer, enriquecido con el
 * proyecto al que apuntan (mismo patrón paralelo que [GetMyApplicationsUseCase]).
 */
class GetArchivedApplicationsUseCase(
    private val applications: ApplicationRepository,
    private val projects: ProjectRepository,
) {
    suspend operator fun invoke(developerId: String): List<DeveloperApplication> = coroutineScope {
        val rows = applications.getArchivedByDeveloper(developerId)
        if (rows.isEmpty()) return@coroutineScope emptyList()
        rows.map { app -> async { DeveloperApplication(app, projects.getById(app.projectId)) } }
            .map { it.await() }
    }
}
