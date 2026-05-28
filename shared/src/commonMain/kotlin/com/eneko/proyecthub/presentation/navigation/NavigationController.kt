package com.eneko.proyecthub.presentation.navigation

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Estado compartido entre los [Navigator] internos de cada tab y el [Scaffold]
 * global de [RoleHomeScreen].
 *
 * Cada tab que usa un Navigator anidado escribe aquí su estado de navegación
 * (puede retroceder, cómo retroceder, título de pantalla actual) mediante
 * SideEffect / DisposableEffect. El TopAppBar global los lee para mostrar el
 * botón de volver y el título correcto.
 */
class NavigationController {
    /** true cuando hay al menos una pantalla a la que volver en el tab activo. */
    var canGoBack: Boolean by mutableStateOf(false)

    /** Retroceder al screen anterior del Navigator interno del tab activo. */
    var goBack: () -> Unit = {}

    /**
     * Título a mostrar en el TopAppBar. Vacío → el TopAppBar muestra el título
     * del tab activo (comportamiento por defecto).
     */
    var screenTitle: String by mutableStateOf("")
}

/**
 * Provide a fresh [NavigationController] at the root of [RoleHomeScreen] y
 * consúmelo desde los tabs internos para registrar su navegación.
 */
val LocalNavigationController = compositionLocalOf { NavigationController() }
