package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.model.Category
import com.example.myapplication.model.Obra
import com.example.myapplication.ui.components.CategoryBadge
import com.example.myapplication.ui.components.CuriosidadCard
import com.example.myapplication.ui.components.FeaturedCard
import com.example.myapplication.ui.components.HeroBanner
import com.example.myapplication.ui.components.OrnamentDivider
import com.example.myapplication.ui.components.ReservaBanner
import com.example.myapplication.ui.components.SectionTitle
import com.example.myapplication.ui.components.VisitaCard
import com.example.myapplication.viewmodel.VisitaUi

@Composable
fun HomeScreen(
    categories: List<Category>,
    obras: List<Obra>,
    obraDelDia: Obra,
    horarioReservado: String?,
    visitantes: Int,
    visita: VisitaUi,
    onIniciarVisita: () -> Unit,
    onFinalizarVisita: () -> Unit,
    onLecturaPasos: (Float) -> Unit,
    onExplore: () -> Unit,
    onCategoryClick: (String) -> Unit,
    onOpenObra: (Int) -> Unit,
    onViewBooking: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        HeroBanner(onExplore = onExplore)

        if (horarioReservado != null) {
            Spacer(modifier = Modifier.height(16.dp))
            ReservaBanner(hora = horarioReservado, visitantes = visitantes, onClick = onViewBooking)
        }

        Spacer(modifier = Modifier.height(16.dp))

        VisitaCard(
            visita = visita,
            onIniciar = onIniciarVisita,
            onFinalizar = onFinalizarVisita,
            onLectura = onLecturaPasos
        )

        Spacer(modifier = Modifier.height(24.dp))

        SectionTitle("Curiosidad del día")
        Spacer(modifier = Modifier.height(10.dp))
        CuriosidadCard(obra = obraDelDia, onOpen = { onOpenObra(obraDelDia.id) })

        Spacer(modifier = Modifier.height(24.dp))

        SectionTitle("Descubre por categoría")
        Spacer(modifier = Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories) { category ->
                CategoryBadge(category = category, onClick = { onCategoryClick(category.name) })
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        OrnamentDivider()
        Spacer(modifier = Modifier.height(16.dp))

        SectionTitle("Obras para descubrir")
        Spacer(modifier = Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(obras) { obra ->
                FeaturedCard(obra = obra, onClick = { onOpenObra(obra.id) })
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
