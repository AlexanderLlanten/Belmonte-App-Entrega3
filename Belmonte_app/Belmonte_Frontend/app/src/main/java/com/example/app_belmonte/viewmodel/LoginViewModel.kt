package com.example.app_belmonte.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app_belmonte.database.AppDataBase
import com.example.app_belmonte.model.Usuario
import com.example.app_belmonte.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: UsuarioRepository

    var mail by mutableStateOf("")
    var pass by mutableStateOf("")
    var textoVisible by mutableStateOf(false)
    var usuarioAutenticado by mutableStateOf<Usuario?>(null)
        private set

    private val _loginCorrecto = MutableStateFlow(false)
    val loginCorrecto = _loginCorrecto.asStateFlow()

    init {
        val usuarioDao = AppDataBase.getDatabase(application).usuarioDao()
        repository = UsuarioRepository(usuarioDao)
    }

    fun cambiarMail(nuevoMail: String) { mail = nuevoMail }
    fun cambiarPassword(nuevaPass: String) { pass = nuevaPass }

    fun login() {
        viewModelScope.launch {
            textoVisible = false
            usuarioAutenticado = null
            _loginCorrecto.value = false
            try {
                val usuario = repository.usuarioLogin(mail.trim(), pass)
                if (usuario != null) {
                    usuarioAutenticado = usuario
                    _loginCorrecto.value = true
                } else {
                    textoVisible = true
                }
            } catch (e: Exception) {
                textoVisible = true
            }
        }
    }
}