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
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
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
 * **No instala el [HttpResponseValidator]**: con `expectSuccess = true` ya
 * basta para que Ktor lance `ClientRequestException` / `ServerResponseException`
 * en 4xx/5xx, y [com.eneko.proyecthub.core.network.runCatchingDomain] las
 * traduce a [com.eneko.proyecthub.core.result.DomainException].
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
            install(Logging) {
                // INFO loguea método + URL + status. Antes usábamos ALL (cabeceras
                // y body completos) y se notaba en el rendimiento durante el
                // pull-to-refresh: cada list response (cientos de bytes) se
                // imprimía línea a línea en logcat. Si necesitas debug fino
                // puntual, sube a HEADERS o ALL temporalmente.
                level = LogLevel.INFO
                // Logger explícito con un tag reconocible — el por defecto de Ktor
                // imprime con tag `System.out` en Android, complicando el filtrado.
                logger = object : Logger {
                    override fun log(message: String) {
                        println("[SupabaseHttp] $message")
                    }
                }
                // Redacta el JWT del header Authorization aunque a nivel INFO no
                // se impriman headers — defensivo por si alguien sube el nivel.
                sanitizeHeader { header -> header == HttpHeaders.Authorization.toString() }
            }
        }
        // `defaultRequest` se evalúa antes de cada request, así un login
        // posterior se refleja en la próxima llamada sin recrear el cliente.
        // OJO: el receiver aquí es `DefaultRequest.DefaultRequestBuilder`, no
        // `HttpRequestBuilder`; por eso la lógica está inlineada en vez de
        // delegada a una función con firma `HttpRequestBuilder` (cambio
        // de tipo desde Ktor 3.0).
        defaultRequest {
            contentType(ContentType.Application.Json)
            val token = sessionStore.current?.accessToken ?: config.anonKey
            header("apikey", config.anonKey)
            header(HttpHeaders.Authorization, "Bearer $token")
        }
        extraConfig()
    }
}
