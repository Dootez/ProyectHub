package com.eneko.proyecthub.domain

import com.eneko.proyecthub.core.result.DomainException
import com.eneko.proyecthub.domain.model.DeveloperProfile
import com.eneko.proyecthub.domain.model.InterestLink
import com.eneko.proyecthub.domain.model.PortfolioProject
import com.eneko.proyecthub.domain.usecase.developer.UpdateDeveloperProfileUseCase
import com.eneko.proyecthub.testutil.FakeDeveloperRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class UpdateDeveloperProfileUseCaseTest {

    private fun baseProfile() = DeveloperProfile(
        id = "dev-1",
        email = "ada@kt.dev",
        firstName = "Ada",
        lastName = "Lovelace",
        phone = "600000000",
        contactEmail = "ada@kt.dev",
    )

    @Test
    fun `rechaza URL de interestLink sin esquema`() = runTest {
        val repo = FakeDeveloperRepository()
        val useCase = UpdateDeveloperProfileUseCase(repo)
        val profile = baseProfile().copy(
            interestLinks = listOf(InterestLink("GitHub", "github.com/ada")),
        )

        val ex = assertFailsWith<DomainException.Validation> { useCase(profile) }
        assertEquals(
            true,
            ex.message?.contains("Enlace 1") == true && ex.message?.contains("github.com/ada") == true,
        )
        // El repositorio nunca se llama si la validación falla.
        assertEquals(0, repo.updates.size)
    }

    @Test
    fun `acepta proyecto sin URL (campo opcional)`() = runTest {
        val repo = FakeDeveloperRepository()
        val useCase = UpdateDeveloperProfileUseCase(repo)
        val profile = baseProfile().copy(
            projects = listOf(PortfolioProject(name = "Side project", description = "demo", url = null)),
        )

        useCase(profile)

        assertEquals(1, repo.updates.size)
    }

    @Test
    fun `rechaza proyecto con URL malformada`() = runTest {
        val repo = FakeDeveloperRepository()
        val useCase = UpdateDeveloperProfileUseCase(repo)
        val profile = baseProfile().copy(
            projects = listOf(PortfolioProject(name = "App", description = null, url = "ftp://malformed")),
        )

        val ex = assertFailsWith<DomainException.Validation> { useCase(profile) }
        assertEquals(true, ex.message?.contains("\"App\"") == true)
        assertEquals(0, repo.updates.size)
    }

    @Test
    fun `acepta perfil valido y llama al repositorio una vez`() = runTest {
        val repo = FakeDeveloperRepository()
        val useCase = UpdateDeveloperProfileUseCase(repo)
        val profile = baseProfile().copy(
            interestLinks = listOf(InterestLink("GitHub", "https://github.com/ada")),
            projects = listOf(PortfolioProject("KMP demo", "demo", "https://example.com")),
        )

        useCase(profile)

        assertEquals(1, repo.updates.size)
        assertEquals(profile, repo.updates.single())
    }
}
