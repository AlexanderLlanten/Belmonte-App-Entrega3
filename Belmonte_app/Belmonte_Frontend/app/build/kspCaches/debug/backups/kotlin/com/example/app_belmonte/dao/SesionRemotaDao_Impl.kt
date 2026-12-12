package com.example.app_belmonte.dao

import androidx.room3.EntityInsertAdapter
import androidx.room3.RoomDatabase
import androidx.room3.util.getColumnIndexOrThrow
import androidx.room3.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.example.app_belmonte.model.SesionRemota
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.reflect.KClass

@Generated(value = ["androidx.room3.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL", "MemberExtensionConflict"])
internal class SesionRemotaDao_Impl(
  __db: RoomDatabase,
) : SesionRemotaDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfSesionRemota: EntityInsertAdapter<SesionRemota>
  init {
    this.__db = __db
    this.__insertAdapterOfSesionRemota = object : EntityInsertAdapter<SesionRemota>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `sesion_remota` (`id`,`token`,`usuarioId`,`nombre`,`correo`,`rol`) VALUES (?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: SesionRemota) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindText(2, entity.token)
        statement.bindLong(3, entity.usuarioId)
        statement.bindText(4, entity.nombre)
        statement.bindText(5, entity.correo)
        statement.bindText(6, entity.rol)
      }
    }
  }

  public override suspend fun guardar(sesion: SesionRemota): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfSesionRemota.insert(_connection, sesion)
  }

  public override suspend fun obtener(): SesionRemota? {
    val _sql: String = "SELECT * FROM sesion_remota WHERE id = 1 LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfToken: Int = getColumnIndexOrThrow(_stmt, "token")
        val _columnIndexOfUsuarioId: Int = getColumnIndexOrThrow(_stmt, "usuarioId")
        val _columnIndexOfNombre: Int = getColumnIndexOrThrow(_stmt, "nombre")
        val _columnIndexOfCorreo: Int = getColumnIndexOrThrow(_stmt, "correo")
        val _columnIndexOfRol: Int = getColumnIndexOrThrow(_stmt, "rol")
        val _result: SesionRemota?
        if (_stmt.step()) {
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpToken: String
          _tmpToken = _stmt.getText(_columnIndexOfToken)
          val _tmpUsuarioId: Long
          _tmpUsuarioId = _stmt.getLong(_columnIndexOfUsuarioId)
          val _tmpNombre: String
          _tmpNombre = _stmt.getText(_columnIndexOfNombre)
          val _tmpCorreo: String
          _tmpCorreo = _stmt.getText(_columnIndexOfCorreo)
          val _tmpRol: String
          _tmpRol = _stmt.getText(_columnIndexOfRol)
          _result = SesionRemota(_tmpId,_tmpToken,_tmpUsuarioId,_tmpNombre,_tmpCorreo,_tmpRol)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun cerrar() {
    val _sql: String = "DELETE FROM sesion_remota"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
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
