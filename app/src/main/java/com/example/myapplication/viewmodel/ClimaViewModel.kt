package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.ClimaRepository
import com.example.myapplication.model.ClimaActual
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface ClimaEstado {
    data object Cargando : ClimaEstado
    data object SinDatos : ClimaEstado
    data class Listo(val clima: ClimaActual) : ClimaEstado
    data class Error(val mensaje: String) : ClimaEstado
}

class ClimaViewModel(
    private val repository: ClimaRepository
) : ViewModel() {

    private val _estado = MutableStateFlow<ClimaEstado>(ClimaEstado.Cargando)
    val estado: StateFlow<ClimaEstado> = _estado.asStateFlow()

    private var job: Job? = null

    init {
        cargar()
    }

    // También sirve como reintento desde la tarjeta de clima.
    fun cargar() {
        if (job?.isActive == true) return
        _estado.value = ClimaEstado.Cargando
        job = viewModelScope.launch {
            _estado.value = try {
                repository.getClimaActual()?.let { ClimaEstado.Listo(it) } ?: ClimaEstado.SinDatos
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ClimaEstado.Error("No pudimos consultar el clima. Revisa tu conexión a internet.")
            }
        }
    }
}

class ClimaViewModelFactory(
    private val repository: ClimaRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(ClimaViewModel::class.java))
        return ClimaViewModel(repository) as T
    }
}
