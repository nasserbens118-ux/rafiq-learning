package com.example.data

import com.example.BuildConfig
import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

// Datastore preference lazy instantiation extension
val Context.secureDataStore: DataStore<Preferences> by preferencesDataStore(name = "rafiq_secure_settings")

/**
 * Supported Backend Environments.
 */
enum class AppEnvironment(val id: String, val nameAr: String) {
    DEMO_LOCAL("DEMO_LOCAL", "الوضع المحلي (Mock)"),
    STAGING_BACKEND("STAGING_BACKEND", "خادم التطوير (Staging)"),
    PRODUCTION("PRODUCTION", "خادم الإنتاج (Production)");

    fun getBaseUrl(): String {
        return when (this) {
            DEMO_LOCAL -> "http://localhost/"
            STAGING_BACKEND -> "https://rafiq-learning-backend.onrender.com/"
            PRODUCTION -> {
                val configUrl = try {
                    BuildConfig.BASE_API_URL
                } catch (e: Throwable) {
                    "https://api.rafiq-learning.dz/"
                }
                if (configUrl.isNullOrEmpty()) "https://api.rafiq-learning.dz/" else configUrl
            }
        }
    }

    companion object {
        fun fromId(id: String?): AppEnvironment {
            return entries.find { it.id.equals(id, ignoreCase = true) } ?: DEMO_LOCAL
        }
    }
}

/**
 * Central Configuration Manager for Dynamic Environment switching & Secure Persistent Storage.
 */
object AppConfig {
    private const val TAG = "AppConfig"

    private val KEY_SELECTED_ENVIRONMENT = stringPreferencesKey("selected_environment")
    private val KEY_SESSION_TOKEN = stringPreferencesKey("session_token")
    private val KEY_USER_EMAIL = stringPreferencesKey("session_email")
    private val KEY_USER_PASSWORD = stringPreferencesKey("session_password")

    @Volatile
    private var activeEnvironment: AppEnvironment = AppEnvironment.DEMO_LOCAL

    @Volatile
    private var isInitialized = false

    /**
     * Initializes configuration from DataStore synchronously on startup to ensure proper routing.
     */
    fun init(context: Context) {
        if (isInitialized) return
        synchronized(this) {
            if (isInitialized) return
            try {
                runBlocking {
                    val prefs = context.secureDataStore.data.firstOrNull()
                    val envId = prefs?.get(KEY_SELECTED_ENVIRONMENT)
                    activeEnvironment = AppEnvironment.fromId(envId)
                    val savedToken = prefs?.get(KEY_SESSION_TOKEN)
                    AppAuthTokenProvider.setAuthToken(savedToken)
                    
                    Log.d(TAG, "⚙️ Active Environment Loaded: $activeEnvironment (URL: ${activeEnvironment.getBaseUrl()})")
                }
                isInitialized = true
            } catch (e: Exception) {
                Log.e(TAG, "Failed initializing settings from DataStore, defaulting to DEMO_LOCAL", e)
                activeEnvironment = AppEnvironment.DEMO_LOCAL
                isInitialized = true
            }
        }
    }

    fun getEnvironment(): AppEnvironment {
         return activeEnvironment
    }

    /**
     * Updates and persists the current environment.
     */
    suspend fun setEnvironment(context: Context, environment: AppEnvironment) {
        activeEnvironment = environment
        context.secureDataStore.edit { prefs ->
            prefs[KEY_SELECTED_ENVIRONMENT] = environment.id
        }
        Log.d(TAG, "⚙️ Environment switched dynamically to: ${environment.id}")
    }

    /**
     * Stores session JWT token securely using DataStore.
     */
    suspend fun saveSessionToken(context: Context, token: String?, email: String? = null, passwordHash: String? = null) {
        AppAuthTokenProvider.setAuthToken(token)
        context.secureDataStore.edit { prefs ->
            if (token != null) {
                prefs[KEY_SESSION_TOKEN] = token
            } else {
                prefs.remove(KEY_SESSION_TOKEN)
            }
            if (email != null) {
                prefs[KEY_USER_EMAIL] = email
            } else {
                prefs.remove(KEY_USER_EMAIL)
            }
            if (passwordHash != null) {
                prefs[KEY_USER_PASSWORD] = passwordHash
            } else {
                prefs.remove(KEY_USER_PASSWORD)
            }
        }
    }

    /**
     * Reads saved token directly from DataStore.
     */
    fun getSavedTokenFlow(context: Context): Flow<String?> {
        return context.secureDataStore.data.map { prefs ->
            prefs[KEY_SESSION_TOKEN]
        }
    }

    /**
     * Reads saved email credentials.
     */
    fun getSavedCredentialsFlow(context: Context): Flow<Pair<String?, String?>> {
         return context.secureDataStore.data.map { prefs ->
             Pair(prefs[KEY_USER_EMAIL], prefs[KEY_USER_PASSWORD])
         }
    }

    /**
     * Checks if current mode runs against live staging/production servers.
     */
    fun isDemoMode(): Boolean {
        return activeEnvironment == AppEnvironment.DEMO_LOCAL
    }
}
