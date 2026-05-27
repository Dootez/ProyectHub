package com.eneko.proyecthub.presentation.company

import com.eneko.proyecthub.core.result.UiState
import com.eneko.proyecthub.domain.model.CompanyProfile
import com.eneko.proyecthub.domain.usecase.company.UpdateCompanyProfileUseCase
import com.eneko.proyecthub.presentation.company.profile.CompanyProfileViewModel
import com.eneko.proyecthub.testutil.FakeCompanyRepository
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
import kotlin.test.assertNotNull

@OptIn(ExperimentalCoroutinesApi::class)
class CompanyProfileViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() { Dispatchers.setMain(dispatcher) }
    @AfterTest fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun `carga el perfil y rellena el draft con la misma copia inicial`() = runTest(dispatcher) {
        val profile = CompanyProfile(
            id = "company-1",
            email = "company@example.com",
            companyName = "Acme",
            cif = "B12345678",
            sector = "Software",
            employeeCount = 12,
        )
        val repo = FakeCompanyRepository(byId = mapOf("company-1" to profile))
        val vm = CompanyProfileViewModel(
            companyId = "company-1",
            repository = repo,
            updateProfile = UpdateCompanyProfileUseCase(repo),
        )

        dispatcher.scheduler.advanceUntilIdle()

        val success = assertIs<UiState.Success<CompanyProfile>>(vm.state.value)
        assertEquals(profile, success.data)
        // El draft tiene exactamente la misma identidad que la respuesta inicial.
        val draft = vm.draft.value
        assertNotNull(draft)
        assertEquals(profile, draft)
    }

    @Test
    fun `los setters mutan el draft sin volver a Loading`() = runTest(dispatcher) {
        val profile = CompanyProfile(
            id = "company-1",
            email = "company@example.com",
            companyName = "Acme",
            cif = "B12345678",
            sector = "Software",
            employeeCount = 12,
        )
        val repo = FakeCompanyRepository(byId = mapOf("company-1" to profile))
        val vm = CompanyProfileViewModel("company-1", repo, UpdateCompanyProfileUseCase(repo))
        dispatcher.scheduler.advanceUntilIdle()

        vm.onNameChange("Acme Renamed")
        vm.onEmployeeCountChange(20)

        // El estado público sigue siendo Success — solo cambia el draft.
        assertIs<UiState.Success<CompanyProfile>>(vm.state.value)
        val draft = vm.draft.value
        assertNotNull(draft)
        assertEquals("Acme Renamed", draft.companyName)
        assertEquals(20, draft.employeeCount)
        // El resto se mantiene.
        assertEquals("B12345678", draft.cif)
    }
}
