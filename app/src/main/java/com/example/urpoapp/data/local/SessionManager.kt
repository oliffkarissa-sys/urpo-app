package com.example.urpoapp.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.urpoapp.data.remote.response.LoginResponse
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.IOException

private val Context.sessionDataStore by preferencesDataStore(
    name = "user_session"
)

class SessionManager(context: Context) {

    private val dataStore =
        context.applicationContext.sessionDataStore

    private val gson = Gson()

    companion object {
        private val SESSION_KEY =
            stringPreferencesKey("session")

        @Volatile
        private var currentToken: String? = null

        fun getToken(): String? = currentToken
    }

    suspend fun saveSession(session: LoginResponse) {
        withContext(Dispatchers.IO) {

            val json = gson.toJson(session)
            val encrypted = SessionCipher.encrypt(json)

            dataStore.edit { preferences ->
                preferences[SESSION_KEY] = encrypted
            }
            currentToken = session.token
        }
    }

    suspend fun getSession(): LoginResponse? =
        withContext(Dispatchers.IO) {

            currentToken = null

            val encrypted = try {
                dataStore.data.first()[SESSION_KEY]
            } catch (e: IOException) {
                null
            } ?: return@withContext null

            try {

                val json = SessionCipher.decrypt(encrypted)

                val session = gson.fromJson(
                    json,
                    LoginResponse::class.java
                )

                currentToken = session?.token

                session

            } catch (e: Exception) {

                null
            }
        }

    suspend fun clearSession() {
        dataStore.edit { preferences ->
            preferences.remove(SESSION_KEY)
        }
        currentToken = null
    }
}