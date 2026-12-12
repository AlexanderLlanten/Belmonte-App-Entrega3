package com.example.app_belmonte.data.model

data class LoginRequest(val correo: String, val password: String)
data class RegistroRequest(val nombre: String, val correo: String, val password: String)
data class UsuarioDto(val id: Long, val nombre: String, val correo: String, val rol: String)
data class LoginResponse(val token: String, val tipo: String, val expiraEnSegundos: Long, val usuario: UsuarioDto)
data class CambioRolRequest(val rol: String)
data class SolicitudRequest(
    val pasajero: String,
    val fecha: String,
    val hora: String,
    val origen: String,
    val destino: String,
    val numeroVuelo: String?,
    val latitudOrigen: Double,
    val longitudOrigen: Double,
    val latitudDestino: Double,
    val longitudDestino: Double
)
data class SolicitudDto(
    val id: Long,
    val solicitanteId: Long,
    val pasajero: String,
    val fecha: String,
    val hora: String,
    val origen: String,
    val destino: String,
    val numeroVuelo: String?,
    val estado: String,
    val conductorId: Long?,
    val latitudOrigen: Double?,
    val longitudOrigen: Double?,
    val latitudDestino: Double?,
    val longitudDestino: Double?
)
data class AsignacionRequest(val conductorId: Long)
data class CodigoQrResponse(val solicitudId: Long, val codigo: String)
data class ValidarQrRequest(val solicitudId: Long, val codigo: String)
data class ValidacionQrResponse(val id: Long?, val solicitudId: Long?, val conductorId: Long?)
data class AsignacionDto(val id: Long, val conductorId: Long, val administradorId: Long?, val fechaAsignacion: String, val fechaFin: String?)
data class HistorialDto(val id: Long, val estadoAnterior: String?, val estadoNuevo: String, val usuarioId: Long?, val fechaCambio: String)
