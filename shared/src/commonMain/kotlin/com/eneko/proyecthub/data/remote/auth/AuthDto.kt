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

@Serializable
internal data class GoTrueSession(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String,
    @SerialName("expires_at") val expiresAt: Long? = null,
    @SerialName("expires_in") val expiresIn: Long? = null,
    @SerialName("user") val user: GoTrueUser,
)

internal fun GoTrueSession.toDomain(currentEpochSeconds: Long): Session {
    val role = user.metadata?.get("role")?.asStringOrNull()
        ?.let(UserRole::fromRaw) ?: UserRole.DEVELOPER
    val absoluteExpiry = expiresAt ?: (currentEpochSeconds + (expiresIn ?: 0L))
    return Session(
        accessToken = accessToken,
        refreshToken = refreshToken,
        expiresAt = absoluteExpiry,
        userId = user.id,
        email = user.email,
        role = role,
    )
}

private fun JsonElement.asStringOrNull(): String? =
    (this as? JsonPrimitive)?.content
