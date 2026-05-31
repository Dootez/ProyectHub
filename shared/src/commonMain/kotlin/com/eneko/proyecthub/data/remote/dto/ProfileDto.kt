package com.eneko.proyecthub.data.remote.dto

import com.eneko.proyecthub.domain.model.Profile
import com.eneko.proyecthub.domain.model.UserRole
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ProfileDto(
    @SerialName("id") val id: String,
    @SerialName("role") val role: String,
    @SerialName("email") val email: String,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("banned") val banned: Boolean = false,
)

internal fun ProfileDto.toDomain(): Profile = Profile(
    id = id,
    role = UserRole.fromRaw(role),
    email = email,
    banned = banned,
)

/** Payload para banear / desbanear a un usuario (PATCH sobre `profiles`). */
@Serializable
internal data class ProfileBanDto(@SerialName("banned") val banned: Boolean)
