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
import kotlinx.serialization.SerializationException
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
    } catch (t: SerializationException) {
        // La respuesta llegó pero no pudo deserializarse — normalmente indica que
        // la función RPC o tabla no tiene la firma esperada, o que los nombres de
        // columna no coinciden con el DTO. El mensaje original de kotlinx ayuda
        // a diagnosticar sin exponer detalles técnicos al usuario final.
        throw DomainException.Conflict(
            "La respuesta del servidor no tiene el formato esperado " +
                "para '$resource'. Comprueba que la función RPC o la tabla " +
                "existe en la base de datos con la firma correcta."
        )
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

    // Mapear códigos de error de PostgreSQL a mensajes legibles por el usuario.
    // Los códigos vienen en el campo "code" del body JSON de PostgREST.
    val friendlyMessage = friendlyMessageFor(parsed, resource)

    return when (status) {
        HttpStatusCode.Unauthorized,
        HttpStatusCode.Forbidden -> DomainException.Authentication(friendlyMessage)
        HttpStatusCode.NotFound,
        HttpStatusCode.NotAcceptable -> DomainException.NotFound(resource)
        HttpStatusCode.Conflict,
        HttpStatusCode.UnprocessableEntity -> DomainException.Conflict(friendlyMessage)
        else -> DomainException.Conflict(friendlyMessage)
    }
}

/**
 * Convierte el error body de PostgREST en un mensaje legible para el usuario.
 *
 * Los códigos relevantes de PostgreSQL:
 *  - `23505` unique_violation  → duplicado (ej. postulación repetida).
 *  - `23503` foreign_key       → recurso referenciado no existe.
 *  - `42501` insufficient_priv → RLS / sin permiso de acceso.
 *  - `PGRST` prefix            → errores propios de PostgREST.
 */
private fun friendlyMessageFor(error: PostgrestErrorBody?, resource: String): String {
    return when (error?.code) {
        "23505" -> friendlyUniqueViolation(error.message, resource)
        "23503" -> "El recurso al que intentas acceder ya no está disponible."
        "42501" -> "No tienes permiso para realizar esta acción."
        "PGRST116" -> "No se encontró $resource."  // single() sin filas
        else -> {
            // Fallback: si el mensaje técnico existe, ocultarlo y dar un genérico.
            val rawMsg = error?.message ?: ""
            if (rawMsg.isBlank() || rawMsg.looksLikeTechnical()) {
                "No se pudo completar la operación. Inténtalo de nuevo."
            } else {
                rawMsg
            }
        }
    }
}

/**
 * Detecta si una cadena parece un mensaje técnico de base de datos que no
 * debería mostrarse directamente al usuario.
 */
private fun String.looksLikeTechnical(): Boolean =
    contains("constraint", ignoreCase = true) ||
        contains("violates", ignoreCase = true) ||
        contains("duplicate key", ignoreCase = true) ||
        contains("syntax error", ignoreCase = true) ||
        contains("relation \"", ignoreCase = true) ||
        contains("column \"", ignoreCase = true)

/**
 * Traduce un error `23505` (unique_violation) a un mensaje contextual.
 * Si el nombre del constraint da pistas sobre el recurso, usarlo.
 */
private fun friendlyUniqueViolation(rawMessage: String?, resource: String): String {
    val msg = rawMessage?.lowercase() ?: ""
    return when {
        msg.contains("application") || resource.contains("postulación") ->
            "Ya te has postulado a esta oferta. No puedes enviar dos candidaturas al mismo proyecto."
        msg.contains("profile") || msg.contains("user") ->
            "Ya existe una cuenta con esos datos."
        else ->
            "Ya existe un registro con esos datos. No se pueden duplicar."
    }
}
