package com.example.app_belmonte.repository

import com.example.app_belmonte.dao.UsuarioDao
import com.example.app_belmonte.model.Usuario
import kotlinx.coroutines.flow.Flow

class UsuarioRepository (private val usuarioDao: UsuarioDao) {
    val usuarios: Flow<List<Usuario>> = usuarioDao.usuarioListar()

    suspend fun usuarioAlmacenar(usuario: Usuario) {
        usuarioDao.usuarioAlmacenar(usuario)
    }

    suspend fun usuarioActualizar(usuario: Usuario) {
        usuarioDao.usuarioActualizar(usuario)
    }

    suspend fun usuarioEliminar(usuario: Usuario) {
        usuarioDao.usuarioEliminar(usuario)
    }

    suspend fun usuarioLogin(mail: String, pass: String): Usuario? {
        return usuarioDao.usuarioLogin(mail, pass)
    }

    suspend fun usuarioBuscarPorMail(mail: String): Usuario? {
        return usuarioDao.usuarioBuscarPorMail(mail)
    }

    suspend fun usuarioObtenerInfo(id: Int): Usuario? {
        return usuarioDao.usuarioObtenerInfo(id)
    }

    fun usuariosConductores(): Flow<List<Usuario>> {
        return usuarioDao.usuariosConductores()
    }

    suspend fun cambiarRol(usuarioId: Int, nuevoRol: String): Int {
        return usuarioDao.cambiarRol(usuarioId, nuevoRol)
    }
}