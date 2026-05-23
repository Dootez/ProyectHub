package com.eneko.proyecthub.testutil

import com.eneko.proyecthub.core.result.DomainException
import com.eneko.proyecthub.domain.model.AdminMetrics
import com.eneko.proyecthub.domain.model.Application
import com.eneko.proyecthub.domain.model.ApplicationStatus
import com.eneko.proyecthub.domain.model.CompanyProfile
import com.eneko.proyecthub.domain.model.DeveloperProfile
import com.eneko.proyecthub.domain.model.Profile
import com.eneko.proyecthub.domain.model.Project
import com.eneko.proyecthub.domain.model.ProjectStatus
import com.eneko.proyecthub.domain.model.UserRole
import com.eneko.proyecthub.domain.repository.AdminMetricsRepository
import com.eneko.proyecthub.domain.repository.ApplicationRepository
import com.eneko.proyecthub.domain.repository.CompanyRepository
import com.eneko.proyecthub.domain.repository.DeveloperRepository
import com.eneko.proyecthub.domain.repository.ProfileRepository
import com.eneko.proyecthub.domain.repository.ProjectRepository

/** Fakes hand-written (mockk no soporta `commonTest` en KMP). */

class FakeProjectRepository(
    var validated: List<Project> = emptyList(),
    var pending: List<Project> = emptyList(),
    var byId: Map<Long, Project> = emptyMap(),
    var byCompany: Map<String, List<Project>> = emptyMap(),
    var failure: DomainException? = null,
) : ProjectRepository {

    val statusUpdates = mutableListOf<Pair<Long, ProjectStatus>>()
    val inserted = mutableListOf<Project>()
    val updated = mutableListOf<Project>()

    override suspend fun getValidatedProjects(
        skills: List<String>,
        experienceLevel: String?,
        minBudget: Double?,
    ): List<Project> {
        failure?.let { throw it }
        return validated
            .let { l -> if (skills.isEmpty()) l else l.filter { p -> skills.all { it in p.techStack } } }
            .let { l -> if (experienceLevel == null) l else l.filter { it.experienceLevel == experienceLevel } }
            .let { l -> if (minBudget == null) l else l.filter { it.budget >= minBudget } }
    }

    override suspend fun getPendingProjects(): List<Project> = pending.also { failure?.let { throw it } }

    override suspend fun updateStatus(projectId: Long, status: ProjectStatus): Project {
        statusUpdates += projectId to status
        return (byId[projectId] ?: pending.first { it.id == projectId }).copy(status = status)
    }

    override suspend fun insert(project: Project): Project {
        inserted += project
        return project.copy(id = inserted.size.toLong())
    }

    override suspend fun updateContent(project: Project): Project {
        updated += project
        return project
    }

    override suspend fun getByCompany(companyId: String): List<Project> = byCompany[companyId].orEmpty()

    override suspend fun getById(id: Long): Project =
        byId[id] ?: throw DomainException.NotFound("el proyecto $id")
}

class FakeApplicationRepository(
    var byDeveloper: Map<String, List<Application>> = emptyMap(),
    var byProject: Map<Long, List<Application>> = emptyMap(),
) : ApplicationRepository {
    val markedAsRead = mutableListOf<Pair<Long, String>>()
    val statusUpdates = mutableListOf<Pair<Long, ApplicationStatus>>()
    val applied = mutableListOf<Pair<Long, String>>()

    override suspend fun getByDeveloper(developerId: String) = byDeveloper[developerId].orEmpty()
    override suspend fun getByProject(projectId: Long) = byProject[projectId].orEmpty()

    override suspend fun apply(projectId: Long, developerId: String): Application {
        applied += projectId to developerId
        return Application(
            id = applied.size.toLong(),
            projectId = projectId,
            developerId = developerId,
            status = ApplicationStatus.UNREAD,
        )
    }

    override suspend fun markAsRead(projectId: Long, developerId: String) {
        markedAsRead += projectId to developerId
    }

    override suspend fun updateStatus(applicationId: Long, status: ApplicationStatus): Application {
        statusUpdates += applicationId to status
        return Application(applicationId, projectId = 0, developerId = "", status = status)
    }
}

class FakeDeveloperRepository(
    var byId: Map<String, DeveloperProfile> = emptyMap(),
) : DeveloperRepository {
    val updates = mutableListOf<DeveloperProfile>()
    override suspend fun getById(id: String): DeveloperProfile =
        byId[id] ?: throw DomainException.NotFound("el developer $id")
    override suspend fun update(profile: DeveloperProfile): DeveloperProfile {
        updates += profile; return profile
    }
}

class FakeCompanyRepository(
    var byId: Map<String, CompanyProfile> = emptyMap(),
) : CompanyRepository {
    override suspend fun getById(id: String): CompanyProfile =
        byId[id] ?: throw DomainException.NotFound("la empresa $id")
    override suspend fun update(profile: CompanyProfile): CompanyProfile = profile
}

class FakeProfileRepository(
    var page: List<Profile> = emptyList(),
) : ProfileRepository {
    override suspend fun list(page: Int, pageSize: Int, role: UserRole?, newestFirst: Boolean): List<Profile> =
        this.page.let { all -> if (role == null) all else all.filter { it.role == role } }
    override suspend fun getById(id: String): Profile =
        page.firstOrNull { it.id == id } ?: throw DomainException.NotFound("el perfil $id")
}

class FakeAdminMetricsRepository(var metrics: AdminMetrics = AdminMetrics(0, 0, 0, 0)) : AdminMetricsRepository {
    override suspend fun getMetrics(): AdminMetrics = metrics
}
