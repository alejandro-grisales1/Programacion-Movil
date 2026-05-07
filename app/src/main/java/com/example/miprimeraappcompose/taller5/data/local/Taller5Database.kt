package com.example.miprimeraappcompose.taller5.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [RecetaEntity::class], version = 1)
abstract class Taller5Database : RoomDatabase() {
    abstract fun recetaDao(): RecetaDao
}
