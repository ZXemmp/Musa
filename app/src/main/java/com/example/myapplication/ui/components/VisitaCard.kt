package com.example.myapplication.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.myapplication.sensors.rememberSensorReading
import com.example.myapplication.viewmodel.VisitaUi

// Sensor físico: contador de pasos (TYPE_STEP_COUNTER). Mide el recorrido durante la visita.
@Composable
fun VisitaCard(
    visita: VisitaUi,
    onIniciar: () -> Unit,
    onFinalizar: () -> Unit,
    onLectura: (Float) -> Unit
) {
    val context = LocalContext.current
    val tienePodometro = remember { hayContadorDePasos(context) }
    var permisoDenegado by remember { mutableStateOf(false) }

    val pedirPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        permisoDenegado = !concedido
        if (concedido) onIniciar()
    }

    fun iniciarVisita() {
        val necesitaPermiso = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) !=
                PackageManager.PERMISSION_GRANTED
        if (necesitaPermiso) {
            pedirPermiso.launch(Manifest.permission.ACTIVITY_RECOGNITION)
        } else {
            permisoDenegado = false
            onIniciar()
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Mi visita",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary
            )

            when {
                !tienePodometro -> Text(
                    "Este teléfono no tiene contador de pasos. Puedes visitar el museo igualmente."
                )

                visita.activa -> {
                    // El sensor solo está escuchando mientras la visita está activa
                    PasosListener(onPasos = onLectura)
                    Text(
                        text = "${visita.pasos} pasos · ${visita.metros} m recorridos",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Se mide mientras la visita está activa.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(onClick = onFinalizar) { Text("Finalizar visita") }
                }

                else -> {
                    if (visita.pasos > 0) {
                        Text(
                            "Última visita: ${visita.pasos} pasos · ${visita.metros} m",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Text(
                        "Activa la visita para medir cuánto recorres el museo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(onClick = { iniciarVisita() }) { Text("Iniciar visita") }
                }
            }

            if (permisoDenegado) {
                Text(
                    "Sin permiso de actividad física no podemos contar tus pasos.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun PasosListener(onPasos: (Float) -> Unit) {
    val lectura = rememberSensorReading(Sensor.TYPE_STEP_COUNTER)
    val acumulado = lectura.values.firstOrNull()
    LaunchedEffect(acumulado) {
        if (acumulado != null) onPasos(acumulado)
    }
}

private fun hayContadorDePasos(context: Context): Boolean {
    val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    return sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) != null
}
