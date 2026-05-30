package com.eneko.proyecthub.data.remote.dto

import com.eneko.proyecthub.domain.model.Application
import com.eneko.proyecthub.domain.model.ApplicationStatus
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ApplicationDto(
    @SerialName("id") val id: Long,
    @SerialName("project_id") val projectId: Long,
    @SerialName("developer_id") val developerId: String,
    @SerialName("status") val status: String,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    @SerialName("archived") val archived: Boolean = false,
)

internal fun ApplicationDto.toDomain(): Application = Application(
    id = id,
    projectId = projectId,
    developerId = developerId,
    status = ApplicationStatus.fromRaw(status),
    createdAt = createdAt,
    updatedAt = updatedAt,
    archived = archived,
)

@Serializable
internal data class ApplicationInsertDto(
    @SerialName("project_id") val projectId: Long,
    @SerialName("developer_id") val developerId: String,
)

@Serializable
internal data class ApplicationStatusUpdateDto(@SerialName("status") val status: String)

/** Payload para archivar / desarchivar una postulación. */
@Serializable
internal data class ApplicationArchiveDto(@SerialName("archived") val archived: Boolean)
