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
fun ExplorarScreen(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    categories: List<Category>,
    categoriaSeleccionada: String?,
    onCategorySelect: (String?) -> Unit,
    obras: List<Obra>,
    favoritos: Set<Int>,
    onToggleFavorite: (Int) -> Unit,
    onOpenObra: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {

        Spacer(modifier = Modifier.height(12.dp))

        SectionTitle("Explora las obras")

        Text(
            text = "Descubre por título, autor o categoría",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            label = { Text("Buscar por obra o autor") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Filtro por categorías
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                CategoryBadge(
                    category = Category("✦", "Todas"),
                    selected = categoriaSeleccionada == null,
                    onClick = {
                        onCategorySelect(null)
                    }
                )
            }

            items(categories) { category ->
                val selected = categoriaSeleccionada == category.name

                CategoryBadge(
                    category = category,
                    selected = selected,
                    onClick = {
                        // Si ya estaba seleccionada, se quita el filtro
                        onCategorySelect(if (selected) null else category.name)
                    }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (obras.isEmpty()) {
                item {
                    Text(
                        text = "Ninguna obra responde a tu búsqueda",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            } else {
                items(obras) { obra ->
                    ObraCard(
                        obra = obra,
                        isFavorite = obra.id in favoritos,
                        onToggleFavorite = {
                            onToggleFavorite(obra.id)
                        },
                        onOpen = {
                            onOpenObra(obra.id)
                        }
                    )
                }
            }
        }
    }
}
