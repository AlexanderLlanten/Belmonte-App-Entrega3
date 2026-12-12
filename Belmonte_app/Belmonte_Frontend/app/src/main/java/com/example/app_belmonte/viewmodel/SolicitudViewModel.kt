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

class SolicitudViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: SolicitudRepository
    private val usuarioRepository: UsuarioRepository

    var accesoValidado by mutableStateOf(false)
        private set
    var esSolicitante by mutableStateOf(false)
        private set

    var pasajero by mutableStateOf("")
    var fecha by mutableStateOf("")
    var hora by mutableStateOf("")
    var origen by mutableStateOf("")
    var destino by mutableStateOf("")
    var numeroVuelo by mutableStateOf("")

    init {
        val solicitudDao = AppDataBase.getDatabase(application).solicitudDao()
        repository = SolicitudRepository(solicitudDao)
        usuarioRepository = UsuarioRepository(AppDataBase.getDatabase(application).usuarioDao())
    }

    fun validarSolicitante(usuarioId: Int) {
        accesoValidado = false
        esSolicitante = false
        viewModelScope.launch {
            try {
                esSolicitante = usuarioRepository.usuarioObtenerInfo(usuarioId)?.rol == "SOLICITANTE"
            } catch (e: Exception) {
                esSolicitante = false
            } finally {
                accesoValidado = true
            }
        }
    }

    fun solicitudesPorSolicitante(usuarioId: Int): Flow<List<SolicitudTraslado>> {
        return repository.solicitudesPorSolicitante(usuarioId)
    }

    fun registrarSolicitud(
        usuarioId: Int,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (usuarioId <= 0) {
            onError("No se identificó al solicitante")
            return
        }
        if (pasajero.isBlank() || fecha.isBlank() || hora.isBlank()
            || origen.isBlank() || destino.isBlank()
        ) {
            onError("Completa todos los campos obligatorios")
            return
        }
        // Validación básica de formato; no comprueba fechas del calendario.
        if (!Regex("\\d{4}-\\d{2}-\\d{2}").matches(fecha.trim())) {
            onError("Usa el formato AAAA-MM-DD para la fecha")
            return
        }
        if (!Regex("([01]\\d|2[0-3]):[0-5]\\d").matches(hora.trim())) {
            onError("Usa el formato HH:mm para la hora")
            return
        }

        val solicitud = SolicitudTraslado(
            solicitanteId = usuarioId,
            pasajero = pasajero.trim(),
            fecha = fecha.trim(),
            hora = hora.trim(),
            origen = origen.trim(),
            destino = destino.trim(),
            numeroVuelo = numeroVuelo.trim(),
            estado = "PENDIENTE"
        )

        viewModelScope.launch {
            try {
                val usuario = usuarioRepository.usuarioObtenerInfo(usuarioId)
                if (usuario?.rol != "SOLICITANTE") {
                    onError("Solo un SOLICITANTE puede registrar traslados")
                    return@launch
                }
                repository.solicitudAlmacenar(solicitud)
                onSuccess()
            } catch (e: Exception) {
                onError("No se pudo registrar la solicitud")
            }
        }
    }
}

