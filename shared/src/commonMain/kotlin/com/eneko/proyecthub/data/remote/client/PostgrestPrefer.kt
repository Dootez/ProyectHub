package com.eneko.proyecthub.data.remote.client

/**
 * Cabeceras `Prefer:` que entiende PostgREST. Encapsular evita typos en los
 * call sites.
 */
internal object PostgrestPrefer {
    const val RETURN_REPRESENTATION = "return=representation"
    const val RETURN_MINIMAL = "return=minimal"
    const val COUNT_EXACT = "count=exact"
    const val SINGLE_OBJECT = "params=single-object"
}

internal object PostgrestAccept {
    /** Devuelve la única fila como objeto JSON en vez de array. */
    const val SINGLE_OBJECT = "application/vnd.pgrst.object+json"
}
