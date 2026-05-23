package com.eneko.proyecthub.data.remote.dto

import com.eneko.proyecthub.domain.model.Project
import com.eneko.proyecthub.domain.model.ProjectStatus
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ProjectDto(
    @SerialName("id") val id: Long,
    @SerialName("company_id") val companyId: String,
    @SerialName("title") val title: String,
    @SerialName("description") val description: String,
    @SerialName("tech_stack") val techStack: List<String> = emptyList(),
    @SerialName("experience_level") val experienceLevel: String,
    @SerialName("budget") val budget: Double,
    @SerialName("status") val status: String,
    @SerialName("created_at") val createdAt: String? = null,
)

internal fun ProjectDto.toDomain(): Project = Project(
    id = id,
    companyId = companyId,
    title = title,
    description = description,
    techStack = techStack,
    experienceLevel = experienceLevel,
    budget = budget,
    status = ProjectStatus.fromRaw(status),
    createdAt = createdAt,
)

/** Payload de INSERT — el `id` lo genera Postgres por IDENTITY. */
@Serializable
internal data class ProjectInsertDto(
    @SerialName("company_id") val companyId: String,
    @SerialName("title") val title: String,
    @SerialName("description") val description: String,
    @SerialName("tech_stack") val techStack: List<String>,
    @SerialName("experience_level") val experienceLevel: String,
    @SerialName("budget") val budget: Double,
    @SerialName("status") val status: String,
)

internal fun Project.toInsertDto() = ProjectInsertDto(
    companyId = companyId,
    title = title,
    description = description,
    techStack = techStack,
    experienceLevel = experienceLevel,
    budget = budget,
    status = status.raw,
)

/** Payload de UPDATE de contenido — sin `status` para preservar la moderación. */
@Serializable
internal data class ProjectContentUpdateDto(
    @SerialName("title") val title: String,
    @SerialName("description") val description: String,
    @SerialName("tech_stack") val techStack: List<String>,
    @SerialName("experience_level") val experienceLevel: String,
    @SerialName("budget") val budget: Double,
)

internal fun Project.toContentUpdateDto() = ProjectContentUpdateDto(
    title = title,
    description = description,
    techStack = techStack,
    experienceLevel = experienceLevel,
    budget = budget,
)

@Serializable
internal data class ProjectStatusUpdateDto(@SerialName("status") val status: String)
