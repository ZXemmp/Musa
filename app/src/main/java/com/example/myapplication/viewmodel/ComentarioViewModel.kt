package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.ComentarioRepository
import com.example.myapplication.model.Comentario
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Patrón del profesor (RemoteTaskViewModel): estado de carga, guardado y error,
// setUsuario limpia operaciones al cambiar de usuario y se evitan envíos duplicados.
class ComentarioViewModel(
    private val repository: ComentarioRepository
) : ViewModel() {

    private var obraId: Int? = null
    private var usuarioId: Long? = null
    private var nombreUsuario: String = ""

    private var loadJob: Job? = null
    private var operationJob: Job? = null

    private val _comentarios = MutableStateFlow<List<Comentario>>(emptyList())
    val comentarios: StateFlow<List<Comentario>> = _comentarios.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _propietario = MutableStateFlow<String?>(null)
    val propietario: StateFlow<String?> = _propietario.asStateFlow()

    fun setUsuario(id: Long?, nombre: String) {
        if (usuarioId == id) return
        operationJob?.cancel()
        usuarioId = id
        nombreUsuario = nombre
        _propietario.value = id?.toString()
        _isSaving.value = false
        _errorMessage.value = null
    }

    fun cargarObra(id: Int) {
        if (obraId != id) {
            obraId = id
            _comentarios.value = emptyList()
        }
        cargarComentarios()
    }

    fun cargarComentarios() {
        val obra = obraId ?: return
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                _comentarios.value = repository.getComentarios(obra)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _errorMessage.value = "No fue posible cargar las opiniones. Revisa tu conexión e inténtalo de nuevo."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun publicar(texto: String, calificacion: Int, onDone: (Boolean) -> Unit) {
        val obra = obraId
        val usuario = usuarioId
        val textoLimpio = texto.trim()

        if (obra == null || usuario == null) {
            _errorMessage.value = "Inicia sesión para dejar una opinión."
            onDone(false)
            return
        }
        validar(textoLimpio, calificacion)?.let {
            _errorMessage.value = it
            onDone(false)
            return
        }
        if (_isSaving.value) return

        _isSaving.value = true
        _errorMessage.value = null
        operationJob = viewModelScope.launch {
            try {
                repository.crear(obra, usuario, nombreUsuario, textoLimpio, calificacion)
                onDone(true)
                refrescar(obra)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _errorMessage.value = "No fue posible guardar tu opinión. Intenta de nuevo."
                onDone(false)
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun editar(comentario: Comentario, texto: String, calificacion: Int, onDone: (Boolean) -> Unit) {
        val usuario = usuarioId
        val textoLimpio = texto.trim()

        if (usuario == null || comentario.userId != usuario.toString()) {
            _errorMessage.value = "Solo puedes editar tus propias opiniones."
            onDone(false)
            return
        }
        validar(textoLimpio, calificacion)?.let {
            _errorMessage.value = it
            onDone(false)
            return
        }
        if (_isSaving.value) return

        _isSaving.value = true
        _errorMessage.value = null
        operationJob = viewModelScope.launch {
            try {
                repository.actualizar(comentario, textoLimpio, calificacion)
                onDone(true)
                refrescar(comentario.obraId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _errorMessage.value = "No fue posible actualizar tu opinión. Intenta de nuevo."
                onDone(false)
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun eliminar(comentario: Comentario) {
        val usuario = usuarioId
        if (usuario == null || comentario.userId != usuario.toString()) {
            _errorMessage.value = "Solo puedes eliminar tus propias opiniones."
            return
        }
        if (_isSaving.value) return

        _isSaving.value = true
        _errorMessage.value = null
        operationJob = viewModelScope.launch {
            try {
                repository.eliminar(comentario)
                refrescar(comentario.obraId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _errorMessage.value = "No fue posible eliminar la opinión. Intenta de nuevo."
            } finally {
                _isSaving.value = false
            }
        }
    }

    private suspend fun refrescar(obra: Int) {
        try {
            val lista = repository.getComentarios(obra)
            if (obraId == obra) _comentarios.value = lista
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _errorMessage.value = "La operación se completó, pero no pudimos actualizar la lista."
        }
    }

    private fun validar(texto: String, calificacion: Int): String? = when {
        texto.length < 5 -> "Escribe una opinión de al menos 5 caracteres."
        texto.length > 280 -> "La opinión no puede superar los 280 caracteres."
        calificacion !in 1..5 -> "Elige una calificación entre 1 y 5 estrellas."
        else -> null
    }
}

class ComentarioViewModelFactory(
    private val repository: ComentarioRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(ComentarioViewModel::class.java))
        return ComentarioViewModel(repository) as T
    }
}
