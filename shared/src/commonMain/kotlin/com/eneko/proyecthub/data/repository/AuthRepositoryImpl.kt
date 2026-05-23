package com.eneko.proyecthub.data.repository

import com.eneko.proyecthub.core.network.runCatchingDomain
import com.eneko.proyecthub.data.remote.auth.AuthApi
import com.eneko.proyecthub.data.remote.auth.toDomain
import com.eneko.proyecthub.data.remote.session.SessionStore
import com.eneko.proyecthub.domain.model.Session
import com.eneko.proyecthub.domain.model.UserRole
import com.eneko.proyecthub.domain.repository.AuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

/**
 * Ejecuta autenticación contra GoTrue y mantiene [SessionStore] al día.
 *
 * - Dispatchers: I/O.
 * - Errores: 400/401 de GoTrue se traducen a [com.eneko.proyecthub.core.result.DomainException.Authentication].
 */
internal class AuthRepositoryImpl(
    private val api: AuthApi,
    private val sessionStore: SessionStore,
    private val nowEpochSeconds: () -> Long,
) : AuthRepository {

    override val session: StateFlow<Session?> = sessionStore.session

    override suspend fun signIn(email: String, password: String): Session = withContext(Dispatchers.IO) {
        runCatchingDomain("la autenticación") {
            val dto = api.signInWithPassword(email, password)
            val mapped = dto.toDomain(nowEpochSeconds())
            sessionStore.update(mapped)
            mapped
        }
    }

    override suspend fun signUp(
        email: String,
        password: String,
        role: UserRole,
        metadata: Map<String, String>,
    ): Session = withContext(Dispatchers.IO) {
        runCatchingDomain("el alta") {
            val full = metadata + mapOf("role" to role.raw)
            val dto = api.signUp(email, password, full)
            val mapped = dto.toDomain(nowEpochSeconds())
            sessionStore.update(mapped)
            mapped
        }
    }

    override suspend fun signOut() = withContext(Dispatchers.IO) {
        runCatchingDomain("el cierre de sesión") {
            try {
                api.signOut()
            } catch (_: Throwable) {
                // Si el JWT ya está expirado o GoTrue rechaza el logout,
                // forzamos el limpiado local de todos modos — la sesión muere
                // localmente aunque el servidor no la pueda invalidar.
            }
            sessionStore.clear()
        }
    }
}
