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
fun DetalleObraScreen(
    obra: Obra?,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onBack: () -> Unit,
    onReservar: () -> Unit,
    comentariosViewModel: ComentarioViewModel,
    metViewModel: MetViewModel,
    fotos: List<FotoEntity>,
    onAddPhoto: (String) -> Unit,
    onDeletePhoto: (FotoEntity) -> Unit
) {
    if (obra == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text("No se encontró la obra")
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(onClick = onBack) {
                Text("← Volver")
            }
        }
    } else {
        val shape = RoundedCornerShape(16.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(onClick = onBack) {
                    Text("← Volver")
                }

                FavoriteButton(
                    isFavorite = isFavorite,
                    onToggle = onToggleFavorite
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Fotografía de la obra
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.secondary,
                        shape
                    )
                    .padding(8.dp)
            ) {
                Image(
                    painter = painterResource(id = obra.imagen),
                    contentDescription = obra.titulo,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = obra.titulo,
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Ficha técnica
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    InfoRow(label = "Autor", value = obra.autor)
                    InfoRow(label = "Época", value = obra.epoca)
                    InfoRow(label = "Técnica", value = obra.tecnica)
                    InfoRow(label = "Categoría", value = obra.categoria)
                    InfoRow(label = "Ubicación", value = obra.sala)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            SectionTitle("Contexto histórico")

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = obra.contexto,
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Curiosidad
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "✦ ¿Sabías que...?",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = obra.curiosidad,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onReservar,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Reservar mi visita")
            }

            Spacer(modifier = Modifier.height(24.dp))

            MetCard(obra = obra, met = metViewModel)

            Spacer(modifier = Modifier.height(24.dp))

            FotosObraSection(
                obraId = obra.id,
                fotos = fotos,
                onAddPhoto = onAddPhoto,
                onDeletePhoto = onDeletePhoto
            )

            Spacer(modifier = Modifier.height(24.dp))

            ComentariosSection(obraId = obra.id, viewModel = comentariosViewModel)

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// =====================================================
//  COMPONENTES REUTILIZABLES
// =====================================================
