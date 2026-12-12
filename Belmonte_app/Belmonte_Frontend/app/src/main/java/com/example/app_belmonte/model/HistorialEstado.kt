package com.example.app_belmonte.model

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "historial_estado",
    foreignKeys = [
        ForeignKey(entity = SolicitudTraslado::class, parentColumns = ["id"], childColumns = ["solicitudId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Usuario::class, parentColumns = ["id"], childColumns = ["usuarioId"], onDelete = ForeignKey.RESTRICT)
    ],
    indices = [Index(value = ["solicitudId"]), Index(value = ["usuarioId"])]
)
data class HistorialEstado(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val solicitudId: Int,
    val estadoAnterior: String? = null,
    val estadoNuevo: String,
    val usuarioId: Int? = null,
    val fechaCambio: Long
)