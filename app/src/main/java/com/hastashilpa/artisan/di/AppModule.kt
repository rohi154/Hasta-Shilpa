package com.hastashilpa.artisan.di

import android.content.Context
import com.hastashilpa.artisan.data.local.HastaShilpaDao
import com.hastashilpa.artisan.data.local.HastaShilpaDatabase
import com.hastashilpa.artisan.data.remote.ApiKeyInterceptor
import com.hastashilpa.artisan.data.remote.GroqApi
import com.hastashilpa.artisan.utils.ApiKeyManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): HastaShilpaDatabase {
        return HastaShilpaDatabase.getDatabase(context)
    }

    @Provides
    @Singleton
    fun provideDao(database: HastaShilpaDatabase): HastaShilpaDao {
        return database.dao()
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val apiKeyInterceptor = ApiKeyInterceptor(ApiKeyManager.getApiKey())
        
        return OkHttpClient.Builder()
            .addInterceptor(apiKeyInterceptor)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    @Provides
    @Singleton
    fun provideGroqApi(okHttpClient: OkHttpClient): GroqApi {
        return Retrofit.Builder()
            .baseUrl("https://api.groq.com/openai/v1/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GroqApi::class.java)
    }
}
