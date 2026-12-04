package com.example.myapplication.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.R
import com.example.myapplication.model.*
import com.example.myapplication.data.local.*
import com.example.myapplication.ui.theme.MistText
import com.example.myapplication.ui.theme.SheikahGradient
import com.example.myapplication.ui.components.*
import com.example.myapplication.viewmodel.ComentarioViewModel
import com.example.myapplication.viewmodel.MetViewModel

@Composable
fun MiRutaScreen(
    obras: List<Obra>,
    favoritos: Set<Int>,
    reservas: List<ReservaEntity>,
    rutas: List<RutaEntity>,
    onCreate: (String, String, String) -> Unit,
    onUpdate: (Long, String, String, String) -> Unit,
    onArchive: (Long) -> Unit,
    onDelete: (Long) -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var modo by remember { mutableStateOf("Esencia") }
    var selectedIds by remember { mutableStateOf(favoritos) }
    var editingId by remember { mutableStateOf<Long?>(null) }
    var query by remember { mutableStateOf("") }
    var showArchived by remember { mutableStateOf(false) }

    val obrasDisponibles = obras.filter {
        query.isBlank() || it.titulo.contains(query, true) || it.autor.contains(query, true)
    }
    val rutasVisibles = rutas.filter { route ->
        (showArchived || route.estado == "ACTIVA") &&
                (query.isBlank() || route.nombre.contains(query, true) || route.modo.contains(query, true))
    }
    val activeRoutes = rutas.count { it.estado == "ACTIVA" }
    val archivedRoutes = rutas.count { it.estado == "ARCHIVADA" }
    val totalVisits = reservas.count { it.estado == "CONFIRMADA" }

    fun resetForm() {
        nombre = ""
        modo = "Esencia"
        selectedIds = favoritos
        editingId = null
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionTitle("Mi ruta")
            Text("Diseña, guarda y transforma tu propio recorrido por Musa.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Card(modifier = Modifier.weight(1f)) { Column(Modifier.padding(12.dp)) { Text("$activeRoutes", style = MaterialTheme.typography.headlineSmall); Text("activas") } }
                Card(modifier = Modifier.weight(1f)) { Column(Modifier.padding(12.dp)) { Text("$archivedRoutes", style = MaterialTheme.typography.headlineSmall); Text("archivadas") } }
                Card(modifier = Modifier.weight(1f)) { Column(Modifier.padding(12.dp)) { Text("$totalVisits", style = MaterialTheme.typography.headlineSmall); Text("visitas") } }
            }
        }
        item {
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(if (editingId == null) "Crear nueva ruta" else "Editar ruta", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(nombre, { nombre = it }, Modifier.fillMaxWidth(), label = { Text("Nombre de la ruta") }, singleLine = true)
                    Text("Estilo de recorrido", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("Esencia", "Contrastes", "Tiempo")) { option ->
                            OutlinedButton(onClick = { modo = option }) { Text(if (modo == option) "✓ $option" else option) }
                        }
                    }
                    Text("Obras asociadas: ${selectedIds.size}", style = MaterialTheme.typography.labelLarge)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        obrasDisponibles.forEach { obra ->
                            ArtworkSelectorCard(
                                obra = obra,
                                selected = obra.id in selectedIds,
                                onSelectedChange = { checked ->
                                    selectedIds = if (checked) selectedIds + obra.id else selectedIds - obra.id
                                }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                val ids = selectedIds.joinToString(",")
                                if (nombre.isNotBlank() && ids.isNotBlank()) {
                                    editingId?.let { onUpdate(it, nombre, modo, ids) } ?: onCreate(nombre, modo, ids)
                                    resetForm()
                                }
                            },
                            enabled = nombre.isNotBlank() && selectedIds.isNotEmpty()
                        ) { Text(if (editingId == null) "Guardar ruta" else "Guardar cambios") }
                        if (editingId != null) OutlinedButton(onClick = { resetForm() }) { Text("Cancelar") }
                    }
                }
            }
        }
        item {
            OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), label = { Text("Buscar rutas u obras") }, singleLine = true)
            OutlinedButton(onClick = { showArchived = !showArchived }) {
                Text(if (showArchived) "Ocultar archivadas" else "Mostrar historial")
            }
        }
        if (rutasVisibles.isEmpty()) {
            item { Text("Todavía no tienes rutas guardadas.") }
        } else {
            items(rutasVisibles) { route ->
                val routeWorks = route.obraIds.split(",").mapNotNull { id -> obras.find { it.id == id.toIntOrNull() } }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(route.nombre, style = MaterialTheme.typography.titleMedium)
                            Text(route.estado, color = MaterialTheme.colorScheme.secondary)
                        }
                        Text("${route.modo} · ${routeWorks.size} obras asociadas")
                        Text(routeWorks.joinToString(" · ") { it.titulo }, style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (route.estado == "ACTIVA") {
                                OutlinedButton(onClick = {
                                    editingId = route.id
                                    nombre = route.nombre
                                    modo = route.modo
                                    selectedIds = route.obraIds.split(",").mapNotNull { it.toIntOrNull() }.toSet()
                                }) { Text("Editar") }
                                OutlinedButton(onClick = { onArchive(route.id) }) { Text("Archivar") }
                            }
                            OutlinedButton(onClick = { onDelete(route.id) }) { Text("Eliminar") }
                        }
                    }
                }
            }
        }
    }
}
