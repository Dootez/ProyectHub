package com.eneko.proyecthub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.eneko.proyecthub.core.network.SupabaseConfig
import com.eneko.proyecthub.di.AppGraph
import io.ktor.client.engine.okhttp.OkHttp

/**
 * Entry point Android. Instancia el [AppGraph] una sola vez por proceso
 * (a través de [ProyectHubApp]) y lo pasa al composable raíz.
 *
 * Credenciales: se leen del `BuildConfig` que genera AGP a partir de
 * `local.properties` (ver `androidApp/build.gradle.kts`). Si el archivo no
 * contiene las claves, [SupabaseConfig.init] fallará con `IllegalArgumentException`
 * al instanciar — es deliberado: mejor petar al arrancar que enviar peticiones
 * con `url=""`.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val graph = (application as ProyectHubApp).graph
        setContent { App(graph) }
    }
}

/**
 * `Application` subclass que crea el `AppGraph` con el engine OkHttp para
 * Android. El graph es singleton dentro del proceso y se reusa entre activities.
 */
class ProyectHubApp : android.app.Application() {

    lateinit var graph: AppGraph
        private set

    override fun onCreate() {
        super.onCreate()
        graph = AppGraph(
            engine = OkHttp.create(),
            config = SupabaseConfig(
                url = BuildConfig.SUPABASE_URL,
                anonKey = BuildConfig.SUPABASE_ANON_KEY,
                enableNetworkLogs = BuildConfig.DEBUG,
            ),
            nowEpochSeconds = { System.currentTimeMillis() / 1000 },
        )
    }

    override fun onTerminate() {
        graph.close()
        super.onTerminate()
    }
}
