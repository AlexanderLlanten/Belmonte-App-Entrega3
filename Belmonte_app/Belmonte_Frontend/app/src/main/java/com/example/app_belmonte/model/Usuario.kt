package com.example.app_belmonte.model

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity ("usuario")
data class Usuario (
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val mail: String,
    val pass: String,
    @ColumnInfo(defaultValue = "'SOLICITANTE'")
    val rol: String = "SOLICITANTE"
) {
}