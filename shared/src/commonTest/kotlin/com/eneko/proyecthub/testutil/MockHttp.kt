package com.eneko.proyecthub.testutil

import com.eneko.proyecthub.core.network.SupabaseConfig
import com.eneko.proyecthub.data.remote.client.SupabaseHttpClientFactory
import com.eneko.proyecthub.data.remote.session.SessionStore
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.utils.io.ByteReadChannel

/**
 * Helper que enchufa Ktor con [MockEngine] sobre la misma configuración real
 * de cabeceras y serialización. Los tests le pasan una lambda que recibe la
 * petición y devuelve un cuerpo JSON.
 */
fun mockedSupabaseClient(
    sessionStore: SessionStore = SessionStore(),
    handler: suspend (HttpRequestData) -> MockResponse,
): Pair<HttpClient, MockEngine> {
    val engine = MockEngine { request ->
        val response = handler(request)
        respond(
            content = ByteReadChannel(response.body),
            status = response.status,
            headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
        )
    }
    val client = SupabaseHttpClientFactory.create(
        engine = engine,
        config = SupabaseConfig(
            url = "https://example.supabase.co",
            anonKey = "anon-key",
        ),
        sessionStore = sessionStore,
    )
    return client to engine
}

data class MockResponse(val body: String, val status: HttpStatusCode = HttpStatusCode.OK)
