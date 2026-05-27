package com.eneko.proyecthub.presentation.company

import com.eneko.proyecthub.core.result.UiState
import com.eneko.proyecthub.domain.model.Project
import com.eneko.proyecthub.domain.model.ProjectStatus
import com.eneko.proyecthub.domain.usecase.company.GetMyProjectsUseCase
import com.eneko.proyecthub.presentation.company.projects.MyProjectsViewModel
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
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class MyProjectsViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() { Dispatchers.setMain(dispatcher) }
    @AfterTest fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun `carga inicial Loading a Success con los proyectos de la empresa`() = runTest(dispatcher) {
        val expected = listOf(project(1, "Backend"), project(2, "Mobile"))
        val repo = FakeProjectRepository(byCompany = mapOf("company-1" to expected))
        val vm = MyProjectsViewModel(
            companyId = "company-1",
            getMyProjects = GetMyProjectsUseCase(repo),
        )

        assertIs<UiState.Loading>(vm.state.value)
        assertFalse(vm.isRefreshing.value)

        dispatcher.scheduler.advanceUntilIdle()

        val success = assertIs<UiState.Success<List<Project>>>(vm.state.value)
        assertEquals(expected, success.data)
        assertFalse(vm.isRefreshing.value)
    }

    @Test
    fun `refresh mantiene Success previo y marca isRefreshing durante la operacion`() = runTest(dispatcher) {
        val initial = listOf(project(1, "A"))
        val repo = FakeProjectRepository(byCompany = mapOf("company-1" to initial))
        val vm = MyProjectsViewModel(
            companyId = "company-1",
            getMyProjects = GetMyProjectsUseCase(repo),
        )
        dispatcher.scheduler.advanceUntilIdle()
        assertIs<UiState.Success<List<Project>>>(vm.state.value)

        // El refresh con launchRefresh no debe tirar el Success a Loading.
        vm.refresh()
        assertIs<UiState.Success<List<Project>>>(vm.state.value)
        assertTrue(vm.isRefreshing.value)

        dispatcher.scheduler.advanceUntilIdle()
        assertFalse(vm.isRefreshing.value)
    }

    private fun project(id: Long, title: String) = Project(
        id = id,
        companyId = "company-1",
        title = title,
        description = "demo",
        techStack = listOf("kotlin"),
        experienceLevel = "mid",
        budget = 1_000.0,
        status = ProjectStatus.VALIDATED,
    )
}
