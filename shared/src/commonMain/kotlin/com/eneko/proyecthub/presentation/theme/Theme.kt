package com.eneko.proyecthub.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

/**
 * Theme principal de la app. Envuelve a `MaterialTheme` con la paleta
 * "Cálido neutro con acento coral" y detecta automáticamente light/dark.
 *
 * Uso:
 * ```
 * ProyectHubTheme {
 *     // contenido
 * }
 * ```
 *
 * @param darkTheme override manual del modo oscuro. Por defecto sigue al
 *  sistema operativo via [isSystemInDarkTheme].
 */
@Composable
fun ProyectHubTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        // Tipografía y formas se quedan en los defaults de Material 3 hasta
        // que decidamos un type scale propio.
        content = content,
    )
}

private val LightColors: ColorScheme = lightColorScheme(
    primary = ProyectHubColors.Light.Primary,
    onPrimary = ProyectHubColors.Light.OnPrimary,
    primaryContainer = ProyectHubColors.Light.PrimaryContainer,
    onPrimaryContainer = ProyectHubColors.Light.OnPrimaryContainer,
    secondary = ProyectHubColors.Light.Secondary,
    onSecondary = ProyectHubColors.Light.OnSecondary,
    secondaryContainer = ProyectHubColors.Light.SecondaryContainer,
    onSecondaryContainer = ProyectHubColors.Light.OnSecondaryContainer,
    tertiary = ProyectHubColors.Light.Tertiary,
    onTertiary = ProyectHubColors.Light.OnTertiary,
    tertiaryContainer = ProyectHubColors.Light.TertiaryContainer,
    onTertiaryContainer = ProyectHubColors.Light.OnTertiaryContainer,
    error = ProyectHubColors.Light.Error,
    onError = ProyectHubColors.Light.OnError,
    errorContainer = ProyectHubColors.Light.ErrorContainer,
    onErrorContainer = ProyectHubColors.Light.OnErrorContainer,
    background = ProyectHubColors.Light.Background,
    onBackground = ProyectHubColors.Light.OnBackground,
    surface = ProyectHubColors.Light.Surface,
    onSurface = ProyectHubColors.Light.OnSurface,
    surfaceVariant = ProyectHubColors.Light.SurfaceVariant,
    onSurfaceVariant = ProyectHubColors.Light.OnSurfaceVariant,
    outline = ProyectHubColors.Light.Outline,
    outlineVariant = ProyectHubColors.Light.OutlineVariant,
)

private val DarkColors: ColorScheme = darkColorScheme(
    primary = ProyectHubColors.Dark.Primary,
    onPrimary = ProyectHubColors.Dark.OnPrimary,
    primaryContainer = ProyectHubColors.Dark.PrimaryContainer,
    onPrimaryContainer = ProyectHubColors.Dark.OnPrimaryContainer,
    secondary = ProyectHubColors.Dark.Secondary,
    onSecondary = ProyectHubColors.Dark.OnSecondary,
    secondaryContainer = ProyectHubColors.Dark.SecondaryContainer,
    onSecondaryContainer = ProyectHubColors.Dark.OnSecondaryContainer,
    tertiary = ProyectHubColors.Dark.Tertiary,
    onTertiary = ProyectHubColors.Dark.OnTertiary,
    tertiaryContainer = ProyectHubColors.Dark.TertiaryContainer,
    onTertiaryContainer = ProyectHubColors.Dark.OnTertiaryContainer,
    error = ProyectHubColors.Dark.Error,
    onError = ProyectHubColors.Dark.OnError,
    errorContainer = ProyectHubColors.Dark.ErrorContainer,
    onErrorContainer = ProyectHubColors.Dark.OnErrorContainer,
    background = ProyectHubColors.Dark.Background,
    onBackground = ProyectHubColors.Dark.OnBackground,
    surface = ProyectHubColors.Dark.Surface,
    onSurface = ProyectHubColors.Dark.OnSurface,
    surfaceVariant = ProyectHubColors.Dark.SurfaceVariant,
    onSurfaceVariant = ProyectHubColors.Dark.OnSurfaceVariant,
    outline = ProyectHubColors.Dark.Outline,
    outlineVariant = ProyectHubColors.Dark.OutlineVariant,
)
