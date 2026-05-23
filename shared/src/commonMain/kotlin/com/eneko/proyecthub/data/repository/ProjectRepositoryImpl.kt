package com.eneko.proyecthub.data.repository

import com.eneko.proyecthub.core.network.SupabaseConfig
import com.eneko.proyecthub.core.network.runCatchingDomain
import com.eneko.proyecthub.data.remote.api.PostgrestApi
import com.eneko.proyecthub.data.remote.dto.ProjectDto
import com.eneko.proyecthub.data.remote.dto.ProjectStatusUpdateDto
import com.eneko.proyecthub.data.remote.dto.toContentUpdateDto
import com.eneko.proyecthub.data.remote.dto.toDomain
import com.eneko.proyecthub.data.remote.dto.toInsertDto
import com.eneko.proyecthub.domain.model.Project
import com.eneko.proyecthub.domain.model.ProjectStatus
import com.eneko.proyecthub.domain.repository.ProjectRepository
import io.ktor.client.HttpClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class ProjectRepositoryImpl(
    client: HttpClient,
    config: SupabaseConfig,
) : ProjectRepository, PostgrestApi(client, config, table = "projects") {

    override suspend fun getValidatedProjects(
        skills: List<String>,
        experienceLevel: String?,
        minBudget: Double?,
    ): List<Project> = withContext(Dispatchers.IO) {
        runCatchingDomain("el feed de proyectos") {
            val filters = buildList {
                add("status" to "eq.${ProjectStatus.VALIDATED.raw}")
                experienceLevel?.let { add("experience_level" to "eq.$it") }
                minBudget?.let { add("budget" to "gte.$it") }
                if (skills.isNotEmpty()) {
                    // PostgREST: cs.{a,b,c} → el array `tech_stack` debe contener todos.
                    add("tech_stack" to "cs.{${skills.joinToString(",")}}")
                }
            }
            selectMany<ProjectDto>(filters = filters, order = "budget.desc")
                .map { it.toDomain() }
        }
    }

    override suspend fun getPendingProjects(): List<Project> = withContext(Dispatchers.IO) {
        runCatchingDomain("los proyectos pendientes") {
            selectMany<ProjectDto>(
                filters = listOf("status" to "eq.${ProjectStatus.PENDING.raw}"),
                order = "created_at.asc",
            ).map { it.toDomain() }
        }
    }

    override suspend fun updateStatus(projectId: Long, status: ProjectStatus): Project =
        withContext(Dispatchers.IO) {
            runCatchingDomain("el proyecto $projectId") {
                updateOne<ProjectDto>(
                    filters = listOf("id" to "eq.$projectId"),
                    payload = ProjectStatusUpdateDto(status.raw),
                ).toDomain()
            }
        }

    override suspend fun insert(project: Project): Project = withContext(Dispatchers.IO) {
        runCatchingDomain("la creación del proyecto") {
            insertOne<ProjectDto>(project.toInsertDto()).toDomain()
        }
    }

    override suspend fun updateContent(project: Project): Project = withContext(Dispatchers.IO) {
        runCatchingDomain("la actualización del proyecto") {
            updateOne<ProjectDto>(
                filters = listOf("id" to "eq.${project.id}"),
                payload = project.toContentUpdateDto(),
            ).toDomain()
        }
    }

    override suspend fun getByCompany(companyId: String): List<Project> =
        withContext(Dispatchers.IO) {
            runCatchingDomain("los proyectos de la empresa") {
                selectMany<ProjectDto>(
                    filters = listOf("company_id" to "eq.$companyId"),
                    order = "created_at.desc",
                ).map { it.toDomain() }
            }
        }

    override suspend fun getById(id: Long): Project = withContext(Dispatchers.IO) {
        runCatchingDomain("el proyecto $id") {
            selectSingle<ProjectDto>(filters = listOf("id" to "eq.$id")).toDomain()
        }
    }
}
