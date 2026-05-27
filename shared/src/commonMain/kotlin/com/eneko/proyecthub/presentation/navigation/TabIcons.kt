package com.eneko.proyecthub.presentation.navigation

import androidx.compose.ui.graphics.vector.ImageVector
import compose.icons.FeatherIcons
import compose.icons.feathericons.BarChart2
import compose.icons.feathericons.Briefcase
import compose.icons.feathericons.CheckSquare
import compose.icons.feathericons.Edit3
import compose.icons.feathericons.Home
import compose.icons.feathericons.Inbox
import compose.icons.feathericons.Search
import compose.icons.feathericons.User
import compose.icons.feathericons.Users

/**
 * Mapeo central de `index` de Tab → icono Feather. Mantener aquí evita que
 * cada `Tab` se importe el icono concreto y lo facilita cambiar más adelante.
 */
internal object TabIcons {
    // Admin
    val Dashboard: ImageVector = FeatherIcons.BarChart2
    val Validate: ImageVector = FeatherIcons.CheckSquare
    val Users: ImageVector = FeatherIcons.Users

    // Developer
    val Feed: ImageVector = FeatherIcons.Search
    val Applications: ImageVector = FeatherIcons.Inbox
    val Profile: ImageVector = FeatherIcons.User

    // Company
    val MyProjects: ImageVector = FeatherIcons.Briefcase
    val Publish: ImageVector = FeatherIcons.Edit3
    val Company: ImageVector = FeatherIcons.Home
}
