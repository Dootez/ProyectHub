package com.eneko.proyecthub.data.remote.session

import com.eneko.proyecthub.domain.model.Session
import com.eneko.proyecthub.domain.model.UserRole
import java.io.File
import java.util.Properties

/**
 * Persistencia de sesión sobre un fichero `Properties` en el home del usuario.
 *
 * Ruta por defecto: `${user.home}/.proyecthub/session.properties`. El método
 * `load` se llama de forma síncrona durante la construcción del `AppGraph`
 * (igual que la versión Android) — la lectura es rápida (<10 KB) así que no
 * bloquea perceptiblemente el arranque.
 *
 * **Aviso de seguridad** (igual que la versión Android): el JWT queda en
 * disco en texto plano. Para una versión empaquetada en producción habría
 * que cifrarlo con la API `Keystore` del SO (Windows Credential Manager,
 * macOS Keychain, libsecret en Linux). Para un MVP es aceptable.
 */
class JvmSessionStorage(
    private val file: File = defaultFile(),
) : SessionStorage {

    override fun load(): Session? {
        if (!file.exists()) return null
        val props = Properties().apply { file.inputStream().use { load(it) } }
        val token = props.getProperty(KEY_ACCESS_TOKEN) ?: return null
        val refresh = props.getProperty(KEY_REFRESH_TOKEN) ?: return null
        val userId = props.getProperty(KEY_USER_ID) ?: return null
        val email = props.getProperty(KEY_EMAIL) ?: return null
        val role = UserRole.fromRaw(props.getProperty(KEY_ROLE))
        val expiresAt = props.getProperty(KEY_EXPIRES_AT)?.toLongOrNull() ?: 0L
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
        file.parentFile?.mkdirs()
        val props = Properties()
        props.setProperty(KEY_ACCESS_TOKEN, session.accessToken)
        props.setProperty(KEY_REFRESH_TOKEN, session.refreshToken)
        props.setProperty(KEY_EXPIRES_AT, session.expiresAt.toString())
        props.setProperty(KEY_USER_ID, session.userId)
        props.setProperty(KEY_EMAIL, session.email)
        props.setProperty(KEY_ROLE, session.role.raw)
        file.outputStream().use { props.store(it, "ProyectHub session — NO COMPARTIR") }
    }

    override fun clear() {
        file.delete()
    }

    private companion object {
        const val KEY_ACCESS_TOKEN = "access_token"
        const val KEY_REFRESH_TOKEN = "refresh_token"
        const val KEY_EXPIRES_AT = "expires_at"
        const val KEY_USER_ID = "user_id"
        const val KEY_EMAIL = "email"
        const val KEY_ROLE = "role"

        fun defaultFile(): File =
            File(System.getProperty("user.home"), ".proyecthub/session.properties")
    }
}
