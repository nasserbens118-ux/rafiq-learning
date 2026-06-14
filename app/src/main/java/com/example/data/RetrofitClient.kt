package com.example.data

import android.content.Context
import android.util.Log
import com.example.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private const val TAG = "RetrofitClient"

    @Volatile
    private var retrofit: Retrofit? = null

    fun getRetrofit(context: Context): Retrofit {
        return retrofit ?: synchronized(this) {
            retrofit ?: buildRetrofit(context).also { retrofit = it }
        }
    }

    /**
     * Resets Retrofit instance when environment is changed dynamically.
     */
    fun reset() {
        synchronized(this) {
            retrofit = null
            Log.d(TAG, "♻️ Retrofit client configuration cached cleared.")
        }
    }

    private fun buildRetrofit(context: Context): Retrofit {
        AppConfig.init(context)
        val env = AppConfig.getEnvironment()
        val baseUrl = env.getBaseUrl()
        Log.d(TAG, "🌐 Constructing Retrofit client targeting: $baseUrl (Environment: ${env.id})")

        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
            redactHeader("Authorization")
        }

        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .addInterceptor { chain ->
                val original = chain.request()
                val requestBuilder = original.newBuilder()
                    .addHeader("X-Client-Platform", "Android-Rafiq")
                
                // Dynamically fetch and attach Auth Token if present
                val token = AppAuthTokenProvider.getAuthToken()
                if (!token.isNullOrEmpty()) {
                    requestBuilder.addHeader("Authorization", "Bearer $token")
                }
                chain.proceed(requestBuilder.build())
            }
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(MoshiConverterFactory.create())
            .client(okHttpClient)
            .build()
    }
}
