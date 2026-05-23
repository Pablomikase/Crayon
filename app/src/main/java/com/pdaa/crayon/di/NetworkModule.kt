package com.pdaa.crayon.di

import com.pdaa.crayon.BuildConfig
import com.pdaa.crayon.network.api.CrayonBackendApi
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import timber.log.Timber
import java.util.concurrent.TimeUnit

/**
 * Koin module for network layer dependencies.
 * Provides OkHttpClient, Retrofit, and API service instances.
 */
val networkModule =
    module {

        /**
         * Provides a configured Json instance for serialization/deserialization.
         * Configuration:
         * - ignoreUnknownKeys: true (tolerates new fields in API responses)
         * - prettyPrint: false (compact JSON for production)
         * - isLenient: true (tolerates non-standard JSON)
         */
        single {
            Json {
                ignoreUnknownKeys = true
                prettyPrint = false
                isLenient = true
            }
        }

        /**
         * Provides a configured OkHttpClient for HTTP networking.
         * Configuration:
         * - Connect timeout: 30 seconds
         * - Read timeout: 60 seconds (for large file downloads)
         * - Write timeout: 60 seconds
         * - Retry on connection failure: true
         * - HTTP logging interceptor (DEBUG builds only)
         */
        single {
            val loggingInterceptor =
                HttpLoggingInterceptor { message ->
                    Timber.tag("OkHttp").d(message)
                }.apply {
                    level =
                        if (BuildConfig.DEBUG) {
                            HttpLoggingInterceptor.Level.BODY
                        } else {
                            HttpLoggingInterceptor.Level.NONE
                        }
                }

            OkHttpClient
                .Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .addInterceptor(loggingInterceptor)
                .build()
        }

        /**
         * Provides a configured Retrofit instance for the Crayon backend.
         * Base URL: https://crayon-3a0e7.web.app/
         * Converter: Kotlinx Serialization
         */
        single {
            val json: Json = get()
            val okHttpClient: OkHttpClient = get()

            Retrofit
                .Builder()
                .baseUrl("https://crayon-3a0e7.web.app/")
                .client(okHttpClient)
                .addConverterFactory(
                    json.asConverterFactory("application/json".toMediaType()),
                ).build()
        }

        /**
         * Provides the CrayonBackendApi service implementation.
         * Uses the configured Retrofit instance to create the service.
         */
        single {
            val retrofit: Retrofit = get()
            retrofit.create(CrayonBackendApi::class.java)
        }
    }
