package com.eneko.proyecthub.core.network

/**
 * Parámetros de conexión a Supabase. Se inyectan al construir el grafo de DI
 * (ver `App.kt` de cada target).
 *
 * @param url URL pública del proyecto (ej. `https://abcd1234.supabase.co`),
 *  **sin** la barra final.
 * @param anonKey clave anónima pública (`anon` / `publishable`). Va siempre en
 *  la cabecera `apikey` y como Bearer cuando aún no hay JWT de usuario.
 * @param enableNetworkLogs si `true`, instala el `Logging` plugin de Ktor con
 *  nivel `INFO`. Útil sólo en debug — en release debe quedar a `false` para
 *  no filtrar tokens.
 */
data class SupabaseConfig(
    val url: String,
    val anonKey: String,
    val enableNetworkLogs: Boolean = false,
) {
    init {
        require(url.startsWith("https://")) { "La URL de Supabase debe usar https." }
        require(!url.endsWith("/")) { "La URL no debe terminar con '/'." }
        require(anonKey.isNotBlank()) { "anonKey no puede estar vacía." }
    }

    val restBaseUrl: String get() = "$url/rest/v1"
    val authBaseUrl: String get() = "$url/auth/v1"
}
