package com.eneko.proyecthub.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.eneko.proyecthub.domain.model.ApplicationStatus

/**
 * Función de extensión que devuelve el color del badge según el enum:
 *
 *  - `UNREAD`      → Gris
 *  - `READ`        → Azul
 *  - `IN_PROGRESS` → Naranja
 *  - `ACCEPTED`    → Verde
 *  - `REJECTED`    → Rojo
 *  - `WITHDRAWN`   → Gris oscuro (estado terminal del Developer)
 */
fun ApplicationStatus.badgeColor(): Color = when (this) {
    ApplicationStatus.UNREAD -> Color(0xFF9E9E9E)
    ApplicationStatus.READ -> Color(0xFF1976D2)
    ApplicationStatus.IN_PROGRESS -> Color(0xFFF57C00)
    ApplicationStatus.ACCEPTED -> Color(0xFF2E7D32)
    ApplicationStatus.REJECTED -> Color(0xFFC62828)
    ApplicationStatus.WITHDRAWN -> Color(0xFF616161)
}

fun ApplicationStatus.label(): String = when (this) {
    ApplicationStatus.UNREAD -> "No leída"
    ApplicationStatus.READ -> "Leída"
    ApplicationStatus.IN_PROGRESS -> "En proceso"
    ApplicationStatus.ACCEPTED -> "Aceptada"
    ApplicationStatus.REJECTED -> "Rechazada"
    ApplicationStatus.WITHDRAWN -> "Retirada"
}

@Composable
fun StatusBadge(status: ApplicationStatus, modifier: Modifier = Modifier) {
    Text(
        text = status.label(),
        color = Color.White,
        style = MaterialTheme.typography.labelSmall,
        modifier = modifier
            .background(status.badgeColor(), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}
