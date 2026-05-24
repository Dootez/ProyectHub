package com.eneko.proyecthub.presentation.theme

import androidx.compose.ui.graphics.Color

/**
 * Paleta "Cálido neutro con acento coral".
 *
 * - Primary coral (#E66A4D) para acciones principales.
 * - Secondary verde (#2E7D32) deliberadamente alineado con el `BudgetTag`
 *   para que el verde "esto suma dinero" sea coherente en toda la app.
 * - Tertiary marrón cálido para acentos suaves.
 * - Fondos beige/marrón en vez de blancos/grises puros → sensación más humana.
 *
 * Los tokens están agrupados por scheme (light/dark) y mapeados en `Theme.kt`
 * a los slots de `androidx.compose.material3.ColorScheme`.
 */
internal object ProyectHubColors {

    // -------- LIGHT --------
    object Light {
        val Primary = Color(0xFFE66A4D)
        val OnPrimary = Color(0xFFFFFFFF)
        val PrimaryContainer = Color(0xFFFFDBD0)
        val OnPrimaryContainer = Color(0xFF3C1300)

        val Secondary = Color(0xFF2E7D32)
        val OnSecondary = Color(0xFFFFFFFF)
        val SecondaryContainer = Color(0xFFB8E6BA)
        val OnSecondaryContainer = Color(0xFF002106)

        val Tertiary = Color(0xFF8A6E4B)
        val OnTertiary = Color(0xFFFFFFFF)
        val TertiaryContainer = Color(0xFFFFDBA3)
        val OnTertiaryContainer = Color(0xFF2B1700)

        val Error = Color(0xFFC0392B)
        val OnError = Color(0xFFFFFFFF)
        val ErrorContainer = Color(0xFFFFDAD4)
        val OnErrorContainer = Color(0xFF410001)

        val Background = Color(0xFFFAF7F2)
        val OnBackground = Color(0xFF1F1B16)
        val Surface = Color(0xFFFFFFFF)
        val OnSurface = Color(0xFF1F1B16)
        val SurfaceVariant = Color(0xFFF3EDE5)
        val OnSurfaceVariant = Color(0xFF524238)

        val Outline = Color(0xFF857267)
        val OutlineVariant = Color(0xFFD8C9BC)
    }

    // -------- DARK --------
    object Dark {
        val Primary = Color(0xFFFFB59B)
        val OnPrimary = Color(0xFF5A1F0E)
        val PrimaryContainer = Color(0xFF7E2F1A)
        val OnPrimaryContainer = Color(0xFFFFDBD0)

        val Secondary = Color(0xFF88D58B)
        val OnSecondary = Color(0xFF00390C)
        val SecondaryContainer = Color(0xFF1A5E1F)
        val OnSecondaryContainer = Color(0xFFB8E6BA)

        val Tertiary = Color(0xFFFFB97B)
        val OnTertiary = Color(0xFF482900)
        val TertiaryContainer = Color(0xFF683E00)
        val OnTertiaryContainer = Color(0xFFFFDBA3)

        val Error = Color(0xFFFFB4AB)
        val OnError = Color(0xFF690005)
        val ErrorContainer = Color(0xFF93000A)
        val OnErrorContainer = Color(0xFFFFDAD6)

        val Background = Color(0xFF1B1814)
        val OnBackground = Color(0xFFECE2D9)
        val Surface = Color(0xFF272320)
        val OnSurface = Color(0xFFECE2D9)
        val SurfaceVariant = Color(0xFF3A3027)
        val OnSurfaceVariant = Color(0xFFD8C9BC)

        val Outline = Color(0xFFA1907F)
        val OutlineVariant = Color(0xFF524238)
    }
}
