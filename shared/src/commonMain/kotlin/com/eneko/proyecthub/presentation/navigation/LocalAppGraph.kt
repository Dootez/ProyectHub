package com.eneko.proyecthub.presentation.navigation

import androidx.compose.runtime.staticCompositionLocalOf
import com.eneko.proyecthub.di.AppGraph
import com.eneko.proyecthub.domain.model.Session

/**
 * `CompositionLocal` que expone el [AppGraph] a toda la jerarquía Compose por
 * debajo de `App()`. Permite que las pantallas y Tabs de Voyager (que deben
 * ser `data class` u `object` sin args para que el state-saving de Voyager
 * funcione bien) accedan a casos de uso sin recibirlos por constructor.
 *
 * Uso típico dentro de un Tab/Screen:
 * ```
 * val graph = LocalAppGraph.current
 * val vm = remember { HomeFeedViewModel(graph.getValidatedProjects) }
 * ```
 */
val LocalAppGraph = staticCompositionLocalOf<AppGraph> {
    error("LocalAppGraph no provisto: envuelve tu UI con CompositionLocalProvider(LocalAppGraph provides graph)")
}

/**
 * `CompositionLocal` con la sesión actual (no-null). Sólo está disponible
 * dentro del subgrafo autenticado, así que los Tabs pueden asumir que existe.
 */
val LocalSession = staticCompositionLocalOf<Session> {
    error("LocalSession sólo está disponible dentro del subgrafo autenticado.")
}
