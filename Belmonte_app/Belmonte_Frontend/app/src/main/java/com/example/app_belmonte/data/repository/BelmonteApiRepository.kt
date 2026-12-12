package com.example.app_belmonte.data.repository

import com.example.app_belmonte.data.model.*
import com.example.app_belmonte.data.remote.BelmonteApi
import com.example.app_belmonte.data.remote.RetrofitClient

/** Los ViewModels no conocen URLs, métodos HTTP ni el interceptor del JWT. */
class BelmonteApiRepository(private val api: BelmonteApi = RetrofitClient.api) {
    suspend fun login(correo: String, password: String) = api.login(LoginRequest(correo, password))
    suspend fun registro(nombre: String, correo: String, password: String) = api.registro(RegistroRequest(nombre, correo, password))
    suspend fun usuarios() = api.usuarios()
    suspend fun conductores() = api.conductores()
    suspend fun usuario(id: Long) = api.usuario(id)
    suspend fun cambiarRol(id: Long, rol: String) = api.cambiarRol(id, CambioRolRequest(rol))
    suspend fun traslados(fecha: String? = null, pendientes: Boolean = false) = api.traslados(fecha, pendientes)
    suspend fun viajesHoy() = api.viajesHoy()
    suspend fun crear(request: SolicitudRequest) = api.crear(request)
    suspend fun detalle(id: Long) = api.detalle(id)
    suspend fun asignar(solicitudId: Long, conductorId: Long) = api.asignar(solicitudId, AsignacionRequest(conductorId))
    suspend fun iniciar(id: Long) = api.iniciar(id)
    suspend fun validarQr(id: Long, codigo: String) = api.validarQr(ValidarQrRequest(id, codigo))
    suspend fun finalizar(id: Long) = api.finalizar(id)
    suspend fun codigoQr(id: Long) = api.codigoQr(id)
    suspend fun historial(id: Long) = api.historial(id)
    suspend fun asignaciones(id: Long) = api.asignaciones(id)
}
