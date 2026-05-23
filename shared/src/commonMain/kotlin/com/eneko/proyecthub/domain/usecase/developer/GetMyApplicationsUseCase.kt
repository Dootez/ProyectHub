package com.eneko.proyecthub.domain.usecase.developer

import com.eneko.proyecthub.domain.model.Application
import com.eneko.proyecthub.domain.model.Project
import com.eneko.proyecthub.domain.repository.ApplicationRepository
import com.eneko.proyecthub.domain.repository.ProjectRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

/** Postulación enriquecida con el proyecto al que apunta. */
data class DeveloperApplication(val application: Application, val project: Project)

/**
 * Historial de postulaciones del Developer.
 *
 * Hace una primera consulta a `applications` y, en un `coroutineScope`,
 * recupera los proyectos referenciados **en paralelo** con `async/await`.
 * Si cualquier `getById` falla, cancela las hermanas y propaga la excepción.
 */
class GetMyApplicationsUseCase(
    private val applications: ApplicationRepository,
    private val projects: ProjectRepository,
) {
    suspend operator fun invoke(developerId: String): List<DeveloperApplication> = coroutineScope {
        val rows = applications.getByDeveloper(developerId)
        if (rows.isEmpty()) return@coroutineScope emptyList()
        rows.map { app -> async { DeveloperApplication(app, projects.getById(app.projectId)) } }
            .map { it.await() }
    }
}
