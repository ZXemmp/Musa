package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.roundToInt

data class VisitaUi(
    val activa: Boolean = false,
    val pasos: Int = 0,
    val metros: Int = 0
)

// Contador de pasos de la visita. El sensor entrega un total acumulado desde el último
// reinicio del teléfono: el ViewModel guarda la lectura inicial y calcula la diferencia.
class VisitaViewModel : ViewModel() {

    private val _ui = MutableStateFlow(VisitaUi())
    val ui: StateFlow<VisitaUi> = _ui.asStateFlow()

    private var lecturaInicial: Float? = null

    fun iniciar() {
        lecturaInicial = null
        _ui.value = VisitaUi(activa = true)
    }

    fun finalizar() {
        _ui.value = _ui.value.copy(activa = false)
    }

    // Llamado por la View cada vez que el sensor reporta un nuevo total
    fun registrarLectura(acumulado: Float) {
        if (!_ui.value.activa) return
        val inicial = lecturaInicial ?: acumulado.also { lecturaInicial = it }
        val pasos = (acumulado - inicial).toInt().coerceAtLeast(0)
        _ui.value = _ui.value.copy(
            pasos = pasos,
            metros = (pasos * METROS_POR_PASO).roundToInt()
        )
    }

    companion object {
        // Longitud de paso promedio aproximada
        const val METROS_POR_PASO = 0.75f
    }
}
