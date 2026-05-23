package com.eneko.proyecthub.presentation.developer

import com.eneko.proyecthub.core.result.UiState
import com.eneko.proyecthub.domain.model.Project
import com.eneko.proyecthub.domain.model.ProjectStatus
import com.eneko.proyecthub.domain.usecase.developer.GetValidatedProjectsUseCase
import com.eneko.proyecthub.presentation.developer.feed.HomeFeedViewModel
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
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class HomeFeedViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() { Dispatchers.setMain(dispatcher) }
    @AfterTest fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun `pasa de Loading a Success cuando el repositorio devuelve proyectos validated`() = runTest(dispatcher) {
        val expected = listOf(
            project(id = 1L, title = "API en Ktor"),
            project(id = 2L, title = "App KMP"),
        )
        val repo = FakeProjectRepository(validated = expected)
        val vm = HomeFeedViewModel(GetValidatedProjectsUseCase(repo))

        assertIs<UiState.Loading>(vm.state.value)
        dispatcher.scheduler.advanceUntilIdle()

        val success = assertIs<UiState.Success<List<Project>>>(vm.state.value)
        assertEquals(expected, success.data)
        assertTrue(success.data.all { it.status == ProjectStatus.VALIDATED })
    }

    private fun project(id: Long, title: String) = Project(
        id = id,
        companyId = "company-1",
        title = title,
        description = "demo",
        techStack = listOf("kotlin", "ktor"),
        experienceLevel = "mid",
        budget = 1_000.0,
        status = ProjectStatus.VALIDATED,
    )
}
