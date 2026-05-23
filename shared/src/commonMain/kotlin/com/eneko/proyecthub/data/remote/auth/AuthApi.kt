package com.eneko.proyecthub.data.remote.auth

import com.eneko.proyecthub.core.network.SupabaseConfig
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject

/**
 * Cliente del endpoint `/auth/v1/...` de Supabase (GoTrue).
 *
 * Devuelve [GoTrueSession] sin transformar; la conversión a
 * [com.eneko.proyecthub.domain.model.Session] vive en
 * [com.eneko.proyecthub.data.repository.AuthRepositoryImpl].
 */
internal class AuthApi(
    private val client: HttpClient,
    private val config: SupabaseConfig,
) {

    suspend fun signInWithPassword(email: String, password: String): GoTrueSession =
        client.post("${config.authBaseUrl}/token") {
            parameter("grant_type", "password")
            setBody(SignInRequest(email = email, password = password))
        }.body()

    suspend fun signUp(
        email: String,
        password: String,
        metadata: Map<String, String>,
    ): GoTrueSession = client.post("${config.authBaseUrl}/signup") {
        setBody(
            SignUpRequest(
                email = email,
                password = password,
                data = metadata.toJsonObject(),
            )
        )
    }.body()

    suspend fun signOut() {
        client.post("${config.authBaseUrl}/logout")
    }
}

private fun Map<String, String>.toJsonObject(): JsonObject = buildJsonObject {
    this@toJsonObject.forEach { (key, value) -> put(key, JsonPrimitive(value)) }
}
