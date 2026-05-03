package com.example.ejercicio2

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rutinas")
data class Rutina(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titulo: String,
    val hora: String,
    val icono: String = "⭐",
    val descripcion: String = "",
    val completado: Boolean = false
)
