package com.eneko.proyecthub.data.remote.session

import com.eneko.proyecthub.domain.model.Session
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Almacén en memoria del JWT activo. Es la "fuente de verdad" del
 * `Authorization: Bearer …` que [com.eneko.proyecthub.data.remote.client.SupabaseHttpClient]
 * inyecta en cada petición.
 *
 * Para persistencia entre arranques se debe envolver con una capa específica
 * por target (DataStore en Android, NSUserDefaults en iOS, Properties en
 * Desktop). Esa capa queda fuera del shared para no acoplar `commonMain` a
 * APIs de plataforma.
 */
class SessionStore {

    private val _session = MutableStateFlow<Session?>(null)
    val session: StateFlow<Session?> = _session.asStateFlow()

    val current: Session? get() = _session.value

    fun update(session: Session?) { _session.value = session }

    fun clear() { _session.value = null }
}
