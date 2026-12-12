package com.example.app_belmonte.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import com.example.app_belmonte.model.AsignacionViaje
import com.example.app_belmonte.model.HistorialEstado
import com.example.app_belmonte.model.SolicitudTraslado
import com.example.app_belmonte.model.ValidacionQr
import kotlinx.coroutines.flow.Flow

@Dao
abstract class SolicitudDao {
    @Insert
    abstract suspend fun solicitudAlmacenarDirecto(solicitud: SolicitudTraslado): Long

    @Insert
    abstract suspend fun guardarAsignacion(asignacion: AsignacionViaje)

    @Insert
    abstract suspend fun guardarHistorial(historial: HistorialEstado)

    @Insert
    abstract suspend fun guardarValidacion(validacion: ValidacionQr)

    @Query("SELECT estado FROM solicitud_traslado WHERE id = :solicitudId LIMIT 1")
    abstract suspend fun estadoActual(solicitudId: Int): String?

    @Query("UPDATE asignacion_viaje SET fechaFin = :ahora WHERE solicitudId = :solicitudId AND fechaFin IS NULL")
    abstract suspend fun cerrarAsignacionActual(solicitudId: Int, ahora: Long)

    @Query("SELECT * FROM solicitud_traslado WHERE solicitanteId = :solicitanteId ORDER BY fecha DESC, hora DESC")
    abstract fun solicitudesPorSolicitante(solicitanteId: Int): Flow<List<SolicitudTraslado>>

    @Query("SELECT * FROM solicitud_traslado ORDER BY fecha DESC, hora DESC")
    abstract fun solicitudesTodas(): Flow<List<SolicitudTraslado>>

    @Query("SELECT * FROM solicitud_traslado WHERE id = :solicitudId LIMIT 1")
    abstract fun solicitudDetalle(solicitudId: Int): Flow<SolicitudTraslado?>

    @Query("SELECT * FROM historial_estado WHERE solicitudId = :solicitudId ORDER BY id DESC")
    abstract fun historialPorSolicitud(solicitudId: Int): Flow<List<HistorialEstado>>

    @Query("SELECT * FROM asignacion_viaje WHERE solicitudId = :solicitudId ORDER BY id DESC")
    abstract fun asignacionesPorSolicitud(solicitudId: Int): Flow<List<AsignacionViaje>>

    @Query("SELECT * FROM validacion_qr WHERE solicitudId = :solicitudId ORDER BY id DESC")
    abstract fun validacionesPorSolicitud(solicitudId: Int): Flow<List<ValidacionQr>>

    @Query("""
        UPDATE solicitud_traslado
        SET conductorId = :conductorId, estado = 'ASIGNADO'
        WHERE id = :solicitudId
          AND estado IN ('PENDIENTE', 'ASIGNADO')
          AND (conductorId IS NULL OR conductorId != :conductorId OR estado = 'PENDIENTE')
          AND EXISTS (SELECT 1 FROM usuario WHERE id = :conductorId AND rol = 'CONDUCTOR')
    """)
    abstract suspend fun actualizarAsignacion(solicitudId: Int, conductorId: Int): Int

    @Query("SELECT * FROM solicitud_traslado WHERE conductorId = :conductorId ORDER BY fecha DESC, hora DESC")
    abstract fun solicitudesPorConductor(conductorId: Int): Flow<List<SolicitudTraslado>>

    @Query("""
        UPDATE solicitud_traslado SET estado = 'EN_CURSO'
        WHERE id = :solicitudId AND conductorId = :conductorId AND estado = 'ASIGNADO'
    """)
    abstract suspend fun actualizarInicio(solicitudId: Int, conductorId: Int): Int

    @Query("""
        SELECT COUNT(*) FROM solicitud_traslado
        WHERE conductorId = :conductorId AND estado IN ('ASIGNADO', 'EN_CURSO')
    """)
    abstract suspend fun contarViajesActivos(conductorId: Int): Int

    @Query("""
        UPDATE solicitud_traslado SET estado = 'FINALIZADO'
        WHERE id = :solicitudId AND conductorId = :conductorId AND estado = 'EN_CURSO'
          AND :codigo = ('BEL-' || id || '-' || solicitanteId)
    """)
    abstract suspend fun actualizarFinalizacion(solicitudId: Int, conductorId: Int, codigo: String): Int

    // Las acciones y su auditoría se guardan juntas: si una inserción falla, se revierte todo.
    @Transaction
    open suspend fun solicitudAlmacenar(solicitud: SolicitudTraslado) {
        val nuevoId = solicitudAlmacenarDirecto(solicitud).toInt()
        guardarHistorial(HistorialEstado(
            solicitudId = nuevoId,
            estadoNuevo = "PENDIENTE",
            usuarioId = solicitud.solicitanteId,
            fechaCambio = System.currentTimeMillis()
        ))
    }

    @Transaction
    open suspend fun asignarConductor(solicitudId: Int, conductorId: Int, administradorId: Int): Int {
        val estadoAnterior = estadoActual(solicitudId) ?: return 0
        val filas = actualizarAsignacion(solicitudId, conductorId)
        if (filas == 1) {
            val ahora = System.currentTimeMillis()
            cerrarAsignacionActual(solicitudId, ahora)
            guardarAsignacion(AsignacionViaje(
                solicitudId = solicitudId,
                conductorId = conductorId,
                administradorId = administradorId,
                fechaAsignacion = ahora
            ))
            if (estadoAnterior != "ASIGNADO") {
                guardarHistorial(HistorialEstado(
                    solicitudId = solicitudId,
                    estadoAnterior = estadoAnterior,
                    estadoNuevo = "ASIGNADO",
                    usuarioId = administradorId,
                    fechaCambio = ahora
                ))
            }
        }
        return filas
    }

    @Transaction
    open suspend fun iniciarTraslado(solicitudId: Int, conductorId: Int): Int {
        val filas = actualizarInicio(solicitudId, conductorId)
        if (filas == 1) {
            guardarHistorial(HistorialEstado(
                solicitudId = solicitudId,
                estadoAnterior = "ASIGNADO",
                estadoNuevo = "EN_CURSO",
                usuarioId = conductorId,
                fechaCambio = System.currentTimeMillis()
            ))
        }
        return filas
    }

    @Transaction
    open suspend fun finalizarTraslado(solicitudId: Int, conductorId: Int, codigo: String): Int {
        val filas = actualizarFinalizacion(solicitudId, conductorId, codigo)
        if (filas == 1) {
            val ahora = System.currentTimeMillis()
            guardarValidacion(ValidacionQr(
                solicitudId = solicitudId, conductorId = conductorId,
                codigo = codigo, fechaValidacion = ahora
            ))
            guardarHistorial(HistorialEstado(
                solicitudId = solicitudId,
                estadoAnterior = "EN_CURSO",
                estadoNuevo = "FINALIZADO",
                usuarioId = conductorId,
                fechaCambio = ahora
            ))
        }
        return filas
    }
}