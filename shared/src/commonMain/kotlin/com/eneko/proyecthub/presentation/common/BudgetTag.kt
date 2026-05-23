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

/** Etiqueta verde destacada del presupuesto en las tarjetas del feed del Developer. */
@Composable
fun BudgetTag(budget: Double, modifier: Modifier = Modifier) {
    Text(
        text = budget.formatAsCurrency(),
        color = Color.White,
        style = MaterialTheme.typography.labelLarge,
        modifier = modifier
            .background(Color(0xFF2E7D32), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp),
    )
}

private fun Double.formatAsCurrency(): String {
    val absVal = if (this < 0) -this else this
    val whole = absVal.toLong()
    val cents = ((absVal - whole) * 100).toLong().let { if (it < 0) -it else it }
    val sign = if (this < 0) "-" else ""
    return "$sign$whole,${cents.toString().padStart(2, '0')} €"
}
