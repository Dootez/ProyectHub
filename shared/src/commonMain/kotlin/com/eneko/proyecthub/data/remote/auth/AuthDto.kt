package com.eneko.proyecthub.data.remote.auth

import com.eneko.proyecthub.domain.model.Session
import com.eneko.proyecthub.domain.model.UserRole
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

@Serializable
internal data class SignInRequest(
    val email: String,
    val password: String,
)

@Serializable
internal data class SignUpRequest(
    val email: String,
    val password: String,
    val data: JsonObject,
)

@Serializable
internal data class GoTrueUser(
    @SerialName("id") val id: String,
    @SerialName("email") val email: String,
    @SerialName("user_metadata") val metadata: JsonObject? = null,
)

/**
 * Respuesta de GoTrue `/token` y `/signup`. Todos los campos son nullable
 * porque `/signup` con email-confirmation activado devuelve **solo el user**
 * (sin tokens) — la sesión no existe hasta que el usuario clica el link del
 * correo. `signIn` siempre devuelve los tokens; `signUp` puede no hacerlo.
 *
 * Usa [toDomainOrNull] para diferenciar los dos casos en la capa de
 * repositorio.
 */
@Serializable
internal data class GoTrueSession(
    @SerialName("access_token") val accessToken: String? = null,
    @SerialName("refresh_token") val refreshToken: String? = null,
    @SerialName("expires_at") val expiresAt: Long? = null,
    @SerialName("expires_in") val expiresIn: Long? = null,
    @SerialName("user") val user: GoTrueUser? = null,
)

/**
 * Devuelve [Session] si la respuesta trae tokens y user; `null` en caso
 * contrario (típicamente: signup con email confirmation activado).
 */
internal fun GoTrueSession.toDomainOrNull(currentEpochSeconds: Long): Session? {
    val token = accessToken ?: return null
    val refresh = refreshToken ?: return null
    val u = user ?: return null
    val role = u.metadata?.get("role")?.asStringOrNull()
        ?.let(UserRole::fromRaw) ?: UserRole.DEVELOPER
    val absoluteExpiry = expiresAt ?: (currentEpochSeconds + (expiresIn ?: 0L))
    return Session(
        accessToken = token,
        refreshToken = refresh,
        expiresAt = absoluteExpiry,
        userId = u.id,
        email = u.email,
        role = role,
    )
}

private fun JsonElement.asStringOrNull(): String? =
    (this as? JsonPrimitive)?.content
