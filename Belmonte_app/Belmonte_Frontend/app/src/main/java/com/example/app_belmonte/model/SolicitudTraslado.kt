package com.example.app_belmonte.model

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "solicitud_traslado",
    foreignKeys = [
        ForeignKey(entity = Usuario::class, parentColumns = ["id"], childColumns = ["solicitanteId"], onDelete = ForeignKey.RESTRICT),
        ForeignKey(entity = Usuario::class, parentColumns = ["id"], childColumns = ["conductorId"], onDelete = ForeignKey.RESTRICT)
    ],
    indices = [Index(value = ["solicitanteId"]), Index(value = ["conductorId"])]
)
data class SolicitudTraslado(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val solicitanteId: Int,
    val pasajero: String,
    val fecha: String,
    val hora: String,
    val origen: String,
    val destino: String,
    val numeroVuelo: String,
    // Estado actual y conductor actual para conservar las pantallas del MVP.
    val estado: String = "PENDIENTE",
    val conductorId: Int? = null
)