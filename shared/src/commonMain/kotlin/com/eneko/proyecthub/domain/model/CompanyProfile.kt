package com.eneko.proyecthub.domain.model

/** Perfil de empresa (join entre `profiles` y `companies`). */
data class CompanyProfile(
    val id: String,
    val email: String,
    val companyName: String,
    val cif: String,
    val sector: String,
    val employeeCount: Int,
)
