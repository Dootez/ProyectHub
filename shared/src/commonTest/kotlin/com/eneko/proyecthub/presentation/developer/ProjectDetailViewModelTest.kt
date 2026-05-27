package com.eneko.proyecthub.presentation.developer

import com.eneko.proyecthub.core.result.DomainException
import com.eneko.proyecthub.core.result.UiState
import com.eneko.proyecthub.domain.model.Application
import com.eneko.proyecthub.domain.model.Project
import com.eneko.proyecthub.domain.model.ProjectStatus
import com.eneko.proyecthub.domain.usecase.developer.ApplyToProjectUseCase
import com.eneko.proyecthub.presentation.developer.detail.ProjectDetailViewModel
import com.eneko.proyecthub.testutil.FakeApplicationRepository
import com.eneko.proyecthub.testutil.FakeProjectRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class ProjectDetailViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() { Dispatchers.setMain(dispatcher) }
    @AfterTest fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun `carga el proyecto al instanciarse y deja applyState en null`() = runTest(dispatcher) {
        val project = project(id = 42, title = "App KMP")
        val projects = FakeProjectRepository(byId = mapOf(42L to project))
        val apps = FakeApplicationRepository()
        val vm = ProjectDetailViewModel(
            projectId = 42L,
            developerId = "dev-1",
            projects = projects,
            apply = ApplyToProjectUseCase(apps),
        )

        dispatcher.scheduler.advanceUntilIdle()

        val success = assertIs<UiState.Success<Project>>(vm.project.value)
        assertEquals(project, success.data)
        // applyState arranca null (idle) — el Snackbar de éxito sólo aparece tras
        // pulsar postular.
        assertNull(vm.applyState.value)
    }

    @Test
    fun `applyNow transiciona a Success y registra la postulacion en el repo`() = runTest(dispatcher) {
        val project = project(id = 42, title = "App KMP")
        val projects = FakeProjectRepository(byId = mapOf(42L to project))
        val apps = FakeApplicationRepository()
        val vm = ProjectDetailViewModel(
            projectId = 42L,
            developerId = "dev-1",
            projects = projects,
            apply = ApplyToProjectUseCase(apps),
        )
        dispatcher.scheduler.advanceUntilIdle()

        vm.applyNow()
        dispatcher.scheduler.advanceUntilIdle()

        assertIs<UiState.Success<Application>>(vm.applyState.value)
        // El fake registra el (projectId, developerId).
        assertEquals(listOf(42L to "dev-1"), apps.applied)
    }

    @Test
    fun `applyNow refleja DomainException en applyState como Error`() = runTest(dispatcher) {
        val project = project(id = 42, title = "App KMP")
        val projects = FakeProjectRepository(byId = mapOf(42L to project))
        val apps = object : com.eneko.proyecthub.domain.repository.ApplicationRepository {
            override suspend fun getByDeveloper(developerId: String) = emptyList<Application>()
            override suspend fun getByProject(projectId: Long) = emptyList<Application>()
            override suspend fun apply(projectId: Long, developerId: String): Application =
                throw DomainException.Conflict("Ya estás postulado a esta oferta.")
            override suspend fun markAsRead(projectId: Long, developerId: String) = Unit
            override suspend fun updateStatus(
                applicationId: Long,
                status: com.eneko.proyecthub.domain.model.ApplicationStatus,
            ): Application = error("not used")
        }
        val vm = ProjectDetailViewModel(
            projectId = 42L,
            developerId = "dev-1",
            projects = projects,
            apply = ApplyToProjectUseCase(apps),
        )
        dispatcher.scheduler.advanceUntilIdle()

        vm.applyNow()
        dispatcher.scheduler.advanceUntilIdle()

        val error = assertIs<UiState.Error>(vm.applyState.value)
        assertEquals("Ya estás postulado a esta oferta.", error.message)
    }

    private fun project(id: Long, title: String) = Project(
        id = id,
        companyId = "company-1",
        title = title,
        description = "demo",
        techStack = listOf("kotlin"),
        experienceLevel = "mid",
        budget = 1_500.0,
        status = ProjectStatus.VALIDATED,
    )
}
