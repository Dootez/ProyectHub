package com.eneko.proyecthub.data.remote.client

import com.eneko.proyecthub.core.network.SupabaseConfig
import com.eneko.proyecthub.data.remote.session.SessionStore
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * Factoría que construye un `HttpClient` de Ktor ya cableado para Supabase.
 *
 * - `apikey` se envía siempre con la clave anónima.
 * - `Authorization: Bearer …` usa el JWT del [SessionStore] si hay sesión;
 *   en caso contrario re-usa la `anonKey` (necesario para login/sign-up).
 * - Content-negotiation con `kotlinx.serialization` (ignora claves
 *   desconocidas para resistir cambios menores de esquema en BBDD).
 *
 * **No instala el [HttpResponseValidator]**: dejamos que Ktor lance las
 * `ClientRequestException` / `ServerResponseException` por defecto, y
 * [com.eneko.proyecthub.core.network.runCatchingDomain] las traduce a
 * [com.eneko.proyecthub.core.result.DomainException].
 */
object SupabaseHttpClientFactory {

    val json: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        explicitNulls = false
        encodeDefaults = true
    }

    fun create(
        engine: HttpClientEngine,
        config: SupabaseConfig,
        sessionStore: SessionStore,
        extraConfig: HttpClientConfig<*>.() -> Unit = {},
    ): HttpClient = HttpClient(engine) {
        // expectSuccess=true → Ktor lanza ClientRequestException/ServerResponseException
        // en 4xx/5xx, que runCatchingDomain traduce a DomainException.
        expectSuccess = true
        install(ContentNegotiation) { json(json) }
        if (config.enableNetworkLogs) {
            install(Logging) { level = LogLevel.INFO }
        }
        defaultRequest {
            contentType(ContentType.Application.Json)
            applyAuth(this, sessionStore, config)
        }
        // Re-emite la cabecera de autorización en cada petición — `defaultRequest`
        // se evalúa antes de cada request, así un login posterior se refleja en
        // la próxima llamada sin recrear el cliente.
        extraConfig()
    }

    private fun applyAuth(
        builder: HttpRequestBuilder,
        sessionStore: SessionStore,
        config: SupabaseConfig,
    ) {
        val token = sessionStore.current?.accessToken ?: config.anonKey
        builder.header("apikey", config.anonKey)
        builder.header(HttpHeaders.Authorization, "Bearer $token")
    }
}
