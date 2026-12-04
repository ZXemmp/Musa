package com.example.myapplication.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.sensors.SensorReading
import kotlin.math.roundToInt

// Por debajo de este valor (en lux) la sala se considera tenue, típica de salas con iluminación dirigida.
const val UMBRAL_SALA_TENUE = 50f

// Sensor físico: sensor de luz ambiente (TYPE_LIGHT). Se comprueba disponibilidad antes de usarlo.
@Composable
fun LuzCard(
    luz: SensorReading,
    lux: Float?,
    lecturaAutomatica: Boolean,
    onToggleLectura: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Luz de la sala",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary
            )

            when {
                !luz.available -> Text(
                    "Este teléfono no tiene sensor de luz. Se usa la lectura estándar."
                )
                lux == null -> Text("Midiendo la luz ambiente…")
                else -> Text(
                    "${lux.roundToInt()} lux · " +
                            if (lux < UMBRAL_SALA_TENUE) "Sala tenue" else "Sala iluminada"
                )
            }

            if (luz.available) {
                OutlinedButton(onClick = onToggleLectura) {
                    Text(
                        if (lecturaAutomatica) {
                            "Lectura reforzada automática: activa"
                        } else {
                            "Lectura reforzada automática: inactiva"
                        }
                    )
                }
            }
        }
    }
}
