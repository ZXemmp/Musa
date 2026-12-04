package com.example.myapplication.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.MuseumData
import com.example.myapplication.data.local.FotoEntity
import com.example.myapplication.data.local.MuseoDatabase
import com.example.myapplication.data.local.ReservaEntity
import com.example.myapplication.data.local.UserEntity
import com.example.myapplication.data.repository.MuseoRepository
import com.example.myapplication.model.Horario
import com.example.myapplication.model.Obra
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

// Estado de la pantalla Reservar, calculado por el ViewModel (la View solo lo muestra)
data class ReservaUiState(
    val horarios: List<Horario> = emptyList(),
    val horarioSeleccionado: String? = null,
    val visitantes: Int = 1,
    val cuposDisponibles: Int = 0,
    val reservaActiva: ReservaEntity? = null
)

// ViewModel de datos del usuario: sesión, favoritos, reservas, rutas y fotos.
// Todo se filtra por el usuario activo.
class MuseoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MuseoRepository(MuseoDatabase.getInstance(application).museoDao())

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser

    private val _horarioSeleccionado = MutableStateFlow<String?>(null)
    private val _visitantes = MutableStateFlow(1)

    val favoriteIds: StateFlow<Set<Int>> = _currentUser.flatMapLatest { user ->
        user?.let { repository.favoriteIds(it.id).map { ids -> ids.toSet() } } ?: flowOf(emptySet())
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    val reservations: StateFlow<List<ReservaEntity>> = _currentUser.flatMapLatest { user ->
        user?.let { repository.reservations(it.id) } ?: flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val allReservations: StateFlow<List<ReservaEntity>> = repository.allReservations()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val routes = _currentUser.flatMapLatest { user ->
        user?.let { repository.routes(it.id) } ?: flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Obras favoritas del usuario activo (derivado en el ViewModel, no en la View)
    val obrasFavoritas: StateFlow<List<Obra>> = favoriteIds
        .map { ids -> MuseumData.obras.filter { it.id in ids } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Cupos globales: los cupos se descuentan entre todos los usuarios
    val reservaUi: StateFlow<ReservaUiState> = combine(
        allReservations, reservations, _horarioSeleccionado, _visitantes
    ) { globales, propias, hora, visitantes ->
        ReservaUiState(
            horarios = MuseumData.schedules.map { it.copy(cupos = cuposDisponibles(it.hora, globales)) },
            horarioSeleccionado = hora,
            visitantes = visitantes,
            cuposDisponibles = hora?.let { cuposDisponibles(it, globales) } ?: 0,
            reservaActiva = propias.firstOrNull { it.estado == "CONFIRMADA" }
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, ReservaUiState())

    // ---------- SESIÓN ----------

    fun login(username: String, password: String, onResult: (Boolean) -> Unit) = viewModelScope.launch {
        val user = repository.login(username.trim(), password)
        _currentUser.value = user
        onResult(user != null)
    }

    fun createUser(name: String, username: String, password: String, onResult: (Boolean) -> Unit) = viewModelScope.launch {
        if (name.isBlank() || username.isBlank() || password.isBlank() || repository.usernameExists(username.trim())) {
            onResult(false)
            return@launch
        }
        val id = repository.createUser(UserEntity(nombre = name.trim(), username = username.trim(), password = password))
        _currentUser.value = UserEntity(id = id, nombre = name.trim(), username = username.trim(), password = password)
        onResult(true)
    }

    fun continueAsGuest() = viewModelScope.launch {
        val username = "invitado_${System.currentTimeMillis()}"
        val id = repository.createUser(UserEntity(nombre = "Invitado", username = username, password = "", invitado = true))
        _currentUser.value = UserEntity(id = id, nombre = "Invitado", username = username, password = "", invitado = true)
    }

    fun logout() {
        _currentUser.value = null
        _horarioSeleccionado.value = null
        _visitantes.value = 1
    }

    // ---------- FAVORITOS ----------

    fun toggleFavorite(obraId: Int) = viewModelScope.launch {
        _currentUser.value?.let { repository.toggleFavorite(it.id, obraId, obraId in favoriteIds.value) }
    }

    // ---------- RESERVAS ----------

    fun seleccionarHorario(hora: String) {
        _horarioSeleccionado.value = hora
        val cupos = cuposDisponibles(hora, allReservations.value)
        if (_visitantes.value > cupos) _visitantes.value = cupos.coerceAtLeast(1)
    }

    fun aumentarVisitantes() {
        if (_visitantes.value < reservaUi.value.cuposDisponibles) _visitantes.value += 1
    }

    fun disminuirVisitantes() {
        if (_visitantes.value > 1) _visitantes.value -= 1
    }

    fun confirmarReserva(obraId: Int) = viewModelScope.launch {
        val estado = reservaUi.value
        val hora = estado.horarioSeleccionado ?: return@launch
        val puedeReservar = estado.reservaActiva == null &&
                estado.visitantes in 1..estado.cuposDisponibles
        if (!puedeReservar) return@launch
        _currentUser.value?.let { repository.addReservation(it.id, obraId, hora, estado.visitantes) }
    }

    fun cancelarReservaActiva() = viewModelScope.launch {
        val usuario = _currentUser.value ?: return@launch
        reservaUi.value.reservaActiva?.let { repository.cancelReservation(usuario.id, it.id) }
        _horarioSeleccionado.value = null
        _visitantes.value = 1
    }

    private fun cuposDisponibles(hora: String, reservasGlobales: List<ReservaEntity>): Int {
        val base = MuseumData.schedules.firstOrNull { it.hora == hora }?.cupos ?: 0
        val ocupados = reservasGlobales
            .filter { it.estado == "CONFIRMADA" && it.horario == hora }
            .sumOf { it.visitantes }
        return (base - ocupados).coerceAtLeast(0)
    }

    // ---------- RUTAS ----------

    fun addRoute(name: String, mode: String, workIds: String) = viewModelScope.launch {
        _currentUser.value?.let { if (name.isNotBlank() && workIds.isNotBlank()) repository.addRoute(it.id, name, mode, workIds) }
    }
    fun updateRoute(id: Long, name: String, mode: String, workIds: String) = viewModelScope.launch {
        _currentUser.value?.let { if (name.isNotBlank() && workIds.isNotBlank()) repository.updateRoute(it.id, id, name, mode, workIds) }
    }
    fun archiveRoute(id: Long) = viewModelScope.launch { _currentUser.value?.let { repository.archiveRoute(it.id, id) } }
    fun deleteRoute(id: Long) = viewModelScope.launch { _currentUser.value?.let { repository.deleteRoute(it.id, id) } }

    // ---------- FOTOS (cámara) ----------

    // Fotos de una obra del usuario activo. Al cambiar de usuario, cambia la lista.
    fun photosFor(obraId: Int): Flow<List<FotoEntity>> = _currentUser.flatMapLatest { user ->
        user?.let { repository.photos(it.id, obraId) } ?: flowOf(emptyList())
    }

    fun addPhoto(obraId: Int, ruta: String) = viewModelScope.launch {
        _currentUser.value?.let { repository.addPhoto(it.id, obraId, ruta) }
    }

    fun deletePhoto(foto: FotoEntity) = viewModelScope.launch {
        _currentUser.value?.let { usuario ->
            if (usuario.id == foto.userId) {
                repository.deletePhoto(usuario.id, foto.id)
                File(foto.rutaArchivo).delete()
            }
        }
    }
}
