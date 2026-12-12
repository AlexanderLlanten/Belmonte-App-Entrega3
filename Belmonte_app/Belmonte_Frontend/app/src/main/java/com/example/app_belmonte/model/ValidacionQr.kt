package com.example.app_belmonte.model

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "validacion_qr",
    foreignKeys = [
        ForeignKey(entity = SolicitudTraslado::class, parentColumns = ["id"], childColumns = ["solicitudId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Usuario::class, parentColumns = ["id"], childColumns = ["conductorId"], onDelete = ForeignKey.RESTRICT)
    ],
    indices = [Index(value = ["solicitudId"], unique = true), Index(value = ["conductorId"])]
)
data class ValidacionQr(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val solicitudId: Int,
    val conductorId: Int,
    val codigo: String,
    val fechaValidacion: Long
)