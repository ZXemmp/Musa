package com.example.myapplication.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.viewmodel.ClimaEstado
import kotlin.math.roundToInt

// API externa: Open-Meteo. Muestra carga, sin datos, error (con reintento) y resultado.
@Composable
fun ClimaCard(
    estado: ClimaEstado,
    onRetry: () -> Unit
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
                text = "Clima para tu visita",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary
            )

            when (estado) {
                ClimaEstado.Cargando -> Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Consultando el clima…")
                }

                ClimaEstado.SinDatos -> Text("Sin datos de clima por ahora.")

                is ClimaEstado.Error -> {
                    Text(estado.mensaje, color = MaterialTheme.colorScheme.error)
                    OutlinedButton(onClick = onRetry) { Text("Reintentar") }
                }

                is ClimaEstado.Listo -> {
                    val clima = estado.clima
                    Text(
                        text = "${clima.temperatura.roundToInt()} °C · ${clima.descripcion}",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = if (clima.esLluvioso) {
                            "Hay lluvia prevista: empieza tu recorrido por las salas cerradas."
                        } else {
                            "Buen momento para un recorrido completo por el museo."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
