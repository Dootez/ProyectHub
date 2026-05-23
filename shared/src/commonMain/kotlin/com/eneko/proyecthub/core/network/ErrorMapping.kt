package com.eneko.proyecthub.core.network

import com.eneko.proyecthub.core.result.DomainException
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.utils.io.errors.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Punto único de traducción de excepciones de Ktor / PostgREST a
 * [DomainException]. Toda función `suspend` de la capa Data se envuelve con
 * [runCatchingDomain].
 *
 * Reglas críticas:
 *  - [CancellationException] se re-lanza tal cual (estructura de Coroutines).
 *  - `401` se mapea a [DomainException.Authentication] para que el ViewModel
 *    pueda forzar logout.
 *  - `404` y `406` (PostgREST sobre `single()` sin filas) → [DomainException.NotFound].
 *  - `409` / `42501` (RLS) → [DomainException.Conflict].
 */
internal suspend inline fun <T> runCatchingDomain(
    resource: String = "el recurso",
    block: () -> T,
): T {
    return try {
        block()
    } catch (t: CancellationException) {
        throw t
    } catch (t: ClientRequestException) {
        throw t.response.toDomainException(resource)
    } catch (t: ServerResponseException) {
        throw DomainException.Network(t)
    } catch (t: ResponseException) {
        throw DomainException.Network(t)
    } catch (t: HttpRequestTimeoutException) {
        throw DomainException.Network(t)
    } catch (t: SocketTimeoutException) {
        throw DomainException.Network(t)
    } catch (t: ConnectTimeoutException) {
        throw DomainException.Network(t)
    } catch (t: IOException) {
        throw DomainException.Network(t)
    } catch (t: DomainException) {
        throw t
    } catch (t: Throwable) {
        throw DomainException.Unknown(t)
    }
}

private val errorJson = Json { ignoreUnknownKeys = true; isLenient = true }

@Serializable
private data class PostgrestErrorBody(
    @SerialName("code") val code: String? = null,
    @SerialName("message") val message: String? = null,
    @SerialName("details") val details: String? = null,
    @SerialName("hint") val hint: String? = null,
)

internal suspend fun HttpResponse.toDomainException(resource: String): DomainException {
    val rawBody = runCatching { bodyAsText() }.getOrDefault("")
    val parsed = runCatching { errorJson.decodeFromString<PostgrestErrorBody>(rawBody) }.getOrNull()
    val detail = parsed?.message ?: rawBody.ifBlank { "Error ${status.value}." }
    return when (status) {
        HttpStatusCode.Unauthorized -> DomainException.Authentication(detail)
        HttpStatusCode.Forbidden -> DomainException.Authentication(detail)
        HttpStatusCode.NotFound, HttpStatusCode.NotAcceptable ->
            DomainException.NotFound(resource)
        HttpStatusCode.Conflict -> DomainException.Conflict(detail)
        HttpStatusCode.UnprocessableEntity -> DomainException.Validation(detail)
        else -> DomainException.Conflict(detail)
    }
}
