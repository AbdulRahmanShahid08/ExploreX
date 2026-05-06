package com.rafay2003.explorex.di

import android.content.Context
import androidx.room.Room
import com.rafay2003.explorex.data.local.ExploreXDatabase
import com.rafay2003.explorex.data.remote.UnsplashApiService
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
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ExploreXDatabase {
        return Room.databaseBuilder(
            context,
            ExploreXDatabase::class.java,
            "explorex_database"
        ).build()
    }

    @Provides
    @Singleton
    fun provideUnsplashApi(): UnsplashApiService {
        return Retrofit.Builder()
            .baseUrl(UnsplashApiService.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(UnsplashApiService::class.java)
    }
}