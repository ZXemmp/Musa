package com.example.myapplication.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.myapplication.model.Obra
import com.example.myapplication.viewmodel.MetEstado
import com.example.myapplication.viewmodel.MetViewModel

// API externa: colección de The Met. Muestra carga, sin resultados, error (con reintento) y resultados.
@Composable
fun MetCard(
    obra: Obra,
    met: MetViewModel
) {
    val context = LocalContext.current
    LaunchedEffect(obra.id) { met.cargarObra(obra) }
    val estado by met.estado.collectAsState()

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Más en The Met",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.secondary
        )
        Text(
            text = "Obras relacionadas de la colección del Metropolitan Museum de Nueva York.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        when (val e = estado) {
            MetEstado.Inactivo, MetEstado.Cargando -> Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                Text("  Buscando en la colección…")
            }

            MetEstado.SinResultados -> Text("The Met no tiene obras relacionadas con esta pieza.")

            is MetEstado.Error -> {
                Text(e.mensaje, color = MaterialTheme.colorScheme.error)
                OutlinedButton(onClick = { met.reintentar() }) { Text("Reintentar") }
            }

            is MetEstado.Listo -> e.obras.forEach { obraMet ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(obraMet.titulo, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${obraMet.artista}${if (obraMet.fecha.isNotBlank()) " · ${obraMet.fecha}" else ""}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (obraMet.medio.isNotBlank()) {
                            Text(
                                obraMet.medio,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (obraMet.url.isNotBlank()) {
                            OutlinedButton(onClick = { abrirEnlace(context, obraMet.url) }) {
                                Text("Ver en The Met")
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun abrirEnlace(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (e: ActivityNotFoundException) {
        // No hay navegador disponible: no hacemos nada
    }
}
