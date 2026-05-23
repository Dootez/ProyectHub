package com.eneko.proyecthub.domain.repository

import com.eneko.proyecthub.domain.model.CompanyProfile

/** Lectura/actualización del perfil de empresa. */
interface CompanyRepository {

    suspend fun getById(id: String): CompanyProfile

    suspend fun update(profile: CompanyProfile): CompanyProfile
}
