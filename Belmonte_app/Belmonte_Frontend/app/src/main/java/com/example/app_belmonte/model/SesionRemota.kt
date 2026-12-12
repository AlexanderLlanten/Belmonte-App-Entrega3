package com.example.app_belmonte.model

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/** Sesión de usuario de los servicios remotos. */
@Entity(tableName = "sesion_remota")
data class SesionRemota(
    @PrimaryKey val id: Int = 1,
    val token: String,
    val usuarioId: Long,
    val nombre: String,
    val correo: String,
    val rol: String
)
