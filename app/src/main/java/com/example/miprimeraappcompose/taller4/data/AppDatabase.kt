package com.example.miprimeraappcompose.taller4.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [TransaccionEntity::class], version = 2)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transaccionDao(): TransaccionDao
}
