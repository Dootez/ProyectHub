package com.eneko.proyecthub.domain.model

/**
 * Tipos serializables que componen los arrays JSONB del CV del developer
 * (`education`, `certifications`, `languages`, `experience`, `projects`,
 * `interest_links`). Todos los campos son nullable para tolerar entradas
 * antiguas con esquema parcial.
 */
data class Education(
    val institution: String,
    val title: String,
    val year: String? = null,
)

data class Certification(
    val name: String,
    val issuer: String? = null,
    val year: String? = null,
)

data class Language(
    val name: String,
    val level: String,
)

data class ExperienceItem(
    val company: String,
    val position: String,
    val period: String? = null,
    val description: String? = null,
)

data class PortfolioProject(
    val name: String,
    val description: String? = null,
    val url: String? = null,
)

data class InterestLink(
    val label: String,
    val url: String,
)
