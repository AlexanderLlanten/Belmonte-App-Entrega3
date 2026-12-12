package com.example.app_belmonte.model

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

// Cada registro corresponde a una asignación; fechaFin != null significa que fue reemplazada.
@Entity(
    tableName = "asignacion_viaje",
    foreignKeys = [
        ForeignKey(entity = SolicitudTraslado::class, parentColumns = ["id"], childColumns = ["solicitudId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Usuario::class, parentColumns = ["id"], childColumns = ["conductorId"], onDelete = ForeignKey.RESTRICT),
        ForeignKey(entity = Usuario::class, parentColumns = ["id"], childColumns = ["administradorId"], onDelete = ForeignKey.RESTRICT)
    ],
    indices = [Index(value = ["solicitudId"]), Index(value = ["conductorId"]), Index(value = ["administradorId"])]
)
data class AsignacionViaje(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val solicitudId: Int,
    val conductorId: Int,
    val administradorId: Int? = null,
    val fechaAsignacion: Long,
    val fechaFin: Long? = null
)