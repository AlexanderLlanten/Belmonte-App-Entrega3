package com.example.app_belmonte.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.app_belmonte.database.AppDataBase
import com.example.app_belmonte.model.SolicitudTraslado
import com.example.app_belmonte.repository.SolicitudRepository
import com.example.app_belmonte.repository.UsuarioRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class ConductorViewModel(application: Application) : AndroidViewModel(application) {

    private val usuarioRepository: UsuarioRepository
    private val solicitudRepository: SolicitudRepository

    var accesoValidado by mutableStateOf(false)
        private set
    var esConductor by mutableStateOf(false)
        private set
    var guardando by mutableStateOf(false)
        private set

    init {
        val base = AppDataBase.getDatabase(application)
        usuarioRepository = UsuarioRepository(base.usuarioDao())
        solicitudRepository = SolicitudRepository(base.solicitudDao())
    }

    fun validarConductor(conductorId: Int) {
        accesoValidado = false
        esConductor = false
        viewModelScope.launch {
            try {
                val usuario = usuarioRepository.usuarioObtenerInfo(conductorId)
                esConductor = usuario?.rol == "CONDUCTOR"
            } catch (e: Exception) {
                esConductor = false
            } finally {
                accesoValidado = true
            }
        }
    }

    fun viajesPorConductor(conductorId: Int): Flow<List<SolicitudTraslado>> {
        return solicitudRepository.solicitudesPorConductor(conductorId)
    }

    fun viajeDetalle(solicitudId: Int): Flow<SolicitudTraslado?> {
        return solicitudRepository.solicitudDetalle(solicitudId)
    }

    fun iniciarTraslado(
        conductorId: Int,
        solicitudId: Int,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        actualizarEstado(conductorId, solicitudId, true, "", onSuccess, onError)
    }

    fun finalizarTraslado(
        conductorId: Int,
        solicitudId: Int,
        codigo: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        actualizarEstado(conductorId, solicitudId, false, codigo.trim(), onSuccess, onError)
    }

    private fun actualizarEstado(
        conductorId: Int,
        solicitudId: Int,
        iniciar: Boolean,
        codigo: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (!accesoValidado || !esConductor || conductorId <= 0) {
            onError("Acceso denegado al perfil Conductor")
            return
        }
        if (solicitudId <= 0) {
            onError("Viaje no válido")
            return
        }
        if (!iniciar && codigo.isBlank()) {
            onError("Ingresa el código del pasajero")
            return
        }
        if (guardando) {
            onError("Ya se está actualizando el viaje")
            return
        }

        guardando = true
        viewModelScope.launch {
            try {
                // Comprueba el rol nuevamente antes de actualizar la base de datos.
                val usuario = usuarioRepository.usuarioObtenerInfo(conductorId)
                if (usuario?.rol != "CONDUCTOR") {
                    onError("El usuario no tiene rol CONDUCTOR")
                    return@launch
                }

                val modificadas = if (iniciar) {
                    solicitudRepository.iniciarTraslado(solicitudId, conductorId)
                } else {
                    solicitudRepository.finalizarTraslado(solicitudId, conductorId, codigo)
                }

                if (modificadas == 1) {
                    onSuccess()
                } else {
                    onError("Estado no permitido, viaje no asignado o código incorrecto")
                }
            } catch (e: Exception) {
                onError("No se pudo actualizar el estado del traslado")
            } finally {
                guardando = false
            }
        }
    }
}