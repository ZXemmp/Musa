package com.example.myapplication.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.model.Comentario
import com.example.myapplication.viewmodel.ComentarioViewModel

// API propia (MockAPI): listar, crear, editar y eliminar opiniones de la obra.
@Composable
fun ComentariosSection(
    obraId: Int,
    viewModel: ComentarioViewModel
) {
    LaunchedEffect(obraId) { viewModel.cargarObra(obraId) }

    val comentarios by viewModel.comentarios.collectAsState()
    val cargando by viewModel.isLoading.collectAsState()
    val guardando by viewModel.isSaving.collectAsState()
    val errorMensaje by viewModel.errorMessage.collectAsState()
    val propietario by viewModel.propietario.collectAsState()

    var texto by remember(obraId) { mutableStateOf("") }
    var calificacion by remember(obraId) { mutableStateOf(5) }
    var editando by remember(obraId) { mutableStateOf<Comentario?>(null) }

    fun limpiarFormulario() {
        texto = ""
        calificacion = 5
        editando = null
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Opiniones de visitantes",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.secondary
        )

        if (comentarios.isNotEmpty()) {
            val promedio = comentarios.map { it.calificacion }.average()
            Text(
                text = "★ ${"%.1f".format(promedio)} · ${comentarios.size} opinión(es)",
                style = MaterialTheme.typography.titleMedium
            )
        }

        if (cargando) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                Text("  Cargando opiniones…")
            }
        }

        errorMensaje?.let { mensaje ->
            Text(mensaje, color = MaterialTheme.colorScheme.error)
        }

        if (!cargando && errorMensaje != null) {
            OutlinedButton(onClick = { viewModel.cargarComentarios() }) {
                Text("Reintentar")
            }
        }

        if (!cargando && errorMensaje == null && comentarios.isEmpty()) {
            Text("Aún no hay opiniones para esta obra. Sé la primera persona en opinar.")
        }

        comentarios.forEach { comentario ->
            OpinionCard(
                comentario = comentario,
                esPropia = comentario.userId == propietario,
                onEditar = {
                    editando = comentario
                    texto = comentario.texto
                    calificacion = comentario.calificacion
                },
                onEliminar = { viewModel.eliminar(comentario) }
            )
        }

        // Formulario: publicar o editar (validación y bloqueo de envíos duplicados)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (editando == null) "Deja tu opinión" else "Editando tu opinión",
                    style = MaterialTheme.typography.titleMedium
                )

                OutlinedTextField(
                    value = texto,
                    onValueChange = { texto = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Tu opinión (5 a 280 caracteres)") },
                    minLines = 2,
                    maxLines = 4
                )

                Text("Calificación", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..5).forEach { n ->
                        OutlinedButton(
                            onClick = { calificacion = n },
                            contentPadding = PaddingValues(horizontal = 10.dp)
                        ) {
                            Text(if (n == calificacion) "★$n" else "$n")
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        enabled = !guardando,
                        onClick = {
                            val aEditar = editando
                            if (aEditar == null) {
                                viewModel.publicar(texto, calificacion) { ok -> if (ok) limpiarFormulario() }
                            } else {
                                viewModel.editar(aEditar, texto, calificacion) { ok -> if (ok) limpiarFormulario() }
                            }
                        }
                    ) {
                        Text(
                            when {
                                guardando -> "Guardando…"
                                editando == null -> "Publicar"
                                else -> "Guardar cambios"
                            }
                        )
                    }
                    if (editando != null) {
                        OutlinedButton(onClick = { limpiarFormulario() }) { Text("Cancelar") }
                    }
                }
            }
        }
    }
}

@Composable
private fun OpinionCard(
    comentario: Comentario,
    esPropia: Boolean,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(comentario.autor, style = MaterialTheme.typography.titleSmall)
                Text(estrellas(comentario.calificacion), color = MaterialTheme.colorScheme.secondary)
            }
            Text(comentario.texto, style = MaterialTheme.typography.bodyMedium)
            if (esPropia) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onEditar) { Text("Editar") }
                    OutlinedButton(onClick = onEliminar) { Text("Eliminar") }
                }
            }
        }
    }
}

private fun estrellas(n: Int): String {
    val valor = n.coerceIn(0, 5)
    return "★".repeat(valor) + "☆".repeat(5 - valor)
}
