package com.eneko.proyecthub.data.remote.session

import android.content.Context
import com.eneko.proyecthub.domain.model.Session
import com.eneko.proyecthub.domain.model.UserRole

/**
 * Persistencia de sesión sobre [android.content.SharedPreferences].
 *
 * Las lecturas son síncronas (SharedPreferences mantiene en RAM la primera
 * vez que se accede), así que es seguro llamar a [load] desde
 * `Application.onCreate` sin bloquear.
 */
class AndroidSessionStorage(context: Context) : SessionStorage {

    private val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    override fun load(): Session? {
        val token = prefs.getString(KEY_ACCESS_TOKEN, null) ?: return null
        val refresh = prefs.getString(KEY_REFRESH_TOKEN, null) ?: return null
        val userId = prefs.getString(KEY_USER_ID, null) ?: return null
        val email = prefs.getString(KEY_EMAIL, null) ?: return null
        val role = UserRole.fromRaw(prefs.getString(KEY_ROLE, null))
        val expiresAt = prefs.getLong(KEY_EXPIRES_AT, 0L)
        return Session(
            accessToken = token,
            refreshToken = refresh,
            expiresAt = expiresAt,
            userId = userId,
            email = email,
            role = role,
        )
    }

    override fun save(session: Session) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, session.accessToken)
            .putString(KEY_REFRESH_TOKEN, session.refreshToken)
            .putLong(KEY_EXPIRES_AT, session.expiresAt)
            .putString(KEY_USER_ID, session.userId)
            .putString(KEY_EMAIL, session.email)
            .putString(KEY_ROLE, session.role.raw)
            .apply()
    }

    override fun clear() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val FILE = "proyecthub_session"
        const val KEY_ACCESS_TOKEN = "access_token"
        const val KEY_REFRESH_TOKEN = "refresh_token"
        const val KEY_EXPIRES_AT = "expires_at"
        const val KEY_USER_ID = "user_id"
        const val KEY_EMAIL = "email"
        const val KEY_ROLE = "role"
    }
}
