package com.example.rg_db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tabla_combustible")
data class RegistroCombustible(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tipo: String,
    val galones: Double,
    val precioPorGalon: Double,
    val montoTotal: Double,
    val fecha: Long = System.currentTimeMillis()
)