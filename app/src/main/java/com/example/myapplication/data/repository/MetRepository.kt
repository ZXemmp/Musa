package com.example.myapplication.data.repository

import com.example.myapplication.data.remote.MetApiService
import com.example.myapplication.data.remote.MetObjetoDto
import com.example.myapplication.model.ObraMet
import kotlinx.coroutines.CancellationException

class MetRepository(
    private val api: MetApiService
) {
    // Devuelve hasta `limite` obras con imagen. Lista vacía si no hay coincidencias.
    suspend fun buscar(termino: String, limite: Int = 3): List<ObraMet> {
        val ids = api.buscar(termino = termino, hasImages = true).objectIDs.orEmpty().take(limite)
        return ids.mapNotNull { id ->
            try {
                api.getObjeto(id).toObraMet()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null // Un objeto que falla no tumba toda la búsqueda
            }
        }
    }

    private fun MetObjetoDto.toObraMet(): ObraMet? {
        val titulo = title?.takeIf { it.isNotBlank() } ?: return null
        return ObraMet(
            titulo = titulo,
            artista = artistDisplayName?.takeIf { it.isNotBlank() } ?: "Artista desconocido",
            fecha = objectDate.orEmpty(),
            medio = medium.orEmpty(),
            departamento = department.orEmpty(),
            url = objectURL.orEmpty()
        )
    }
}
