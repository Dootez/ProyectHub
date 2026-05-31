package com.eneko.proyecthub

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.eneko.proyecthub.core.network.SupabaseConfig
import com.eneko.proyecthub.data.remote.session.JvmSessionStorage
import com.eneko.proyecthub.di.AppGraph
import java.io.File
import java.util.Properties

/**
 * Entry point del desktop (Compose Multiplatform / JVM).
 *
 * Para arrancar en local:
 *  - Desde Android Studio: configuración de Run "desktopApp".
 *  - Desde terminal: `./gradlew :desktopApp:run`.
 *
 * Las credenciales se leen en este orden:
 *  1. Propiedades del sistema JVM (`-Dsupabase.url=…  -Dsupabase.anonKey=…`).
 *     Útil para CI y para tener varios entornos sin tocar `local.properties`.
 *  2. `local.properties` en el directorio actual de ejecución.
 *  3. `local.properties` en el directorio padre (cuando se ejecuta desde
 *     `desktopApp/` en vez de la raíz del proyecto).
 *
 * Si no se encuentran, la app lanza una excepción clara al instanciar
 * [SupabaseConfig] (URL vacía falla la validación de `https://`).
 */
fun main() {
    val (url, anonKey) = loadSupabaseCredentials()
    val graph = AppGraph(
        config = SupabaseConfig(
            url = url,
            anonKey = anonKey,
            // En desktop dejamos logs OFF por defecto. Si necesitas debug,
            // pásalo como propiedad: `-Dproyecthub.networkLogs=true`.
            enableNetworkLogs = System.getProperty("proyecthub.networkLogs")?.toBoolean() == true,
        ),
        nowEpochSeconds = { System.currentTimeMillis() / 1000 },
        sessionStorage = JvmSessionStorage(),
    )

    application {
        val windowState = rememberWindowState(size = DpSize(1200.dp, 820.dp))
        Window(
            onCloseRequest = ::exitApplication,
            state = windowState,
            title = "ProyectHub — Escritorio",
        ) {
            // adminOnly = true: solo usuarios con rol ADMIN pueden acceder.
            // Si se loga un developer o empresa se cierra la sesión automáticamente.
            App(graph, adminOnly = true)
        }
    }

    // `application { … }` bloquea hasta que se cierra la última ventana.
    // Al volver, liberamos el HttpClient para que el proceso termine limpio.
    graph.close()
}

private fun loadSupabaseCredentials(): Pair<String, String> {
    val sysUrl = System.getProperty("supabase.url")?.takeIf { it.isNotBlank() }
    val sysKey = System.getProperty("supabase.anonKey")?.takeIf { it.isNotBlank() }
    if (sysUrl != null && sysKey != null) return sysUrl to sysKey

    val file = listOf(File("local.properties"), File("../local.properties"))
        .firstOrNull { it.exists() }
        ?: error(
            "No se encontró local.properties. Crea uno en la raíz del proyecto con\n" +
                "  supabase.url=https://<id>.supabase.co\n" +
                "  supabase.anonKey=<anon publishable key>\n" +
                "o pasa las credenciales como propiedades JVM:\n" +
                "  -Dsupabase.url=… -Dsupabase.anonKey=…",
        )

    val props = Properties().apply { file.inputStream().use { load(it) } }
    val url = props.getProperty("supabase.url")?.takeIf { it.isNotBlank() }
        ?: error("supabase.url no está definido en ${file.absolutePath}")
    val key = props.getProperty("supabase.anonKey")?.takeIf { it.isNotBlank() }
        ?: error("supabase.anonKey no está definido en ${file.absolutePath}")
    return url to key
}
