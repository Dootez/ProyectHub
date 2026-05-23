package com.eneko.proyecthub.data.remote.dto

import com.eneko.proyecthub.domain.model.CompanyProfile
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class CompanyDto(
    @SerialName("id") val id: String,
    @SerialName("company_name") val companyName: String,
    @SerialName("cif") val cif: String,
    @SerialName("sector") val sector: String,
    @SerialName("employee_count") val employeeCount: Int,
    @SerialName("profiles") val profile: ProfileEmail? = null,
) {
    @Serializable
    internal data class ProfileEmail(@SerialName("email") val email: String)
}

internal fun CompanyDto.toDomain(): CompanyProfile = CompanyProfile(
    id = id,
    email = profile?.email ?: "",
    companyName = companyName,
    cif = cif,
    sector = sector,
    employeeCount = employeeCount,
)

@Serializable
internal data class CompanyUpdateDto(
    @SerialName("company_name") val companyName: String,
    @SerialName("cif") val cif: String,
    @SerialName("sector") val sector: String,
    @SerialName("employee_count") val employeeCount: Int,
)

internal fun CompanyProfile.toUpdateDto() = CompanyUpdateDto(
    companyName = companyName,
    cif = cif,
    sector = sector,
    employeeCount = employeeCount,
)
