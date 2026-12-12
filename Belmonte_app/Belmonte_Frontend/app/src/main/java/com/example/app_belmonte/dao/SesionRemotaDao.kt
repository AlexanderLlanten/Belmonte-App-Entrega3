package com.example.app_belmonte.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.example.app_belmonte.model.SesionRemota

@Dao
interface SesionRemotaDao {
    @Query("SELECT * FROM sesion_remota WHERE id = 1 LIMIT 1")
    suspend fun obtener(): SesionRemota?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(sesion: SesionRemota)

    @Query("DELETE FROM sesion_remota")
    suspend fun cerrar()
}
