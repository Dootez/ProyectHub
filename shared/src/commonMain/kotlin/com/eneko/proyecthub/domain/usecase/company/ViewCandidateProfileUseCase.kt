package com.eneko.proyecthub.domain.usecase.company

import com.eneko.proyecthub.domain.model.DeveloperProfile
import com.eneko.proyecthub.domain.repository.ApplicationRepository
import com.eneko.proyecthub.domain.repository.DeveloperRepository

/**
 * **Efecto colateral crítico**: cuando la empresa abre el CV completo de un
 * candidato, el sistema debe registrar que la postulación pasa de `unread` a
 * `read`. Este caso de uso:
 *
 *  1. Lanza un `UPDATE` directo sobre `applications` filtrando por
 *     `(project_id, developer_id)` (combinación única).
 *  2. Recupera el `DeveloperProfile` para pintar el detalle.
 *
 * El esquema actual **no** expone una RPC `mark_application_as_read`, por lo
 * que la transición se hace con PostgREST PATCH. El RLS exige que la empresa
 * sea dueña del proyecto, por lo que un usuario que no debería ver el CV
 * tampoco podrá disparar el cambio de estado.
 */
class ViewCandidateProfileUseCase(
    private val applications: ApplicationRepository,
    private val developers: DeveloperRepository,
) {
    suspend operator fun invoke(developerId: String, projectId: Long): DeveloperProfile {
        applications.markAsRead(projectId = projectId, developerId = developerId)
        return developers.getById(developerId)
    }
}
