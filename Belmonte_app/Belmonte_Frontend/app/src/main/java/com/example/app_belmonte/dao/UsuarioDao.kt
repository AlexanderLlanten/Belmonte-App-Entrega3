package com.example.app_belmonte.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import com.example.app_belmonte.model.Usuario
import kotlinx.coroutines.flow.Flow

// Las funciones no tendrán cuerpo, con las notaciones @Insert, @Update, @Delete y @Query
// El código entiende lo que debe realizar

@Dao // indica que esta capa tiene comunicación directa con BBDD
interface UsuarioDao {
    @Insert
    suspend fun usuarioAlmacenar(usuario: Usuario)

    @Update
    suspend fun usuarioActualizar(usuario: Usuario)

    @Delete
    suspend fun usuarioEliminar(usuario: Usuario)

    @Query("SELECT * FROM usuario ORDER BY id DESC")
    fun usuarioListar(): Flow<List<Usuario>>
    // No se le coloca suspend porque de eso ya se encarga Flow
    // esto es una consulta asíncrona (corrugation)

    @Query("""
        SELECT * 
        FROM usuario
        WHERE mail = :mail
        AND pass = :pass
    """) // : indica que es una variable
    suspend fun usuarioLogin(mail: String, pass: String): Usuario?
    // ? Indica que puede ser nulo

    @Query("SELECT * FROM usuario WHERE mail = :mail LIMIT 1")
    suspend fun usuarioBuscarPorMail(mail: String): Usuario?

    @Query("""
        SELECT * FROM usuario
        WHERE id = :id LIMIT 1
    """)
    suspend fun usuarioObtenerInfo(id: Int): Usuario?

    @Query("SELECT * FROM usuario WHERE rol = 'CONDUCTOR' ORDER BY nombre ASC")
    fun usuariosConductores(): Flow<List<Usuario>>

    @Query("""
        UPDATE usuario SET rol = :nuevoRol
        WHERE id = :usuarioId
        AND rol IN ('SOLICITANTE', 'CONDUCTOR')
        AND :nuevoRol IN ('SOLICITANTE', 'CONDUCTOR')
    """)
    suspend fun cambiarRol(usuarioId: Int, nuevoRol: String): Int
}