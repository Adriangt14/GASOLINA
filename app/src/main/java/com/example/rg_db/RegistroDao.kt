package com.example.rg_db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RegistroDao {
    @Insert
    suspend fun insertar(registro: RegistroCombustible)

    @Query("SELECT * FROM tabla_combustible ORDER BY fecha DESC")
    fun obtenerTodos(): Flow<List<RegistroCombustible>>
}