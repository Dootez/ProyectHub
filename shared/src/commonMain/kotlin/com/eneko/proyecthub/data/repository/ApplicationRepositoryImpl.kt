package com.eneko.proyecthub.data.repository

import com.eneko.proyecthub.core.network.SupabaseConfig
import com.eneko.proyecthub.core.network.runCatchingDomain
import com.eneko.proyecthub.data.remote.api.PostgrestApi
import com.eneko.proyecthub.data.remote.dto.ApplicationArchiveDto
import com.eneko.proyecthub.data.remote.dto.ApplicationDto
import com.eneko.proyecthub.data.remote.dto.ApplicationInsertDto
import com.eneko.proyecthub.data.remote.dto.ApplicationStatusUpdateDto
import com.eneko.proyecthub.data.remote.dto.toDomain
import com.eneko.proyecthub.domain.model.Application
import com.eneko.proyecthub.domain.model.ApplicationStatus
import com.eneko.proyecthub.domain.repository.ApplicationRepository
import io.ktor.client.HttpClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class ApplicationRepositoryImpl(
    client: HttpClient,
    config: SupabaseConfig,
) : ApplicationRepository, PostgrestApi(client, config, table = "applications") {

    override suspend fun getByDeveloper(developerId: String): List<Application> =
        withContext(Dispatchers.IO) {
            runCatchingDomain("las postulaciones") {
                selectMany<ApplicationDto>(
                    filters = listOf(
                        "developer_id" to "eq.$developerId",
                        "archived" to "eq.false",
                    ),
                    order = "created_at.desc",
                ).map { it.toDomain() }
            }
        }

    override suspend fun getArchivedByDeveloper(developerId: String): List<Application> =
        withContext(Dispatchers.IO) {
            runCatchingDomain("las postulaciones archivadas") {
                selectMany<ApplicationDto>(
                    filters = listOf(
                        "developer_id" to "eq.$developerId",
                        "archived" to "eq.true",
                    ),
                    order = "updated_at.desc",
                ).map { it.toDomain() }
            }
        }

    override suspend fun getByProject(projectId: Long): List<Application> =
        withContext(Dispatchers.IO) {
            runCatchingDomain("los candidatos") {
                selectMany<ApplicationDto>(
                    filters = listOf("project_id" to "eq.$projectId"),
                    order = "created_at.asc",
                ).map { it.toDomain() }
            }
        }

    override suspend fun apply(projectId: Long, developerId: String): Application =
        withContext(Dispatchers.IO) {
            runCatchingDomain("la postulación") {
                insertOne<ApplicationDto>(
                    ApplicationInsertDto(projectId = projectId, developerId = developerId)
                ).toDomain()
            }
        }

    /**
     * UPDATE atómico de la fila `(project_id, developer_id)` a `status='read'`.
     * El constraint `unique_developer_project_application` garantiza que la
     * combinación afecta como mucho a una fila.
     */
    override suspend fun markAsRead(projectId: Long, developerId: String) {
        withContext(Dispatchers.IO) {
            runCatchingDomain("la lectura del candidato") {
                updateNoReturn(
                    filters = listOf(
                        "project_id" to "eq.$projectId",
                        "developer_id" to "eq.$developerId",
                    ),
                    payload = ApplicationStatusUpdateDto(ApplicationStatus.READ.raw),
                )
            }
        }
    }

    override suspend fun updateStatus(applicationId: Long, status: ApplicationStatus): Application =
        withContext(Dispatchers.IO) {
            runCatchingDomain("el estado del candidato") {
                updateOne<ApplicationDto>(
                    filters = listOf("id" to "eq.$applicationId"),
                    payload = ApplicationStatusUpdateDto(status.raw),
                ).toDomain()
            }
        }

    /**
     * Archiva o desarchiva una postulación.
     *
     * Usa [updateOne] en lugar de [updateNoReturn] de forma deliberada: con
     * `Prefer: return=minimal`, PostgREST devuelve 204 incluso cuando 0 filas
     * han sido modificadas (por ejemplo, si RLS bloquea el UPDATE sin lanzar
     * error). [updateOne] con `Accept: application/vnd.pgrst.object+json` lanza
     * 406 si ninguna fila coincide, lo que propaga el fallo correctamente.
     */
    override suspend fun setArchived(applicationId: Long, archived: Boolean) {
        withContext(Dispatchers.IO) {
            runCatchingDomain("el archivo de la postulación") {
                updateOne<ApplicationDto>(
                    filters = listOf("id" to "eq.$applicationId"),
                    payload = ApplicationArchiveDto(archived),
                )
            }
        }
    }
}
