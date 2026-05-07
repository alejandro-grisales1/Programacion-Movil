package com.example.miprimeraappcompose.taller4.di

import android.content.Context
import androidx.room.Room
import com.example.miprimeraappcompose.taller4.data.AppDatabase
import com.example.miprimeraappcompose.taller4.data.TransaccionDao
import com.example.miprimeraappcompose.taller4.data.repository.TransaccionRepositoryImpl
import com.example.miprimeraappcompose.taller4.domain.TransaccionRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class FinanceModule {

    @Binds
    @Singleton
    abstract fun bindTransaccionRepository(
        impl: TransaccionRepositoryImpl
    ): TransaccionRepository

    companion object {

        @Provides
        @Singleton
        fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
            return Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                "finanzas_database"
            )
                .fallbackToDestructiveMigration()
                .build()
        }

        @Provides
        fun provideTransaccionDao(database: AppDatabase): TransaccionDao {
            return database.transaccionDao()
        }
    }
}
