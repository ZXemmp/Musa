package com.example.myapplication.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.local.ReservaEntity
import com.example.myapplication.model.Horario
import com.example.myapplication.ui.components.HorarioCard
import com.example.myapplication.ui.components.QuantitySelector
import com.example.myapplication.ui.components.SectionTitle
import com.example.myapplication.ui.components.TicketCard

// Vista pura: recibe el estado ya calculado por MuseoViewModel.reservaUi
@Composable
fun ReservarScreen(
    horarios: List<Horario>,
    horarioSeleccionado: String?,
    visitantes: Int,
    cuposMaximos: Int,
    reservaActiva: ReservaEntity?,
    onSelectHorario: (String) -> Unit,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionTitle("Reserva tu visita")
            Text(
                text = "Elige un horario y cuántas personas asistirán",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (reservaActiva != null) {
            item {
                TicketCard(hora = reservaActiva.horario, visitantes = reservaActiva.visitantes)
            }
            item {
                OutlinedButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
                    Text("Cancelar reserva")
                }
            }
        } else {
            items(horarios) { horario ->
                HorarioCard(
                    horario = horario,
                    selected = horario.hora == horarioSeleccionado,
                    onClick = { onSelectHorario(horario.hora) }
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Visitantes", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = if (horarioSeleccionado != null) {
                                    "Máximo $cuposMaximos en este horario"
                                } else {
                                    "Elige primero un horario"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        QuantitySelector(
                            quantity = visitantes,
                            onIncrease = onIncrease,
                            onDecrease = onDecrease
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = onConfirm,
                    enabled = horarioSeleccionado != null && visitantes in 1..cuposMaximos,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Confirmar reserva")
                }
            }
        }
    }
}
