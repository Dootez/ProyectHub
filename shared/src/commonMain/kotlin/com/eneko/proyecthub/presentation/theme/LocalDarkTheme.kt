package com.eneko.proyecthub.presentation.theme

import androidx.compose.runtime.compositionLocalOf

/**
 * Expone el estado del modo oscuro y su toggle a toda la jerarquía Compose.
 *
 * Se provee en [com.eneko.proyecthub.App] como un par (isDark, toggleDark).
 * El botón del TopAppBar de [RoleHomeScreen] llama a `toggleDark()` para
 * alternar el tema sin necesidad de reiniciar la app.
 *
 * Uso:
 * ```
 * val (isDark, toggle) = LocalDarkTheme.current
 * IconButton(onClick = toggle) { … }
 * ```
 */
val LocalDarkTheme = compositionLocalOf<Pair<Boolean, () -> Unit>> {
    error("LocalDarkTheme no provisto: envuelve tu UI en App()")
}
