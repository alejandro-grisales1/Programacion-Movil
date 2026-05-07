package com.example.miprimeraappcompose.taller5.di

import android.content.Context
import androidx.room.Room
import com.example.miprimeraappcompose.taller5.data.local.RecetaDao
import com.example.miprimeraappcompose.taller5.data.local.Taller5Database
import com.example.miprimeraappcompose.taller5.data.remote.GroqApi
import com.example.miprimeraappcompose.taller5.data.repository.RecetaRepositoryImpl
import com.example.miprimeraappcompose.taller5.domain.repository.RecetaRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object Taller5Module {

    @Provides
    @Singleton
    fun provideTaller5Database(@ApplicationContext context: Context): Taller5Database {
        return Room.databaseBuilder(
            context,
            Taller5Database::class.java,
            "taller5_database"
        ).build()
    }

    @Provides
    fun provideRecetaDao(database: Taller5Database): RecetaDao = database.recetaDao()

    @Provides
    @Singleton
    fun provideGroqApi(): GroqApi {
        return Retrofit.Builder()
            .baseUrl("https://api.groq.com/openai/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GroqApi::class.java)
    }

    @Provides
    @Singleton
    fun provideRecetaRepository(impl: RecetaRepositoryImpl): RecetaRepository = impl
}
