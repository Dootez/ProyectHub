package com.eneko.proyecthub.domain.model

/**
 * Perfil completo del developer (join entre `profiles` y `developers`).
 *
 * Los seis arrays JSONB se exponen como listas tipadas. La capa de datos los
 * (de)serializa a través de los DTOs correspondientes.
 */
data class DeveloperProfile(
    val id: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val phone: String,
    val contactEmail: String,
    val avatarUrl: String? = null,
    val education: List<Education> = emptyList(),
    val certifications: List<Certification> = emptyList(),
    val languages: List<Language> = emptyList(),
    val experience: List<ExperienceItem> = emptyList(),
    val projects: List<PortfolioProject> = emptyList(),
    val interestLinks: List<InterestLink> = emptyList(),
) {
    val fullName: String get() = "$firstName $lastName".trim()
}
