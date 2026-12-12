package com.example.app_belmonte.dao

import androidx.room3.EntityInsertAdapter
import androidx.room3.RoomDatabase
import androidx.room3.coroutines.createFlow
import androidx.room3.util.getColumnIndexOrThrow
import androidx.room3.util.getTotalChangedRows
import androidx.room3.util.performInTransactionSuspending
import androidx.room3.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.example.app_belmonte.model.AsignacionViaje
import com.example.app_belmonte.model.HistorialEstado
import com.example.app_belmonte.model.SolicitudTraslado
import com.example.app_belmonte.model.ValidacionQr
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room3.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL", "MemberExtensionConflict"])
internal class SolicitudDao_Impl(
  __db: RoomDatabase,
) : SolicitudDao() {
  private val __db: RoomDatabase

  private val __insertAdapterOfSolicitudTraslado: EntityInsertAdapter<SolicitudTraslado>

  private val __insertAdapterOfAsignacionViaje: EntityInsertAdapter<AsignacionViaje>

  private val __insertAdapterOfHistorialEstado: EntityInsertAdapter<HistorialEstado>

  private val __insertAdapterOfValidacionQr: EntityInsertAdapter<ValidacionQr>
  init {
    this.__db = __db
    this.__insertAdapterOfSolicitudTraslado = object : EntityInsertAdapter<SolicitudTraslado>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `solicitud_traslado` (`id`,`solicitanteId`,`pasajero`,`fecha`,`hora`,`origen`,`destino`,`numeroVuelo`,`estado`,`conductorId`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: SolicitudTraslado) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindLong(2, entity.solicitanteId.toLong())
        statement.bindText(3, entity.pasajero)
        statement.bindText(4, entity.fecha)
        statement.bindText(5, entity.hora)
        statement.bindText(6, entity.origen)
        statement.bindText(7, entity.destino)
        statement.bindText(8, entity.numeroVuelo)
        statement.bindText(9, entity.estado)
        val _tmpConductorId: Int? = entity.conductorId
        if (_tmpConductorId == null) {
          statement.bindNull(10)
        } else {
          statement.bindLong(10, _tmpConductorId.toLong())
        }
      }
    }
    this.__insertAdapterOfAsignacionViaje = object : EntityInsertAdapter<AsignacionViaje>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `asignacion_viaje` (`id`,`solicitudId`,`conductorId`,`administradorId`,`fechaAsignacion`,`fechaFin`) VALUES (nullif(?, 0),?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: AsignacionViaje) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindLong(2, entity.solicitudId.toLong())
        statement.bindLong(3, entity.conductorId.toLong())
        val _tmpAdministradorId: Int? = entity.administradorId
        if (_tmpAdministradorId == null) {
          statement.bindNull(4)
        } else {
          statement.bindLong(4, _tmpAdministradorId.toLong())
        }
        statement.bindLong(5, entity.fechaAsignacion)
        val _tmpFechaFin: Long? = entity.fechaFin
        if (_tmpFechaFin == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmpFechaFin)
        }
      }
    }
    this.__insertAdapterOfHistorialEstado = object : EntityInsertAdapter<HistorialEstado>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `historial_estado` (`id`,`solicitudId`,`estadoAnterior`,`estadoNuevo`,`usuarioId`,`fechaCambio`) VALUES (nullif(?, 0),?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: HistorialEstado) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindLong(2, entity.solicitudId.toLong())
        val _tmpEstadoAnterior: String? = entity.estadoAnterior
        if (_tmpEstadoAnterior == null) {
          statement.bindNull(3)
        } else {
          statement.bindText(3, _tmpEstadoAnterior)
        }
        statement.bindText(4, entity.estadoNuevo)
        val _tmpUsuarioId: Int? = entity.usuarioId
        if (_tmpUsuarioId == null) {
          statement.bindNull(5)
        } else {
          statement.bindLong(5, _tmpUsuarioId.toLong())
        }
        statement.bindLong(6, entity.fechaCambio)
      }
    }
    this.__insertAdapterOfValidacionQr = object : EntityInsertAdapter<ValidacionQr>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `validacion_qr` (`id`,`solicitudId`,`conductorId`,`codigo`,`fechaValidacion`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: ValidacionQr) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindLong(2, entity.solicitudId.toLong())
        statement.bindLong(3, entity.conductorId.toLong())
        statement.bindText(4, entity.codigo)
        statement.bindLong(5, entity.fechaValidacion)
      }
    }
  }

  public override suspend fun solicitudAlmacenarDirecto(solicitud: SolicitudTraslado): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfSolicitudTraslado.insertAndReturnId(_connection, solicitud)
    _result
  }

  public override suspend fun guardarAsignacion(asignacion: AsignacionViaje): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfAsignacionViaje.insert(_connection, asignacion)
  }

  public override suspend fun guardarHistorial(historial: HistorialEstado): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfHistorialEstado.insert(_connection, historial)
  }

  public override suspend fun guardarValidacion(validacion: ValidacionQr): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfValidacionQr.insert(_connection, validacion)
  }

  public override suspend fun solicitudAlmacenar(solicitud: SolicitudTraslado): Unit = performInTransactionSuspending(__db) {
    super@SolicitudDao_Impl.solicitudAlmacenar(solicitud)
  }

  public override suspend fun asignarConductor(
    solicitudId: Int,
    conductorId: Int,
    administradorId: Int,
  ): Int = performInTransactionSuspending(__db) {
    super@SolicitudDao_Impl.asignarConductor(solicitudId, conductorId, administradorId)
  }

  public override suspend fun iniciarTraslado(solicitudId: Int, conductorId: Int): Int = performInTransactionSuspending(__db) {
    super@SolicitudDao_Impl.iniciarTraslado(solicitudId, conductorId)
  }

  public override suspend fun finalizarTraslado(
    solicitudId: Int,
    conductorId: Int,
    codigo: String,
  ): Int = performInTransactionSuspending(__db) {
    super@SolicitudDao_Impl.finalizarTraslado(solicitudId, conductorId, codigo)
  }

  public override suspend fun estadoActual(solicitudId: Int): String? {
    val _sql: String = "SELECT estado FROM solicitud_traslado WHERE id = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, solicitudId.toLong())
        val _result: String?
        if (_stmt.step()) {
          if (_stmt.isNull(0)) {
            _result = null
          } else {
            _result = _stmt.getText(0)
          }
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun solicitudesPorSolicitante(solicitanteId: Int): Flow<List<SolicitudTraslado>> {
    val _sql: String = "SELECT * FROM solicitud_traslado WHERE solicitanteId = ? ORDER BY fecha DESC, hora DESC"
    return createFlow(__db, false, arrayOf("solicitud_traslado")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, solicitanteId.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSolicitanteId: Int = getColumnIndexOrThrow(_stmt, "solicitanteId")
        val _columnIndexOfPasajero: Int = getColumnIndexOrThrow(_stmt, "pasajero")
        val _columnIndexOfFecha: Int = getColumnIndexOrThrow(_stmt, "fecha")
        val _columnIndexOfHora: Int = getColumnIndexOrThrow(_stmt, "hora")
        val _columnIndexOfOrigen: Int = getColumnIndexOrThrow(_stmt, "origen")
        val _columnIndexOfDestino: Int = getColumnIndexOrThrow(_stmt, "destino")
        val _columnIndexOfNumeroVuelo: Int = getColumnIndexOrThrow(_stmt, "numeroVuelo")
        val _columnIndexOfEstado: Int = getColumnIndexOrThrow(_stmt, "estado")
        val _columnIndexOfConductorId: Int = getColumnIndexOrThrow(_stmt, "conductorId")
        val _result: MutableList<SolicitudTraslado> = mutableListOf()
        while (_stmt.step()) {
          val _item: SolicitudTraslado
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpSolicitanteId: Int
          _tmpSolicitanteId = _stmt.getLong(_columnIndexOfSolicitanteId).toInt()
          val _tmpPasajero: String
          _tmpPasajero = _stmt.getText(_columnIndexOfPasajero)
          val _tmpFecha: String
          _tmpFecha = _stmt.getText(_columnIndexOfFecha)
          val _tmpHora: String
          _tmpHora = _stmt.getText(_columnIndexOfHora)
          val _tmpOrigen: String
          _tmpOrigen = _stmt.getText(_columnIndexOfOrigen)
          val _tmpDestino: String
          _tmpDestino = _stmt.getText(_columnIndexOfDestino)
          val _tmpNumeroVuelo: String
          _tmpNumeroVuelo = _stmt.getText(_columnIndexOfNumeroVuelo)
          val _tmpEstado: String
          _tmpEstado = _stmt.getText(_columnIndexOfEstado)
          val _tmpConductorId: Int?
          if (_stmt.isNull(_columnIndexOfConductorId)) {
            _tmpConductorId = null
          } else {
            _tmpConductorId = _stmt.getLong(_columnIndexOfConductorId).toInt()
          }
          _item = SolicitudTraslado(_tmpId,_tmpSolicitanteId,_tmpPasajero,_tmpFecha,_tmpHora,_tmpOrigen,_tmpDestino,_tmpNumeroVuelo,_tmpEstado,_tmpConductorId)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun solicitudesTodas(): Flow<List<SolicitudTraslado>> {
    val _sql: String = "SELECT * FROM solicitud_traslado ORDER BY fecha DESC, hora DESC"
    return createFlow(__db, false, arrayOf("solicitud_traslado")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSolicitanteId: Int = getColumnIndexOrThrow(_stmt, "solicitanteId")
        val _columnIndexOfPasajero: Int = getColumnIndexOrThrow(_stmt, "pasajero")
        val _columnIndexOfFecha: Int = getColumnIndexOrThrow(_stmt, "fecha")
        val _columnIndexOfHora: Int = getColumnIndexOrThrow(_stmt, "hora")
        val _columnIndexOfOrigen: Int = getColumnIndexOrThrow(_stmt, "origen")
        val _columnIndexOfDestino: Int = getColumnIndexOrThrow(_stmt, "destino")
        val _columnIndexOfNumeroVuelo: Int = getColumnIndexOrThrow(_stmt, "numeroVuelo")
        val _columnIndexOfEstado: Int = getColumnIndexOrThrow(_stmt, "estado")
        val _columnIndexOfConductorId: Int = getColumnIndexOrThrow(_stmt, "conductorId")
        val _result: MutableList<SolicitudTraslado> = mutableListOf()
        while (_stmt.step()) {
          val _item: SolicitudTraslado
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpSolicitanteId: Int
          _tmpSolicitanteId = _stmt.getLong(_columnIndexOfSolicitanteId).toInt()
          val _tmpPasajero: String
          _tmpPasajero = _stmt.getText(_columnIndexOfPasajero)
          val _tmpFecha: String
          _tmpFecha = _stmt.getText(_columnIndexOfFecha)
          val _tmpHora: String
          _tmpHora = _stmt.getText(_columnIndexOfHora)
          val _tmpOrigen: String
          _tmpOrigen = _stmt.getText(_columnIndexOfOrigen)
          val _tmpDestino: String
          _tmpDestino = _stmt.getText(_columnIndexOfDestino)
          val _tmpNumeroVuelo: String
          _tmpNumeroVuelo = _stmt.getText(_columnIndexOfNumeroVuelo)
          val _tmpEstado: String
          _tmpEstado = _stmt.getText(_columnIndexOfEstado)
          val _tmpConductorId: Int?
          if (_stmt.isNull(_columnIndexOfConductorId)) {
            _tmpConductorId = null
          } else {
            _tmpConductorId = _stmt.getLong(_columnIndexOfConductorId).toInt()
          }
          _item = SolicitudTraslado(_tmpId,_tmpSolicitanteId,_tmpPasajero,_tmpFecha,_tmpHora,_tmpOrigen,_tmpDestino,_tmpNumeroVuelo,_tmpEstado,_tmpConductorId)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun solicitudDetalle(solicitudId: Int): Flow<SolicitudTraslado?> {
    val _sql: String = "SELECT * FROM solicitud_traslado WHERE id = ? LIMIT 1"
    return createFlow(__db, false, arrayOf("solicitud_traslado")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, solicitudId.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSolicitanteId: Int = getColumnIndexOrThrow(_stmt, "solicitanteId")
        val _columnIndexOfPasajero: Int = getColumnIndexOrThrow(_stmt, "pasajero")
        val _columnIndexOfFecha: Int = getColumnIndexOrThrow(_stmt, "fecha")
        val _columnIndexOfHora: Int = getColumnIndexOrThrow(_stmt, "hora")
        val _columnIndexOfOrigen: Int = getColumnIndexOrThrow(_stmt, "origen")
        val _columnIndexOfDestino: Int = getColumnIndexOrThrow(_stmt, "destino")
        val _columnIndexOfNumeroVuelo: Int = getColumnIndexOrThrow(_stmt, "numeroVuelo")
        val _columnIndexOfEstado: Int = getColumnIndexOrThrow(_stmt, "estado")
        val _columnIndexOfConductorId: Int = getColumnIndexOrThrow(_stmt, "conductorId")
        val _result: SolicitudTraslado?
        if (_stmt.step()) {
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpSolicitanteId: Int
          _tmpSolicitanteId = _stmt.getLong(_columnIndexOfSolicitanteId).toInt()
          val _tmpPasajero: String
          _tmpPasajero = _stmt.getText(_columnIndexOfPasajero)
          val _tmpFecha: String
          _tmpFecha = _stmt.getText(_columnIndexOfFecha)
          val _tmpHora: String
          _tmpHora = _stmt.getText(_columnIndexOfHora)
          val _tmpOrigen: String
          _tmpOrigen = _stmt.getText(_columnIndexOfOrigen)
          val _tmpDestino: String
          _tmpDestino = _stmt.getText(_columnIndexOfDestino)
          val _tmpNumeroVuelo: String
          _tmpNumeroVuelo = _stmt.getText(_columnIndexOfNumeroVuelo)
          val _tmpEstado: String
          _tmpEstado = _stmt.getText(_columnIndexOfEstado)
          val _tmpConductorId: Int?
          if (_stmt.isNull(_columnIndexOfConductorId)) {
            _tmpConductorId = null
          } else {
            _tmpConductorId = _stmt.getLong(_columnIndexOfConductorId).toInt()
          }
          _result = SolicitudTraslado(_tmpId,_tmpSolicitanteId,_tmpPasajero,_tmpFecha,_tmpHora,_tmpOrigen,_tmpDestino,_tmpNumeroVuelo,_tmpEstado,_tmpConductorId)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun historialPorSolicitud(solicitudId: Int): Flow<List<HistorialEstado>> {
    val _sql: String = "SELECT * FROM historial_estado WHERE solicitudId = ? ORDER BY id DESC"
    return createFlow(__db, false, arrayOf("historial_estado")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, solicitudId.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSolicitudId: Int = getColumnIndexOrThrow(_stmt, "solicitudId")
        val _columnIndexOfEstadoAnterior: Int = getColumnIndexOrThrow(_stmt, "estadoAnterior")
        val _columnIndexOfEstadoNuevo: Int = getColumnIndexOrThrow(_stmt, "estadoNuevo")
        val _columnIndexOfUsuarioId: Int = getColumnIndexOrThrow(_stmt, "usuarioId")
        val _columnIndexOfFechaCambio: Int = getColumnIndexOrThrow(_stmt, "fechaCambio")
        val _result: MutableList<HistorialEstado> = mutableListOf()
        while (_stmt.step()) {
          val _item: HistorialEstado
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpSolicitudId: Int
          _tmpSolicitudId = _stmt.getLong(_columnIndexOfSolicitudId).toInt()
          val _tmpEstadoAnterior: String?
          if (_stmt.isNull(_columnIndexOfEstadoAnterior)) {
            _tmpEstadoAnterior = null
          } else {
            _tmpEstadoAnterior = _stmt.getText(_columnIndexOfEstadoAnterior)
          }
          val _tmpEstadoNuevo: String
          _tmpEstadoNuevo = _stmt.getText(_columnIndexOfEstadoNuevo)
          val _tmpUsuarioId: Int?
          if (_stmt.isNull(_columnIndexOfUsuarioId)) {
            _tmpUsuarioId = null
          } else {
            _tmpUsuarioId = _stmt.getLong(_columnIndexOfUsuarioId).toInt()
          }
          val _tmpFechaCambio: Long
          _tmpFechaCambio = _stmt.getLong(_columnIndexOfFechaCambio)
          _item = HistorialEstado(_tmpId,_tmpSolicitudId,_tmpEstadoAnterior,_tmpEstadoNuevo,_tmpUsuarioId,_tmpFechaCambio)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun asignacionesPorSolicitud(solicitudId: Int): Flow<List<AsignacionViaje>> {
    val _sql: String = "SELECT * FROM asignacion_viaje WHERE solicitudId = ? ORDER BY id DESC"
    return createFlow(__db, false, arrayOf("asignacion_viaje")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, solicitudId.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSolicitudId: Int = getColumnIndexOrThrow(_stmt, "solicitudId")
        val _columnIndexOfConductorId: Int = getColumnIndexOrThrow(_stmt, "conductorId")
        val _columnIndexOfAdministradorId: Int = getColumnIndexOrThrow(_stmt, "administradorId")
        val _columnIndexOfFechaAsignacion: Int = getColumnIndexOrThrow(_stmt, "fechaAsignacion")
        val _columnIndexOfFechaFin: Int = getColumnIndexOrThrow(_stmt, "fechaFin")
        val _result: MutableList<AsignacionViaje> = mutableListOf()
        while (_stmt.step()) {
          val _item: AsignacionViaje
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpSolicitudId: Int
          _tmpSolicitudId = _stmt.getLong(_columnIndexOfSolicitudId).toInt()
          val _tmpConductorId: Int
          _tmpConductorId = _stmt.getLong(_columnIndexOfConductorId).toInt()
          val _tmpAdministradorId: Int?
          if (_stmt.isNull(_columnIndexOfAdministradorId)) {
            _tmpAdministradorId = null
          } else {
            _tmpAdministradorId = _stmt.getLong(_columnIndexOfAdministradorId).toInt()
          }
          val _tmpFechaAsignacion: Long
          _tmpFechaAsignacion = _stmt.getLong(_columnIndexOfFechaAsignacion)
          val _tmpFechaFin: Long?
          if (_stmt.isNull(_columnIndexOfFechaFin)) {
            _tmpFechaFin = null
          } else {
            _tmpFechaFin = _stmt.getLong(_columnIndexOfFechaFin)
          }
          _item = AsignacionViaje(_tmpId,_tmpSolicitudId,_tmpConductorId,_tmpAdministradorId,_tmpFechaAsignacion,_tmpFechaFin)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun validacionesPorSolicitud(solicitudId: Int): Flow<List<ValidacionQr>> {
    val _sql: String = "SELECT * FROM validacion_qr WHERE solicitudId = ? ORDER BY id DESC"
    return createFlow(__db, false, arrayOf("validacion_qr")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, solicitudId.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSolicitudId: Int = getColumnIndexOrThrow(_stmt, "solicitudId")
        val _columnIndexOfConductorId: Int = getColumnIndexOrThrow(_stmt, "conductorId")
        val _columnIndexOfCodigo: Int = getColumnIndexOrThrow(_stmt, "codigo")
        val _columnIndexOfFechaValidacion: Int = getColumnIndexOrThrow(_stmt, "fechaValidacion")
        val _result: MutableList<ValidacionQr> = mutableListOf()
        while (_stmt.step()) {
          val _item: ValidacionQr
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpSolicitudId: Int
          _tmpSolicitudId = _stmt.getLong(_columnIndexOfSolicitudId).toInt()
          val _tmpConductorId: Int
          _tmpConductorId = _stmt.getLong(_columnIndexOfConductorId).toInt()
          val _tmpCodigo: String
          _tmpCodigo = _stmt.getText(_columnIndexOfCodigo)
          val _tmpFechaValidacion: Long
          _tmpFechaValidacion = _stmt.getLong(_columnIndexOfFechaValidacion)
          _item = ValidacionQr(_tmpId,_tmpSolicitudId,_tmpConductorId,_tmpCodigo,_tmpFechaValidacion)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun solicitudesPorConductor(conductorId: Int): Flow<List<SolicitudTraslado>> {
    val _sql: String = "SELECT * FROM solicitud_traslado WHERE conductorId = ? ORDER BY fecha DESC, hora DESC"
    return createFlow(__db, false, arrayOf("solicitud_traslado")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, conductorId.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSolicitanteId: Int = getColumnIndexOrThrow(_stmt, "solicitanteId")
        val _columnIndexOfPasajero: Int = getColumnIndexOrThrow(_stmt, "pasajero")
        val _columnIndexOfFecha: Int = getColumnIndexOrThrow(_stmt, "fecha")
        val _columnIndexOfHora: Int = getColumnIndexOrThrow(_stmt, "hora")
        val _columnIndexOfOrigen: Int = getColumnIndexOrThrow(_stmt, "origen")
        val _columnIndexOfDestino: Int = getColumnIndexOrThrow(_stmt, "destino")
        val _columnIndexOfNumeroVuelo: Int = getColumnIndexOrThrow(_stmt, "numeroVuelo")
        val _columnIndexOfEstado: Int = getColumnIndexOrThrow(_stmt, "estado")
        val _columnIndexOfConductorId: Int = getColumnIndexOrThrow(_stmt, "conductorId")
        val _result: MutableList<SolicitudTraslado> = mutableListOf()
        while (_stmt.step()) {
          val _item: SolicitudTraslado
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpSolicitanteId: Int
          _tmpSolicitanteId = _stmt.getLong(_columnIndexOfSolicitanteId).toInt()
          val _tmpPasajero: String
          _tmpPasajero = _stmt.getText(_columnIndexOfPasajero)
          val _tmpFecha: String
          _tmpFecha = _stmt.getText(_columnIndexOfFecha)
          val _tmpHora: String
          _tmpHora = _stmt.getText(_columnIndexOfHora)
          val _tmpOrigen: String
          _tmpOrigen = _stmt.getText(_columnIndexOfOrigen)
          val _tmpDestino: String
          _tmpDestino = _stmt.getText(_columnIndexOfDestino)
          val _tmpNumeroVuelo: String
          _tmpNumeroVuelo = _stmt.getText(_columnIndexOfNumeroVuelo)
          val _tmpEstado: String
          _tmpEstado = _stmt.getText(_columnIndexOfEstado)
          val _tmpConductorId: Int?
          if (_stmt.isNull(_columnIndexOfConductorId)) {
            _tmpConductorId = null
          } else {
            _tmpConductorId = _stmt.getLong(_columnIndexOfConductorId).toInt()
          }
          _item = SolicitudTraslado(_tmpId,_tmpSolicitanteId,_tmpPasajero,_tmpFecha,_tmpHora,_tmpOrigen,_tmpDestino,_tmpNumeroVuelo,_tmpEstado,_tmpConductorId)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun contarViajesActivos(conductorId: Int): Int {
    val _sql: String = """
        |
        |        SELECT COUNT(*) FROM solicitud_traslado
        |        WHERE conductorId = ? AND estado IN ('ASIGNADO', 'EN_CURSO')
        |    
        """.trimMargin()
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, conductorId.toLong())
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun cerrarAsignacionActual(solicitudId: Int, ahora: Long) {
    val _sql: String = "UPDATE asignacion_viaje SET fechaFin = ? WHERE solicitudId = ? AND fechaFin IS NULL"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, ahora)
        _argIndex = 2
        _stmt.bindLong(_argIndex, solicitudId.toLong())
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun actualizarAsignacion(solicitudId: Int, conductorId: Int): Int {
    val _sql: String = """
        |
        |        UPDATE solicitud_traslado
        |        SET conductorId = ?, estado = 'ASIGNADO'
        |        WHERE id = ?
        |          AND estado IN ('PENDIENTE', 'ASIGNADO')
        |          AND (conductorId IS NULL OR conductorId != ? OR estado = 'PENDIENTE')
        |          AND EXISTS (SELECT 1 FROM usuario WHERE id = ? AND rol = 'CONDUCTOR')
        |    
        """.trimMargin()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, conductorId.toLong())
        _argIndex = 2
        _stmt.bindLong(_argIndex, solicitudId.toLong())
        _argIndex = 3
        _stmt.bindLong(_argIndex, conductorId.toLong())
        _argIndex = 4
        _stmt.bindLong(_argIndex, conductorId.toLong())
        _stmt.step()
        getTotalChangedRows(_connection)
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun actualizarInicio(solicitudId: Int, conductorId: Int): Int {
    val _sql: String = """
        |
        |        UPDATE solicitud_traslado SET estado = 'EN_CURSO'
        |        WHERE id = ? AND conductorId = ? AND estado = 'ASIGNADO'
        |    
        """.trimMargin()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, solicitudId.toLong())
        _argIndex = 2
        _stmt.bindLong(_argIndex, conductorId.toLong())
        _stmt.step()
        getTotalChangedRows(_connection)
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun actualizarFinalizacion(
    solicitudId: Int,
    conductorId: Int,
    codigo: String,
  ): Int {
    val _sql: String = """
        |
        |        UPDATE solicitud_traslado SET estado = 'FINALIZADO'
        |        WHERE id = ? AND conductorId = ? AND estado = 'EN_CURSO'
        |          AND ? = ('BEL-' || id || '-' || solicitanteId)
        |    
        """.trimMargin()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, solicitudId.toLong())
        _argIndex = 2
        _stmt.bindLong(_argIndex, conductorId.toLong())
        _argIndex = 3
        _stmt.bindText(_argIndex, codigo)
        _stmt.step()
        getTotalChangedRows(_connection)
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredColumnConverters(): List<KClass<*>> = emptyList()

    public fun getRequiredDaoReturnTypeConverters(): List<KClass<*>> = emptyList()
  }
}
