package com.eneko.proyecthub.data.remote.dto

import com.eneko.proyecthub.domain.model.DeveloperProfile
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTO de la tabla `developers`. El email del perfil base (`profiles.email`)
 * no vive aquí — se rellena en el repositorio haciendo embed PostgREST:
 * `select=*,profiles(email)`.
 */
@Serializable
internal data class DeveloperDto(
    @SerialName("id") val id: String,
    @SerialName("first_name") val firstName: String,
    @SerialName("last_name") val lastName: String,
    @SerialName("phone") val phone: String,
    @SerialName("contact_email") val contactEmail: String,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("education") val education: List<EducationDto> = emptyList(),
    @SerialName("certifications") val certifications: List<CertificationDto> = emptyList(),
    @SerialName("languages") val languages: List<LanguageDto> = emptyList(),
    @SerialName("experience") val experience: List<ExperienceItemDto> = emptyList(),
    @SerialName("projects") val projects: List<PortfolioProjectDto> = emptyList(),
    @SerialName("interest_links") val interestLinks: List<InterestLinkDto> = emptyList(),
    @SerialName("profiles") val profile: ProfileEmail? = null,
) {
    @Serializable
    internal data class ProfileEmail(@SerialName("email") val email: String)
}

internal fun DeveloperDto.toDomain(): DeveloperProfile = DeveloperProfile(
    id = id,
    email = profile?.email ?: contactEmail,
    firstName = firstName,
    lastName = lastName,
    phone = phone,
    contactEmail = contactEmail,
    avatarUrl = avatarUrl,
    education = education.map { it.toDomain() },
    certifications = certifications.map { it.toDomain() },
    languages = languages.map { it.toDomain() },
    experience = experience.map { it.toDomain() },
    projects = projects.map { it.toDomain() },
    interestLinks = interestLinks.map { it.toDomain() },
)

/** Payload de PATCH /developers — no incluye `id` ni `profile`. */
@Serializable
internal data class DeveloperUpdateDto(
    @SerialName("first_name") val firstName: String,
    @SerialName("last_name") val lastName: String,
    @SerialName("phone") val phone: String,
    @SerialName("contact_email") val contactEmail: String,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("education") val education: List<EducationDto>,
    @SerialName("certifications") val certifications: List<CertificationDto>,
    @SerialName("languages") val languages: List<LanguageDto>,
    @SerialName("experience") val experience: List<ExperienceItemDto>,
    @SerialName("projects") val projects: List<PortfolioProjectDto>,
    @SerialName("interest_links") val interestLinks: List<InterestLinkDto>,
)

internal fun DeveloperProfile.toUpdateDto() = DeveloperUpdateDto(
    firstName = firstName,
    lastName = lastName,
    phone = phone,
    contactEmail = contactEmail,
    avatarUrl = avatarUrl,
    education = education.map { it.toDto() },
    certifications = certifications.map { it.toDto() },
    languages = languages.map { it.toDto() },
    experience = experience.map { it.toDto() },
    projects = projects.map { it.toDto() },
    interestLinks = interestLinks.map { it.toDto() },
)
