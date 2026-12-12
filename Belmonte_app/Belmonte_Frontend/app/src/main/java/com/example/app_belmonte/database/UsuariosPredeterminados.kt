package com.example.app_belmonte.database

import android.content.Context
import com.example.app_belmonte.model.Usuario

object UsuariosPredeterminados {

    suspend fun crearSiNoExisten(context: Context) {
        val usuarioDao = AppDataBase.getDatabase(context).usuarioDao()

        val usuariosDePrueba = listOf(
            Usuario(
                nombre = "Solicitante de prueba",
                mail = "solicitante@belmonte.test",
                pass = "BelmonteS2026!",
                rol = "SOLICITANTE"
            ),
            Usuario(
                nombre = "Administrador de prueba",
                mail = "administrador@belmonte.test",
                pass = "BelmonteA2026!",
                rol = "ADMINISTRADOR"
            ),
            Usuario(
                nombre = "Conductor de prueba",
                mail = "conductor@belmonte.test",
                pass = "BelmonteC2026!",
                rol = "CONDUCTOR"
            )
        )

        for (usuario in usuariosDePrueba) {
            val existente = usuarioDao.usuarioBuscarPorMail(usuario.mail)

            if (existente == null) {
                usuarioDao.usuarioAlmacenar(usuario)
            }
        }
    }
}