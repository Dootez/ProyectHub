package com.eneko.proyecthub.di

import com.eneko.proyecthub.core.network.SupabaseConfig
import com.eneko.proyecthub.data.remote.auth.AuthApi
import com.eneko.proyecthub.data.remote.client.SupabaseHttpClientFactory
import com.eneko.proyecthub.data.remote.session.NoOpSessionStorage
import com.eneko.proyecthub.data.remote.session.SessionStorage
import com.eneko.proyecthub.data.remote.session.SessionStore
import com.eneko.proyecthub.data.repository.AdminMetricsRepositoryImpl
import com.eneko.proyecthub.data.repository.ApplicationRepositoryImpl
import com.eneko.proyecthub.data.repository.AuthRepositoryImpl
import com.eneko.proyecthub.data.repository.CompanyRepositoryImpl
import com.eneko.proyecthub.data.repository.DeveloperRepositoryImpl
import com.eneko.proyecthub.data.repository.ProfileRepositoryImpl
import com.eneko.proyecthub.data.repository.ProjectRepositoryImpl
import com.eneko.proyecthub.domain.repository.AdminMetricsRepository
import com.eneko.proyecthub.domain.repository.ApplicationRepository
import com.eneko.proyecthub.domain.repository.AuthRepository
import com.eneko.proyecthub.domain.repository.CompanyRepository
import com.eneko.proyecthub.domain.repository.DeveloperRepository
import com.eneko.proyecthub.domain.repository.ProfileRepository
import com.eneko.proyecthub.domain.repository.ProjectRepository
import com.eneko.proyecthub.domain.usecase.admin.BanUserUseCase
import com.eneko.proyecthub.domain.usecase.admin.GetAdminMetricsUseCase
import com.eneko.proyecthub.domain.usecase.admin.GetPendingProjectsUseCase
import com.eneko.proyecthub.domain.usecase.admin.GetUsersUseCase
import com.eneko.proyecthub.domain.usecase.admin.ValidateProjectUseCase
import com.eneko.proyecthub.domain.usecase.auth.SignInUseCase
import com.eneko.proyecthub.domain.usecase.auth.SignOutUseCase
import com.eneko.proyecthub.domain.usecase.auth.SignUpUseCase
import com.eneko.proyecthub.domain.usecase.company.CreateProjectUseCase
import com.eneko.proyecthub.domain.usecase.company.GetCandidatesUseCase
import com.eneko.proyecthub.domain.usecase.company.GetMyProjectsUseCase
import com.eneko.proyecthub.domain.usecase.company.UpdateApplicationStatusUseCase
import com.eneko.proyecthub.domain.usecase.company.UpdateCompanyProfileUseCase
import com.eneko.proyecthub.domain.usecase.company.UpdateProjectUseCase
import com.eneko.proyecthub.domain.usecase.company.ViewCandidateProfileUseCase
import com.eneko.proyecthub.domain.usecase.developer.ApplyToProjectUseCase
import com.eneko.proyecthub.domain.usecase.developer.ArchiveApplicationUseCase
import com.eneko.proyecthub.domain.usecase.developer.GetArchivedApplicationsUseCase
import com.eneko.proyecthub.domain.usecase.developer.GetMyApplicationsUseCase
import com.eneko.proyecthub.domain.usecase.developer.GetValidatedProjectsUseCase
import com.eneko.proyecthub.data.remote.client.defaultHttpClientEngine
import com.eneko.proyecthub.domain.usecase.developer.UpdateDeveloperProfileUseCase
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine

/**
 * Grafo de dependencias manual.
 *
 * Por defecto se usa [defaultHttpClientEngine] (resuelto por target via
 * expect/actual: OkHttp en Android, CIO en JVM). Los tests inyectan un
 * `MockEngine` pasándolo explícitamente.
 *
 * Es deliberadamente **un solo objeto, sin scopes**: para este proyecto un
 * graph singleton es suficiente; introducir Koin/Kodein añadiría peso sin
 * ganancia. Si en el futuro se necesitan scopes (por feature, por sesión),
 * este graph se convierte en `class AppGraphProvider` con `fun create(): AppGraph`.
 */
class AppGraph(
    config: SupabaseConfig,
    private val nowEpochSeconds: () -> Long,
    sessionStorage: SessionStorage = NoOpSessionStorage,
    engine: HttpClientEngine = defaultHttpClientEngine(),
) {

    val sessionStore: SessionStore = SessionStore(sessionStorage)

    private val httpClient: HttpClient =
        SupabaseHttpClientFactory.create(engine, config, sessionStore)

    private val authApi = AuthApi(httpClient, config)

    // Repositorios
    // profileRepository se declara primero: AuthRepositoryImpl lo usa para
    // resolver el rol real desde `profiles` inmediatamente tras el login,
    // cubriendo usuarios cuyo JWT no contiene user_metadata.role (ej. admin
    // creado manualmente desde el dashboard de Supabase).
    val profileRepository: ProfileRepository = ProfileRepositoryImpl(httpClient, config)
    val authRepository: AuthRepository = AuthRepositoryImpl(authApi, sessionStore, nowEpochSeconds, profileRepository)
    val developerRepository: DeveloperRepository = DeveloperRepositoryImpl(httpClient, config)
    val companyRepository: CompanyRepository = CompanyRepositoryImpl(httpClient, config)
    val projectRepository: ProjectRepository = ProjectRepositoryImpl(httpClient, config)
    val applicationRepository: ApplicationRepository = ApplicationRepositoryImpl(httpClient, config)
    val adminMetricsRepository: AdminMetricsRepository = AdminMetricsRepositoryImpl(httpClient, config)

    // Casos de uso
    val signIn = SignInUseCase(authRepository)
    val signUp = SignUpUseCase(authRepository)
    val signOut = SignOutUseCase(authRepository)

    val getAdminMetrics = GetAdminMetricsUseCase(adminMetricsRepository)
    val getPendingProjects = GetPendingProjectsUseCase(projectRepository)
    val validateProject = ValidateProjectUseCase(projectRepository)
    val getUsers = GetUsersUseCase(profileRepository)
    val banUser = BanUserUseCase(profileRepository)

    val getValidatedProjects = GetValidatedProjectsUseCase(projectRepository)
    val getMyApplications = GetMyApplicationsUseCase(applicationRepository, projectRepository)
    val getArchivedApplications = GetArchivedApplicationsUseCase(applicationRepository, projectRepository)
    val archiveApplication = ArchiveApplicationUseCase(applicationRepository)
    val updateDeveloperProfile = UpdateDeveloperProfileUseCase(developerRepository)
    val applyToProject = ApplyToProjectUseCase(applicationRepository)

    val createProject = CreateProjectUseCase(projectRepository)
    val updateProject = UpdateProjectUseCase(projectRepository)
    val getMyProjects = GetMyProjectsUseCase(projectRepository)
    val getCandidates = GetCandidatesUseCase(applicationRepository, developerRepository)
    val viewCandidateProfile = ViewCandidateProfileUseCase(applicationRepository, developerRepository)
    val updateApplicationStatus = UpdateApplicationStatusUseCase(applicationRepository)
    val updateCompanyProfile = UpdateCompanyProfileUseCase(companyRepository)

    fun close() {
        httpClient.close()
    }
}
