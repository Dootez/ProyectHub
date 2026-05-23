package com.eneko.proyecthub.data.remote.dto

import com.eneko.proyecthub.domain.model.Certification
import com.eneko.proyecthub.domain.model.Education
import com.eneko.proyecthub.domain.model.ExperienceItem
import com.eneko.proyecthub.domain.model.InterestLink
import com.eneko.proyecthub.domain.model.Language
import com.eneko.proyecthub.domain.model.PortfolioProject
import kotlinx.serialization.Serializable

/**
 * DTOs serializables que viajan dentro de los arrays JSONB del developer.
 * PostgREST acepta listas anidadas directamente — no hace falta envolver
 * en `text` ni hacer cast manual.
 */
@Serializable
internal data class EducationDto(val institution: String, val title: String, val year: String? = null)
@Serializable
internal data class CertificationDto(val name: String, val issuer: String? = null, val year: String? = null)
@Serializable
internal data class LanguageDto(val name: String, val level: String)
@Serializable
internal data class ExperienceItemDto(
    val company: String,
    val position: String,
    val period: String? = null,
    val description: String? = null,
)
@Serializable
internal data class PortfolioProjectDto(
    val name: String,
    val description: String? = null,
    val url: String? = null,
)
@Serializable
internal data class InterestLinkDto(val label: String, val url: String)

internal fun EducationDto.toDomain() = Education(institution, title, year)
internal fun CertificationDto.toDomain() = Certification(name, issuer, year)
internal fun LanguageDto.toDomain() = Language(name, level)
internal fun ExperienceItemDto.toDomain() = ExperienceItem(company, position, period, description)
internal fun PortfolioProjectDto.toDomain() = PortfolioProject(name, description, url)
internal fun InterestLinkDto.toDomain() = InterestLink(label, url)

internal fun Education.toDto() = EducationDto(institution, title, year)
internal fun Certification.toDto() = CertificationDto(name, issuer, year)
internal fun Language.toDto() = LanguageDto(name, level)
internal fun ExperienceItem.toDto() = ExperienceItemDto(company, position, period, description)
internal fun PortfolioProject.toDto() = PortfolioProjectDto(name, description, url)
internal fun InterestLink.toDto() = InterestLinkDto(label, url)
