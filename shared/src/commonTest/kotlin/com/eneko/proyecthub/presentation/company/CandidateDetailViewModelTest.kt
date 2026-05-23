package com.eneko.proyecthub.presentation.company

import com.eneko.proyecthub.core.result.UiState
import com.eneko.proyecthub.domain.model.DeveloperProfile
import com.eneko.proyecthub.domain.usecase.company.ViewCandidateProfileUseCase
import com.eneko.proyecthub.presentation.company.candidate.CandidateDetailViewModel
import com.eneko.proyecthub.testutil.FakeApplicationRepository
import com.eneko.proyecthub.testutil.FakeDeveloperRepository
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

@OptIn(ExperimentalCoroutinesApi::class)
class CandidateDetailViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() { Dispatchers.setMain(dispatcher) }
    @AfterTest fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun `al abrir el detalle se marca como read y se carga el CV`() = runTest(dispatcher) {
        val dev = DeveloperProfile(
            id = "dev-1",
            email = "ada@kt.dev",
            firstName = "Ada",
            lastName = "Lovelace",
            phone = "600000000",
            contactEmail = "ada@kt.dev",
        )
        val applications = FakeApplicationRepository()
        val developers = FakeDeveloperRepository(byId = mapOf("dev-1" to dev))
        val vm = CandidateDetailViewModel(
            developerId = "dev-1",
            projectId = 7L,
            viewCandidateProfile = ViewCandidateProfileUseCase(applications, developers),
        )

        dispatcher.scheduler.advanceUntilIdle()

        // Efecto colateral: la transición `unread → read` se ejecutó con los IDs correctos.
        assertEquals(1, applications.markedAsRead.size)
        assertEquals(7L to "dev-1", applications.markedAsRead.single())

        val success = assertIs<UiState.Success<DeveloperProfile>>(vm.state.value)
        assertEquals(dev, success.data)
    }
}
