package com.example.app_belmonte.database

import androidx.room3.InvalidationTracker
import androidx.room3.RoomOpenDelegate
import androidx.room3.migration.AutoMigrationSpec
import androidx.room3.migration.Migration
import androidx.room3.util.TableInfo
import androidx.room3.util.TableInfo.Companion.read
import androidx.room3.util.dropFtsSyncTriggers
import androidx.room3.util.performClear
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import com.example.app_belmonte.dao.SesionRemotaDao
import com.example.app_belmonte.dao.SesionRemotaDao_Impl
import com.example.app_belmonte.dao.SolicitudDao
import com.example.app_belmonte.dao.SolicitudDao_Impl
import com.example.app_belmonte.dao.UsuarioDao
import com.example.app_belmonte.dao.UsuarioDao_Impl
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room3.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL", "MemberExtensionConflict"])
internal class AppDataBase_Impl : AppDataBase() {
  private val _usuarioDao: Lazy<UsuarioDao> = lazy {
    UsuarioDao_Impl(this)
  }

  private val _solicitudDao: Lazy<SolicitudDao> = lazy {
    SolicitudDao_Impl(this)
  }

  private val _sesionRemotaDao: Lazy<SesionRemotaDao> = lazy {
    SesionRemotaDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(6, "50cef3661edb711db32291717e1cd184", "3e5f08822edc9831cfb3a6f63505087a") {
      public override suspend fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `usuario` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `nombre` TEXT NOT NULL, `mail` TEXT NOT NULL, `pass` TEXT NOT NULL, `rol` TEXT NOT NULL DEFAULT 'SOLICITANTE')")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `solicitud_traslado` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `solicitanteId` INTEGER NOT NULL, `pasajero` TEXT NOT NULL, `fecha` TEXT NOT NULL, `hora` TEXT NOT NULL, `origen` TEXT NOT NULL, `destino` TEXT NOT NULL, `numeroVuelo` TEXT NOT NULL, `estado` TEXT NOT NULL, `conductorId` INTEGER, FOREIGN KEY(`solicitanteId`) REFERENCES `usuario`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT , FOREIGN KEY(`conductorId`) REFERENCES `usuario`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_solicitud_traslado_solicitanteId` ON `solicitud_traslado` (`solicitanteId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_solicitud_traslado_conductorId` ON `solicitud_traslado` (`conductorId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `asignacion_viaje` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `solicitudId` INTEGER NOT NULL, `conductorId` INTEGER NOT NULL, `administradorId` INTEGER, `fechaAsignacion` INTEGER NOT NULL, `fechaFin` INTEGER, FOREIGN KEY(`solicitudId`) REFERENCES `solicitud_traslado`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`conductorId`) REFERENCES `usuario`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT , FOREIGN KEY(`administradorId`) REFERENCES `usuario`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_asignacion_viaje_solicitudId` ON `asignacion_viaje` (`solicitudId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_asignacion_viaje_conductorId` ON `asignacion_viaje` (`conductorId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_asignacion_viaje_administradorId` ON `asignacion_viaje` (`administradorId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `historial_estado` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `solicitudId` INTEGER NOT NULL, `estadoAnterior` TEXT, `estadoNuevo` TEXT NOT NULL, `usuarioId` INTEGER, `fechaCambio` INTEGER NOT NULL, FOREIGN KEY(`solicitudId`) REFERENCES `solicitud_traslado`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`usuarioId`) REFERENCES `usuario`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_historial_estado_solicitudId` ON `historial_estado` (`solicitudId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_historial_estado_usuarioId` ON `historial_estado` (`usuarioId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `validacion_qr` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `solicitudId` INTEGER NOT NULL, `conductorId` INTEGER NOT NULL, `codigo` TEXT NOT NULL, `fechaValidacion` INTEGER NOT NULL, FOREIGN KEY(`solicitudId`) REFERENCES `solicitud_traslado`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`conductorId`) REFERENCES `usuario`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT )")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_validacion_qr_solicitudId` ON `validacion_qr` (`solicitudId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_validacion_qr_conductorId` ON `validacion_qr` (`conductorId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `sesion_remota` (`id` INTEGER NOT NULL, `token` TEXT NOT NULL, `usuarioId` INTEGER NOT NULL, `nombre` TEXT NOT NULL, `correo` TEXT NOT NULL, `rol` TEXT NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '50cef3661edb711db32291717e1cd184')")
      }

      public override suspend fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `usuario`")
        connection.execSQL("DROP TABLE IF EXISTS `solicitud_traslado`")
        connection.execSQL("DROP TABLE IF EXISTS `asignacion_viaje`")
        connection.execSQL("DROP TABLE IF EXISTS `historial_estado`")
        connection.execSQL("DROP TABLE IF EXISTS `validacion_qr`")
        connection.execSQL("DROP TABLE IF EXISTS `sesion_remota`")
      }

      public override suspend fun onCreate(connection: SQLiteConnection) {
      }

      public override suspend fun onOpen(connection: SQLiteConnection) {
        connection.execSQL("PRAGMA foreign_keys = ON")
        internalInitInvalidationTracker(connection)
      }

      public override suspend fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override suspend fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override suspend fun onValidateSchema(connection: SQLiteConnection): RoomOpenDelegate.ValidationResult {
        val _columnsUsuario: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsUsuario.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUsuario.put("nombre", TableInfo.Column("nombre", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUsuario.put("mail", TableInfo.Column("mail", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUsuario.put("pass", TableInfo.Column("pass", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUsuario.put("rol", TableInfo.Column("rol", "TEXT", true, 0, "'SOLICITANTE'", TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysUsuario: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesUsuario: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoUsuario: TableInfo = TableInfo("usuario", _columnsUsuario, _foreignKeysUsuario, _indicesUsuario)
        val _existingUsuario: TableInfo = read(connection, "usuario")
        if (!_infoUsuario.equals(_existingUsuario)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |usuario(com.example.app_belmonte.model.Usuario).
              | Expected:
              |""".trimMargin() + _infoUsuario + """
              |
              | Found:
              |""".trimMargin() + _existingUsuario)
        }
        val _columnsSolicitudTraslado: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsSolicitudTraslado.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSolicitudTraslado.put("solicitanteId", TableInfo.Column("solicitanteId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSolicitudTraslado.put("pasajero", TableInfo.Column("pasajero", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSolicitudTraslado.put("fecha", TableInfo.Column("fecha", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSolicitudTraslado.put("hora", TableInfo.Column("hora", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSolicitudTraslado.put("origen", TableInfo.Column("origen", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSolicitudTraslado.put("destino", TableInfo.Column("destino", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSolicitudTraslado.put("numeroVuelo", TableInfo.Column("numeroVuelo", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSolicitudTraslado.put("estado", TableInfo.Column("estado", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSolicitudTraslado.put("conductorId", TableInfo.Column("conductorId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysSolicitudTraslado: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysSolicitudTraslado.add(TableInfo.ForeignKey("usuario", "RESTRICT", "NO ACTION", listOf("solicitanteId"), listOf("id")))
        _foreignKeysSolicitudTraslado.add(TableInfo.ForeignKey("usuario", "RESTRICT", "NO ACTION", listOf("conductorId"), listOf("id")))
        val _indicesSolicitudTraslado: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesSolicitudTraslado.add(TableInfo.Index("index_solicitud_traslado_solicitanteId", false, listOf("solicitanteId"), listOf("ASC")))
        _indicesSolicitudTraslado.add(TableInfo.Index("index_solicitud_traslado_conductorId", false, listOf("conductorId"), listOf("ASC")))
        val _infoSolicitudTraslado: TableInfo = TableInfo("solicitud_traslado", _columnsSolicitudTraslado, _foreignKeysSolicitudTraslado, _indicesSolicitudTraslado)
        val _existingSolicitudTraslado: TableInfo = read(connection, "solicitud_traslado")
        if (!_infoSolicitudTraslado.equals(_existingSolicitudTraslado)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |solicitud_traslado(com.example.app_belmonte.model.SolicitudTraslado).
              | Expected:
              |""".trimMargin() + _infoSolicitudTraslado + """
              |
              | Found:
              |""".trimMargin() + _existingSolicitudTraslado)
        }
        val _columnsAsignacionViaje: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsAsignacionViaje.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAsignacionViaje.put("solicitudId", TableInfo.Column("solicitudId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAsignacionViaje.put("conductorId", TableInfo.Column("conductorId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAsignacionViaje.put("administradorId", TableInfo.Column("administradorId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAsignacionViaje.put("fechaAsignacion", TableInfo.Column("fechaAsignacion", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAsignacionViaje.put("fechaFin", TableInfo.Column("fechaFin", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysAsignacionViaje: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysAsignacionViaje.add(TableInfo.ForeignKey("solicitud_traslado", "CASCADE", "NO ACTION", listOf("solicitudId"), listOf("id")))
        _foreignKeysAsignacionViaje.add(TableInfo.ForeignKey("usuario", "RESTRICT", "NO ACTION", listOf("conductorId"), listOf("id")))
        _foreignKeysAsignacionViaje.add(TableInfo.ForeignKey("usuario", "RESTRICT", "NO ACTION", listOf("administradorId"), listOf("id")))
        val _indicesAsignacionViaje: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesAsignacionViaje.add(TableInfo.Index("index_asignacion_viaje_solicitudId", false, listOf("solicitudId"), listOf("ASC")))
        _indicesAsignacionViaje.add(TableInfo.Index("index_asignacion_viaje_conductorId", false, listOf("conductorId"), listOf("ASC")))
        _indicesAsignacionViaje.add(TableInfo.Index("index_asignacion_viaje_administradorId", false, listOf("administradorId"), listOf("ASC")))
        val _infoAsignacionViaje: TableInfo = TableInfo("asignacion_viaje", _columnsAsignacionViaje, _foreignKeysAsignacionViaje, _indicesAsignacionViaje)
        val _existingAsignacionViaje: TableInfo = read(connection, "asignacion_viaje")
        if (!_infoAsignacionViaje.equals(_existingAsignacionViaje)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |asignacion_viaje(com.example.app_belmonte.model.AsignacionViaje).
              | Expected:
              |""".trimMargin() + _infoAsignacionViaje + """
              |
              | Found:
              |""".trimMargin() + _existingAsignacionViaje)
        }
        val _columnsHistorialEstado: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsHistorialEstado.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHistorialEstado.put("solicitudId", TableInfo.Column("solicitudId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHistorialEstado.put("estadoAnterior", TableInfo.Column("estadoAnterior", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHistorialEstado.put("estadoNuevo", TableInfo.Column("estadoNuevo", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHistorialEstado.put("usuarioId", TableInfo.Column("usuarioId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHistorialEstado.put("fechaCambio", TableInfo.Column("fechaCambio", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysHistorialEstado: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysHistorialEstado.add(TableInfo.ForeignKey("solicitud_traslado", "CASCADE", "NO ACTION", listOf("solicitudId"), listOf("id")))
        _foreignKeysHistorialEstado.add(TableInfo.ForeignKey("usuario", "RESTRICT", "NO ACTION", listOf("usuarioId"), listOf("id")))
        val _indicesHistorialEstado: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesHistorialEstado.add(TableInfo.Index("index_historial_estado_solicitudId", false, listOf("solicitudId"), listOf("ASC")))
        _indicesHistorialEstado.add(TableInfo.Index("index_historial_estado_usuarioId", false, listOf("usuarioId"), listOf("ASC")))
        val _infoHistorialEstado: TableInfo = TableInfo("historial_estado", _columnsHistorialEstado, _foreignKeysHistorialEstado, _indicesHistorialEstado)
        val _existingHistorialEstado: TableInfo = read(connection, "historial_estado")
        if (!_infoHistorialEstado.equals(_existingHistorialEstado)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |historial_estado(com.example.app_belmonte.model.HistorialEstado).
              | Expected:
              |""".trimMargin() + _infoHistorialEstado + """
              |
              | Found:
              |""".trimMargin() + _existingHistorialEstado)
        }
        val _columnsValidacionQr: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsValidacionQr.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsValidacionQr.put("solicitudId", TableInfo.Column("solicitudId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsValidacionQr.put("conductorId", TableInfo.Column("conductorId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsValidacionQr.put("codigo", TableInfo.Column("codigo", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsValidacionQr.put("fechaValidacion", TableInfo.Column("fechaValidacion", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysValidacionQr: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysValidacionQr.add(TableInfo.ForeignKey("solicitud_traslado", "CASCADE", "NO ACTION", listOf("solicitudId"), listOf("id")))
        _foreignKeysValidacionQr.add(TableInfo.ForeignKey("usuario", "RESTRICT", "NO ACTION", listOf("conductorId"), listOf("id")))
        val _indicesValidacionQr: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesValidacionQr.add(TableInfo.Index("index_validacion_qr_solicitudId", true, listOf("solicitudId"), listOf("ASC")))
        _indicesValidacionQr.add(TableInfo.Index("index_validacion_qr_conductorId", false, listOf("conductorId"), listOf("ASC")))
        val _infoValidacionQr: TableInfo = TableInfo("validacion_qr", _columnsValidacionQr, _foreignKeysValidacionQr, _indicesValidacionQr)
        val _existingValidacionQr: TableInfo = read(connection, "validacion_qr")
        if (!_infoValidacionQr.equals(_existingValidacionQr)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |validacion_qr(com.example.app_belmonte.model.ValidacionQr).
              | Expected:
              |""".trimMargin() + _infoValidacionQr + """
              |
              | Found:
              |""".trimMargin() + _existingValidacionQr)
        }
        val _columnsSesionRemota: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsSesionRemota.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSesionRemota.put("token", TableInfo.Column("token", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSesionRemota.put("usuarioId", TableInfo.Column("usuarioId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSesionRemota.put("nombre", TableInfo.Column("nombre", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSesionRemota.put("correo", TableInfo.Column("correo", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSesionRemota.put("rol", TableInfo.Column("rol", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysSesionRemota: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesSesionRemota: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoSesionRemota: TableInfo = TableInfo("sesion_remota", _columnsSesionRemota, _foreignKeysSesionRemota, _indicesSesionRemota)
        val _existingSesionRemota: TableInfo = read(connection, "sesion_remota")
        if (!_infoSesionRemota.equals(_existingSesionRemota)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |sesion_remota(com.example.app_belmonte.model.SesionRemota).
              | Expected:
              |""".trimMargin() + _infoSesionRemota + """
              |
              | Found:
              |""".trimMargin() + _existingSesionRemota)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "usuario", "solicitud_traslado", "asignacion_viaje", "historial_estado", "validacion_qr", "sesion_remota")
  }

  public override suspend fun clearAllTables() {
    performClear(this, true, "solicitud_traslado", "asignacion_viaje", "historial_estado", "validacion_qr", "usuario", "sesion_remota")
  }

  protected override fun getRequiredColumnTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _columnTypeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _columnTypeConvertersMap.put(UsuarioDao::class, UsuarioDao_Impl.getRequiredColumnConverters())
    _columnTypeConvertersMap.put(SolicitudDao::class, SolicitudDao_Impl.getRequiredColumnConverters())
    _columnTypeConvertersMap.put(SesionRemotaDao::class, SesionRemotaDao_Impl.getRequiredColumnConverters())
    return _columnTypeConvertersMap
  }

  protected override fun getRequiredDaoReturnTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _daoReturnTypeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _daoReturnTypeConvertersMap.put(UsuarioDao::class, UsuarioDao_Impl.getRequiredDaoReturnTypeConverters())
    _daoReturnTypeConvertersMap.put(SolicitudDao::class, SolicitudDao_Impl.getRequiredDaoReturnTypeConverters())
    _daoReturnTypeConvertersMap.put(SesionRemotaDao::class, SesionRemotaDao_Impl.getRequiredDaoReturnTypeConverters())
    return _daoReturnTypeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>): List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun usuarioDao(): UsuarioDao = _usuarioDao.value

  public override fun solicitudDao(): SolicitudDao = _solicitudDao.value

  public override fun sesionRemotaDao(): SesionRemotaDao = _sesionRemotaDao.value
}
