package com.example.ejercicio2

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [Rutina::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun rutinaDao(): RutinaDao
}