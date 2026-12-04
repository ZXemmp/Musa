package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.MuseumData
import com.example.myapplication.data.repository.MetRepository
import com.example.myapplication.model.Obra
import com.example.myapplication.model.ObraMet
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface MetEstado {
    data object Inactivo : MetEstado
    data object Cargando : MetEstado
    data object SinResultados : MetEstado
    data class Listo(val obras: List<ObraMet>) : MetEstado
    data class Error(val mensaje: String) : MetEstado
}

// Consulta la colección de The Met para la obra abierta en la ficha.
class MetViewModel(
    private val repository: MetRepository
) : ViewModel() {

    private val _estado = MutableStateFlow<MetEstado>(MetEstado.Inactivo)
    val estado: StateFlow<MetEstado> = _estado.asStateFlow()

    private var obraActualId: Int? = null
    private var terminoActual: String = ""
    private var job: Job? = null

    fun cargarObra(obra: Obra) {
        if (obraActualId == obra.id) return
        obraActualId = obra.id
        terminoActual = MuseumData.terminoMet(obra.id)
        buscar()
    }

    fun reintentar() {
        if (terminoActual.isNotBlank()) buscar()
    }

    private fun buscar() {
        job?.cancel()
        _estado.value = MetEstado.Cargando
        job = viewModelScope.launch {
            _estado.value = try {
                val resultados = repository.buscar(terminoActual)
                if (resultados.isEmpty()) MetEstado.SinResultados else MetEstado.Listo(resultados)
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                MetEstado.Error("The Met respondió con error ${e.code()}. Intenta más tarde.")
            } catch (e: IOException) {
                MetEstado.Error("Sin conexión con The Met. Revisa tu conexión a internet.")
            } catch (e: Exception) {
                MetEstado.Error("No pudimos leer la respuesta de The Met (${e.javaClass.simpleName}).")
            }
        }
    }
}

class MetViewModelFactory(
    private val repository: MetRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(MetViewModel::class.java))
        return MetViewModel(repository) as T
    }
}
