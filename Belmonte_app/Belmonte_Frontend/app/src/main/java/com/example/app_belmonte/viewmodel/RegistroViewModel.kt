package com.example.app_belmonte.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.app_belmonte.database.AppDataBase
import com.example.app_belmonte.model.Usuario
import com.example.app_belmonte.repository.UsuarioRepository
import kotlinx.coroutines.launch

class RegistroViewModel (application: Application): AndroidViewModel(application) {
    private val repository: UsuarioRepository

    var nombre by mutableStateOf("")
    var mail by mutableStateOf("")
    var pass by mutableStateOf("")



    init {
        val usuarioDao = AppDataBase.getDatabase(application).usuarioDao()
        repository = UsuarioRepository(usuarioDao)
    }

    fun Cambiarenombre (n: String) {
        nombre = n
    }

    fun Cambiaremail (m: String) {
        mail = m
    }

    fun CambiaPass (p: String) {
        pass = p
    }

    fun usuarioAlmacenar (
        onSuccess: () -> Unit, // onSuccess: Permite mostrar un mensaje de éxito.
        onError: (String) -> Unit // onError: Permite mostrar un mensaje si algo falla.

    ){
        if (nombre.isBlank() || mail.isBlank() || pass.isBlank()) {
            onError("Todos los campos son obligatorios")
            return
            // onError: Permite mostrar un mensaje si algo falla.
        }
        val usuario = Usuario(
            0,
            nombre.trim(),
            mail.trim(),
            pass
        )

        viewModelScope.launch { // Permite ejecutar una corrutina.
            try {
                if (repository.usuarioBuscarPorMail(mail.trim()) != null) {
                    onError("El correo ya está registrado")
                    return@launch // return@launch permite salir de la corrutina.
                }
                repository.usuarioAlmacenar(usuario)
                println("ALE: Usuario almacenado OK")
            } catch (e: Exception) {
                println("ALE: Error al almacenar usuario: ${e.message}")
                onError("No se pudo registrar el usuario")
                return@launch // impide mostrar un registro exitoso cuando ocurrió un error.
            }
            onSuccess() // Lanza un mensaje de exito cuando se ejecuta correctamente.
        }
    }
}