package com.example.app_belmonte.dao

import androidx.room3.EntityDeleteOrUpdateAdapter
import androidx.room3.EntityInsertAdapter
import androidx.room3.RoomDatabase
import androidx.room3.coroutines.createFlow
import androidx.room3.util.getColumnIndexOrThrow
import androidx.room3.util.getTotalChangedRows
import androidx.room3.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.example.app_belmonte.model.Usuario
import javax.`annotation`.processing.Generated
import kotlin.Int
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
internal class UsuarioDao_Impl(
  __db: RoomDatabase,
) : UsuarioDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfUsuario: EntityInsertAdapter<Usuario>

  private val __deleteAdapterOfUsuario: EntityDeleteOrUpdateAdapter<Usuario>

  private val __updateAdapterOfUsuario: EntityDeleteOrUpdateAdapter<Usuario>
  init {
    this.__db = __db
    this.__insertAdapterOfUsuario = object : EntityInsertAdapter<Usuario>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `usuario` (`id`,`nombre`,`mail`,`pass`,`rol`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: Usuario) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindText(2, entity.nombre)
        statement.bindText(3, entity.mail)
        statement.bindText(4, entity.pass)
        statement.bindText(5, entity.rol)
      }
    }
    this.__deleteAdapterOfUsuario = object : EntityDeleteOrUpdateAdapter<Usuario>() {
      protected override fun createQuery(): String = "DELETE FROM `usuario` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: Usuario) {
        statement.bindLong(1, entity.id.toLong())
      }
    }
    this.__updateAdapterOfUsuario = object : EntityDeleteOrUpdateAdapter<Usuario>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `usuario` SET `id` = ?,`nombre` = ?,`mail` = ?,`pass` = ?,`rol` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: Usuario) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindText(2, entity.nombre)
        statement.bindText(3, entity.mail)
        statement.bindText(4, entity.pass)
        statement.bindText(5, entity.rol)
        statement.bindLong(6, entity.id.toLong())
      }
    }
  }

  public override suspend fun usuarioAlmacenar(usuario: Usuario): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfUsuario.insert(_connection, usuario)
  }

  public override suspend fun usuarioEliminar(usuario: Usuario): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfUsuario.handle(_connection, usuario)
  }

  public override suspend fun usuarioActualizar(usuario: Usuario): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfUsuario.handle(_connection, usuario)
  }

  public override fun usuarioListar(): Flow<List<Usuario>> {
    val _sql: String = "SELECT * FROM usuario ORDER BY id DESC"
    return createFlow(__db, false, arrayOf("usuario")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfNombre: Int = getColumnIndexOrThrow(_stmt, "nombre")
        val _columnIndexOfMail: Int = getColumnIndexOrThrow(_stmt, "mail")
        val _columnIndexOfPass: Int = getColumnIndexOrThrow(_stmt, "pass")
        val _columnIndexOfRol: Int = getColumnIndexOrThrow(_stmt, "rol")
        val _result: MutableList<Usuario> = mutableListOf()
        while (_stmt.step()) {
          val _item: Usuario
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpNombre: String
          _tmpNombre = _stmt.getText(_columnIndexOfNombre)
          val _tmpMail: String
          _tmpMail = _stmt.getText(_columnIndexOfMail)
          val _tmpPass: String
          _tmpPass = _stmt.getText(_columnIndexOfPass)
          val _tmpRol: String
          _tmpRol = _stmt.getText(_columnIndexOfRol)
          _item = Usuario(_tmpId,_tmpNombre,_tmpMail,_tmpPass,_tmpRol)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun usuarioLogin(mail: String, pass: String): Usuario? {
    val _sql: String = """
        |
        |        SELECT * 
        |        FROM usuario
        |        WHERE mail = ?
        |        AND pass = ?
        |    
        """.trimMargin()
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, mail)
        _argIndex = 2
        _stmt.bindText(_argIndex, pass)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfNombre: Int = getColumnIndexOrThrow(_stmt, "nombre")
        val _columnIndexOfMail: Int = getColumnIndexOrThrow(_stmt, "mail")
        val _columnIndexOfPass: Int = getColumnIndexOrThrow(_stmt, "pass")
        val _columnIndexOfRol: Int = getColumnIndexOrThrow(_stmt, "rol")
        val _result: Usuario?
        if (_stmt.step()) {
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpNombre: String
          _tmpNombre = _stmt.getText(_columnIndexOfNombre)
          val _tmpMail: String
          _tmpMail = _stmt.getText(_columnIndexOfMail)
          val _tmpPass: String
          _tmpPass = _stmt.getText(_columnIndexOfPass)
          val _tmpRol: String
          _tmpRol = _stmt.getText(_columnIndexOfRol)
          _result = Usuario(_tmpId,_tmpNombre,_tmpMail,_tmpPass,_tmpRol)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun usuarioBuscarPorMail(mail: String): Usuario? {
    val _sql: String = "SELECT * FROM usuario WHERE mail = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, mail)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfNombre: Int = getColumnIndexOrThrow(_stmt, "nombre")
        val _columnIndexOfMail: Int = getColumnIndexOrThrow(_stmt, "mail")
        val _columnIndexOfPass: Int = getColumnIndexOrThrow(_stmt, "pass")
        val _columnIndexOfRol: Int = getColumnIndexOrThrow(_stmt, "rol")
        val _result: Usuario?
        if (_stmt.step()) {
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpNombre: String
          _tmpNombre = _stmt.getText(_columnIndexOfNombre)
          val _tmpMail: String
          _tmpMail = _stmt.getText(_columnIndexOfMail)
          val _tmpPass: String
          _tmpPass = _stmt.getText(_columnIndexOfPass)
          val _tmpRol: String
          _tmpRol = _stmt.getText(_columnIndexOfRol)
          _result = Usuario(_tmpId,_tmpNombre,_tmpMail,_tmpPass,_tmpRol)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun usuarioObtenerInfo(id: Int): Usuario? {
    val _sql: String = """
        |
        |        SELECT * FROM usuario
        |        WHERE id = ? LIMIT 1
        |    
        """.trimMargin()
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfNombre: Int = getColumnIndexOrThrow(_stmt, "nombre")
        val _columnIndexOfMail: Int = getColumnIndexOrThrow(_stmt, "mail")
        val _columnIndexOfPass: Int = getColumnIndexOrThrow(_stmt, "pass")
        val _columnIndexOfRol: Int = getColumnIndexOrThrow(_stmt, "rol")
        val _result: Usuario?
        if (_stmt.step()) {
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpNombre: String
          _tmpNombre = _stmt.getText(_columnIndexOfNombre)
          val _tmpMail: String
          _tmpMail = _stmt.getText(_columnIndexOfMail)
          val _tmpPass: String
          _tmpPass = _stmt.getText(_columnIndexOfPass)
          val _tmpRol: String
          _tmpRol = _stmt.getText(_columnIndexOfRol)
          _result = Usuario(_tmpId,_tmpNombre,_tmpMail,_tmpPass,_tmpRol)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun usuariosConductores(): Flow<List<Usuario>> {
    val _sql: String = "SELECT * FROM usuario WHERE rol = 'CONDUCTOR' ORDER BY nombre ASC"
    return createFlow(__db, false, arrayOf("usuario")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfNombre: Int = getColumnIndexOrThrow(_stmt, "nombre")
        val _columnIndexOfMail: Int = getColumnIndexOrThrow(_stmt, "mail")
        val _columnIndexOfPass: Int = getColumnIndexOrThrow(_stmt, "pass")
        val _columnIndexOfRol: Int = getColumnIndexOrThrow(_stmt, "rol")
        val _result: MutableList<Usuario> = mutableListOf()
        while (_stmt.step()) {
          val _item: Usuario
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpNombre: String
          _tmpNombre = _stmt.getText(_columnIndexOfNombre)
          val _tmpMail: String
          _tmpMail = _stmt.getText(_columnIndexOfMail)
          val _tmpPass: String
          _tmpPass = _stmt.getText(_columnIndexOfPass)
          val _tmpRol: String
          _tmpRol = _stmt.getText(_columnIndexOfRol)
          _item = Usuario(_tmpId,_tmpNombre,_tmpMail,_tmpPass,_tmpRol)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun cambiarRol(usuarioId: Int, nuevoRol: String): Int {
    val _sql: String = """
        |
        |        UPDATE usuario SET rol = ?
        |        WHERE id = ?
        |        AND rol IN ('SOLICITANTE', 'CONDUCTOR')
        |        AND ? IN ('SOLICITANTE', 'CONDUCTOR')
        |    
        """.trimMargin()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, nuevoRol)
        _argIndex = 2
        _stmt.bindLong(_argIndex, usuarioId.toLong())
        _argIndex = 3
        _stmt.bindText(_argIndex, nuevoRol)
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
