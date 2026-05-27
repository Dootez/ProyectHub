package com.eneko.proyecthub.data.remote.session

import com.eneko.proyecthub.domain.model.Session
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Almacén del JWT activo. Es la "fuente de verdad" del `Authorization: Bearer …`
 * que [com.eneko.proyecthub.data.remote.client.SupabaseHttpClient] inyecta en
 * cada petición.
 *
 * Acepta una [SessionStorage] opcional para persistir el estado entre arranques.
 * - Al instanciarse: carga la sesión persistida (si la hay) y la emite por el flow.
 * - En [update]: persiste el cambio (o limpia si llega `null`).
 * - En [clear]: limpia la persistencia.
 *
 * Si no se le pasa storage (o se pasa [NoOpSessionStorage]), el comportamiento
 * es el de "solo memoria" — útil para tests.
 */
class SessionStore(
    private val storage: SessionStorage = NoOpSessionStorage,
) {

    private val _session = MutableStateFlow<Session?>(storage.load())
    val session: StateFlow<Session?> = _session.asStateFlow()

    val current: Session? get() = _session.value

    fun update(session: Session?) {
        _session.value = session
        if (session == null) storage.clear() else storage.save(session)
    }

    fun clear() {
        _session.value = null
        storage.clear()
    }
}
