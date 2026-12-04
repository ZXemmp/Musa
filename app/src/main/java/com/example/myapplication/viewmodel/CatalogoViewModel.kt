package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.MuseumData
import com.example.myapplication.model.Obra
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

// Estado del catálogo: búsqueda, filtro por categoría, obra seleccionada y obra del día.
class CatalogoViewModel : ViewModel() {

    val obras: List<Obra> = MuseumData.obras

    // Se elige una vez por sesión de la pantalla
    val obraDelDia: Obra = obras.random()

    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    private val _categoria = MutableStateFlow<String?>(null)
    val categoria: StateFlow<String?> = _categoria.asStateFlow()

    val obrasFiltradas: StateFlow<List<Obra>> = combine(_busqueda, _categoria) { texto, categoria ->
        obras.filter { obra ->
            val coincideBusqueda = obra.titulo.contains(texto, ignoreCase = true) ||
                    obra.autor.contains(texto, ignoreCase = true)
            val coincideCategoria = categoria == null || obra.categoria == categoria
            coincideBusqueda && coincideCategoria
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, obras)

    private val _obraSeleccionadaId = MutableStateFlow<Int?>(null)

    val obraSeleccionada: StateFlow<Obra?> = _obraSeleccionadaId
        .map { id -> obras.firstOrNull { it.id == id } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun onBusquedaChange(texto: String) {
        _busqueda.value = texto
    }

    fun seleccionarCategoria(nombre: String?) {
        _categoria.value = nombre
    }

    fun abrirObra(id: Int) {
        _obraSeleccionadaId.value = id
    }
}
