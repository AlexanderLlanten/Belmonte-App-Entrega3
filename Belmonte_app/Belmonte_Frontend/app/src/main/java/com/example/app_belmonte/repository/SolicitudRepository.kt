package com.example.app_belmonte.repository

import com.example.app_belmonte.dao.SolicitudDao
import com.example.app_belmonte.model.AsignacionViaje
import com.example.app_belmonte.model.HistorialEstado
import com.example.app_belmonte.model.SolicitudTraslado
import com.example.app_belmonte.model.ValidacionQr
import kotlinx.coroutines.flow.Flow

class SolicitudRepository(private val solicitudDao: SolicitudDao) {
    suspend fun solicitudAlmacenar(solicitud: SolicitudTraslado) =
        solicitudDao.solicitudAlmacenar(solicitud)

    fun solicitudesPorSolicitante(solicitanteId: Int): Flow<List<SolicitudTraslado>> =
        solicitudDao.solicitudesPorSolicitante(solicitanteId)

    fun solicitudesTodas(): Flow<List<SolicitudTraslado>> = solicitudDao.solicitudesTodas()

    fun solicitudDetalle(solicitudId: Int): Flow<SolicitudTraslado?> =
        solicitudDao.solicitudDetalle(solicitudId)

    fun historialPorSolicitud(solicitudId: Int): Flow<List<HistorialEstado>> =
        solicitudDao.historialPorSolicitud(solicitudId)

    fun asignacionesPorSolicitud(solicitudId: Int): Flow<List<AsignacionViaje>> =
        solicitudDao.asignacionesPorSolicitud(solicitudId)

    fun validacionesPorSolicitud(solicitudId: Int): Flow<List<ValidacionQr>> =
        solicitudDao.validacionesPorSolicitud(solicitudId)

    suspend fun asignarConductor(solicitudId: Int, conductorId: Int, administradorId: Int): Int =
        solicitudDao.asignarConductor(solicitudId, conductorId, administradorId)

    fun solicitudesPorConductor(conductorId: Int): Flow<List<SolicitudTraslado>> =
        solicitudDao.solicitudesPorConductor(conductorId)

    suspend fun iniciarTraslado(solicitudId: Int, conductorId: Int): Int =
        solicitudDao.iniciarTraslado(solicitudId, conductorId)

    suspend fun contarViajesActivos(conductorId: Int): Int =
        solicitudDao.contarViajesActivos(conductorId)

    suspend fun finalizarTraslado(solicitudId: Int, conductorId: Int, codigo: String): Int =
        solicitudDao.finalizarTraslado(solicitudId, conductorId, codigo)
}