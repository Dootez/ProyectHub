package com.eneko.proyecthub.domain.usecase.company

import com.eneko.proyecthub.domain.model.Application
import com.eneko.proyecthub.domain.model.DeveloperProfile
import com.eneko.proyecthub.domain.repository.ApplicationRepository
import com.eneko.proyecthub.domain.repository.DeveloperRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

/** Postulación + perfil del developer que la realizó. */
data class Candidate(val application: Application, val developer: DeveloperProfile)

/**
 * Lista de candidatos de un proyecto, con los perfiles resueltos en paralelo.
 */
class GetCandidatesUseCase(
    private val applications: ApplicationRepository,
    private val developers: DeveloperRepository,
) {
    suspend operator fun invoke(projectId: Long): List<Candidate> = coroutineScope {
        val rows = applications.getByProject(projectId)
        if (rows.isEmpty()) return@coroutineScope emptyList()
        rows.map { app -> async { Candidate(app, developers.getById(app.developerId)) } }
            .map { it.await() }
    }
}
