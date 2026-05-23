package com.eneko.proyecthub.data

import com.eneko.proyecthub.core.network.SupabaseConfig
import com.eneko.proyecthub.data.remote.session.SessionStore
import com.eneko.proyecthub.data.repository.ProjectRepositoryImpl
import com.eneko.proyecthub.testutil.MockResponse
import com.eneko.proyecthub.testutil.mockedSupabaseClient
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Smoke test sobre el wiring real: Ktor → MockEngine → ProjectRepositoryImpl.
 * Verifica que las cabeceras `apikey` / `Authorization` se inyectan y que los
 * filtros se traducen a query params estilo PostgREST.
 */
class ProjectRepositoryHttpTest {

    @Test
    fun `getValidatedProjects envia apikey, bearer anon y filtros PostgREST`() = runTest {
        val (client, engine) = mockedSupabaseClient(SessionStore()) { request ->
            assertEquals("anon-key", request.headers["apikey"])
            assertEquals("Bearer anon-key", request.headers["Authorization"])
            val url = request.url.toString()
            assertTrue(url.contains("status=eq.validated"), "missing status filter: $url")
            assertTrue(url.contains("tech_stack=cs.%7BKotlin%2CKtor%7D") ||
                url.contains("tech_stack=cs.{Kotlin,Ktor}"), "missing tech_stack filter: $url")
            assertTrue(url.contains("budget=gte.500"), "missing budget filter: $url")
            assertTrue(url.contains("order=budget.desc"), "missing order: $url")
            MockResponse(body = "[]", status = HttpStatusCode.OK)
        }
        val repo = ProjectRepositoryImpl(
            client = client,
            config = SupabaseConfig(url = "https://example.supabase.co", anonKey = "anon-key"),
        )

        val result = repo.getValidatedProjects(
            skills = listOf("Kotlin", "Ktor"),
            experienceLevel = null,
            minBudget = 500.0,
        )

        assertEquals(0, result.size)
        // Hubo una y sólo una petición saliente.
        assertEquals(1, engine.requestHistory.size)
    }
}
