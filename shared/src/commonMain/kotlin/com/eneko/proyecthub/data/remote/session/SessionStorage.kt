package com.eneko.proyecthub.data.remote.session

import com.eneko.proyecthub.domain.model.Session

/**
 * Contrato de persistencia de la sesión entre arranques.
 *
 * Implementaciones por target:
 *  - androidMain → `AndroidSessionStorage` con `SharedPreferences`.
 *  - jvmMain (futuro desktop) → file-based (no implementado todavía).
 *
 * Si no se inyecta una implementación, [NoOpSessionStorage] mantiene el
 * comportamiento previo (sólo memoria). Los tests usan `NoOpSessionStorage`
 * para no escribir nada al disco.
 *
 * **Consideración de seguridad**: el JWT es sensible. Para un MVP usamos
 * `SharedPreferences` plano; en producción habría que envolver con
 * `EncryptedSharedPreferences` o `KeyStore` para que un atacante con acceso
 * al dispositivo no pueda leer el token directamente.
 */
interface SessionStorage {
    fun load(): Session?
    fun save(session: Session)
    fun clear()
}

object NoOpSessionStorage : SessionStorage {
    override fun load(): Session? = null
    override fun save(session: Session) = Unit
    override fun clear() = Unit
}
