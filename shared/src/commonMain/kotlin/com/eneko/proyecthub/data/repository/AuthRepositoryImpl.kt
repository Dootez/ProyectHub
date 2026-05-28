package com.eneko.proyecthub.data.repository

import com.eneko.proyecthub.core.network.runCatchingDomain
import com.eneko.proyecthub.core.result.DomainException
import com.eneko.proyecthub.data.remote.auth.AuthApi
import com.eneko.proyecthub.data.remote.auth.toDomainOrNull
import com.eneko.proyecthub.data.remote.session.SessionStore
import com.eneko.proyecthub.domain.model.Session
import com.eneko.proyecthub.domain.model.UserRole
import com.eneko.proyecthub.domain.repository.AuthRepository
import com.eneko.proyecthub.domain.repository.ProfileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

/**
 * Ejecuta autenticación contra GoTrue y mantiene [SessionStore] al día.
 *
 * - Dispatchers: I/O.
 * - Errores: 400/401 de GoTrue se traducen a [DomainException.Authentication].
 * - Si signup devuelve respuesta sin tokens (modo "Confirm email" activado en
 *   Supabase), se lanza [DomainException.Validation] con mensaje accionable
 *   para que la UI lo muestre tal cual.
 */
internal class AuthRepositoryImpl(
    private val api: AuthApi,
    private val sessionStore: SessionStore,
    private val nowEpochSeconds: () -> Long,
    private val profileRepository: ProfileRepository,
) : AuthRepository {

    override val session: StateFlow<Session?> = sessionStore.session

    override suspend fun signIn(email: String, password: String): Session = withContext(Dispatchers.IO) {
        runCatchingDomain("la autenticación") {
            val dto = api.signInWithPassword(email, password)
            val mapped = dto.toDomainOrNull(nowEpochSeconds())
                ?: throw DomainException.Authentication(
                    "Credenciales válidas pero el servidor no devolvió tokens. " +
                        "Si tu cuenta requiere confirmación por email, confírmala antes de iniciar sesión."
                )
            // Activar el token antes de consultar profiles para que la petición
            // siguiente ya vaya autenticada.
            sessionStore.update(mapped)
            // El rol del JWT proviene de user_metadata, que solo existe si se
            // pasó explícitamente en el signup. Usuarios creados desde el
            // dashboard de Supabase (ej. admin) no tienen ese campo → el JWT
            // caería en el fallback DEVELOPER. Leemos el rol real de `profiles`,
            // que es la fuente de verdad, y corregimos la sesión en memoria y en
            // disco antes de devolverla.
            val realRole = profileRepository.getById(mapped.userId).role
            val corrected = mapped.copy(role = realRole)
            sessionStore.update(corrected)
            corrected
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
            val mapped = dto.toDomainOrNull(nowEpochSeconds())
                ?: throw DomainException.Validation(
                    "Cuenta creada. Te hemos enviado un email para confirmar tu " +
                        "dirección — confírmalo y vuelve para iniciar sesión."
                )
            // Mismo patrón que signIn: corregir el rol desde profiles.
            sessionStore.update(mapped)
            val realRole = profileRepository.getById(mapped.userId).role
            val corrected = mapped.copy(role = realRole)
            sessionStore.update(corrected)
            corrected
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
