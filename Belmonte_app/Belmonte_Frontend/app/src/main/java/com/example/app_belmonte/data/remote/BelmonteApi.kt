package com.example.app_belmonte.data.remote

import com.example.app_belmonte.data.model.*
import retrofit2.http.*

interface BelmonteApi {
    @POST("api/auth/login") suspend fun login(@Body request: LoginRequest): LoginResponse
    @POST("api/auth/registro") suspend fun registro(@Body request: RegistroRequest): UsuarioDto
    @GET("api/usuarios") suspend fun usuarios(): List<UsuarioDto>
    @GET("api/usuarios/conductores") suspend fun conductores(): List<UsuarioDto>
    @GET("api/usuarios/{id}") suspend fun usuario(@Path("id") id: Long): UsuarioDto
    @PATCH("api/usuarios/{id}/rol") suspend fun cambiarRol(@Path("id") id: Long, @Body request: CambioRolRequest): UsuarioDto
    @GET("api/traslados") suspend fun traslados(@Query("fecha") fecha: String? = null, @Query("pendientes") pendientes: Boolean = false): List<SolicitudDto>
    @GET("api/viajes/hoy") suspend fun viajesHoy(): List<SolicitudDto>
    @GET("api/traslados/{id}") suspend fun detalle(@Path("id") id: Long): SolicitudDto
    @POST("api/traslados") suspend fun crear(@Body request: SolicitudRequest): SolicitudDto
    @PUT("api/traslados/{id}/asignacion") suspend fun asignar(@Path("id") id: Long, @Body request: AsignacionRequest): SolicitudDto
    @POST("api/traslados/{id}/iniciar") suspend fun iniciar(@Path("id") id: Long): SolicitudDto
    @POST("api/qr/validaciones") suspend fun validarQr(@Body request: ValidarQrRequest): ValidacionQrResponse
    @POST("api/traslados/{id}/finalizar") suspend fun finalizar(@Path("id") id: Long): SolicitudDto
    @GET("api/traslados/{id}/codigo-qr") suspend fun codigoQr(@Path("id") id: Long): CodigoQrResponse
    @GET("api/traslados/{id}/historial") suspend fun historial(@Path("id") id: Long): List<HistorialDto>
    @GET("api/traslados/{id}/asignaciones") suspend fun asignaciones(@Path("id") id: Long): List<AsignacionDto>
}
