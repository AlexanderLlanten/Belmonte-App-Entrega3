package com.example.app_belmonte.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.app_belmonte.database.AppDataBase
import com.example.app_belmonte.model.SolicitudTraslado
import com.example.app_belmonte.model.Usuario
import com.example.app_belmonte.repository.SolicitudRepository
import com.example.app_belmonte.repository.UsuarioRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class AdministradorViewModel(application: Application) : AndroidViewModel(application) {

    private val usuarioRepository: UsuarioRepository
    private val solicitudRepository: SolicitudRepository

    val solicitudes: Flow<List<SolicitudTraslado>>
    val conductores: Flow<List<Usuario>>
    val usuarios: Flow<List<Usuario>>

    var accesoValidado by mutableStateOf(false)
        private set
    var esAdministrador by mutableStateOf(false)
        private set
    var guardando by mutableStateOf(false)
        private set
    var cambiandoRol by mutableStateOf(false)
        private set

    init {
        val base = AppDataBase.getDatabase(application)
        usuarioRepository = UsuarioRepository(base.usuarioDao())
        solicitudRepository = SolicitudRepository(base.solicitudDao())
        solicitudes = solicitudRepository.solicitudesTodas()
        conductores = usuarioRepository.usuariosConductores()
        usuarios = usuarioRepository.usuarios
    }

    fun validarAdministrador(administradorId: Int) {
        accesoValidado = false
        esAdministrador = false
        viewModelScope.launch {
            try {
                val usuario = usuarioRepository.usuarioObtenerInfo(administradorId)
                esAdministrador = usuario?.rol == "ADMINISTRADOR"
            } catch (e: Exception) {
                esAdministrador = false
            }
            accesoValidado = true
        }
    }

    fun solicitudDetalle(solicitudId: Int): Flow<SolicitudTraslado?> {
        return solicitudRepository.solicitudDetalle(solicitudId)
    }

    fun historialPorSolicitud(solicitudId: Int) = solicitudRepository.historialPorSolicitud(solicitudId)
    fun asignacionesPorSolicitud(solicitudId: Int) = solicitudRepository.asignacionesPorSolicitud(solicitudId)
    fun validacionesPorSolicitud(solicitudId: Int) = solicitudRepository.validacionesPorSolicitud(solicitudId)

    fun asignarConductor(
        administradorId: Int,
        solicitudId: Int,
        conductorId: Int,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (!accesoValidado || !esAdministrador) {
            onError("No tienes acceso administrativo")
            return
        }
        if (conductorId <= 0) {
            onError("Selecciona un conductor")
            return
        }
        if (guardando) return

        guardando = true
        viewModelScope.launch {
            try {
                // Se comprueba otra vez el rol antes de guardar el cambio.
                val administrador = usuarioRepository.usuarioObtenerInfo(administradorId)
                if (administrador?.rol != "ADMINISTRADOR") {
                    onError("Usuario sin permisos administrativos")
                    return@launch
                }
                val conductor = usuarioRepository.usuarioObtenerInfo(conductorId)
                if (conductor?.rol != "CONDUCTOR") {
                    onError("El usuario seleccionado no es conductor")
                    return@launch
                }

                val modificadas = solicitudRepository.asignarConductor(
                    solicitudId = solicitudId,
                    conductorId = conductorId,
                    administradorId = administradorId
                )
                if (modificadas == 1) {
                    onSuccess()
                } else {
                    onError("Solo se pueden asignar viajes PENDIENTES o ASIGNADOS")
                }
            } catch (e: Exception) {
                onError("No se pudo guardar la asignación")
            } finally {
                guardando = false
            }
        }
    }


    fun cambiarRolUsuario(
        administradorId: Int,
        usuarioId: Int,
        nuevoRol: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (!accesoValidado || !esAdministrador) {
            onError("Acceso denegado")
            return
        }
        if (nuevoRol != "CONDUCTOR" && nuevoRol != "SOLICITANTE") {
            onError("Rol no permitido")
            return
        }
        if (usuarioId <= 0 || usuarioId == administradorId) {
            onError("No se puede cambiar este usuario")
            return
        }
        if (cambiandoRol) return

        cambiandoRol = true
        viewModelScope.launch {
            try {
                val admin = usuarioRepository.usuarioObtenerInfo(administradorId)
                val usuario = usuarioRepository.usuarioObtenerInfo(usuarioId)
                if (admin?.rol != "ADMINISTRADOR") {
                    onError("El usuario no es administrador")
                    return@launch
                }
                if (usuario == null || usuario.rol == "ADMINISTRADOR") {
                    onError("No se puede cambiar un administrador")
                    return@launch
                }
                if (usuario.rol == "CONDUCTOR" && nuevoRol == "SOLICITANTE") {
                    val activos = solicitudRepository.contarViajesActivos(usuarioId)
                    if (activos > 0) {
                        onError("El conductor tiene viajes activos")
                        return@launch
                    }
                }
                val filas = usuarioRepository.cambiarRol(usuarioId, nuevoRol)
                if (filas == 1) onSuccess()
                else onError("No se pudo actualizar el rol")
            } catch (e: Exception) {
                onError("Error al actualizar el rol")
            } finally {
                cambiandoRol = false
            }
        }
    }
}