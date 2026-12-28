package com.example.urpoapp.data.repository

import com.example.urpoapp.data.remote.RetrofitClient
import com.example.urpoapp.data.remote.request.LoginRequest
import com.example.urpoapp.data.remote.response.ErrorResponse
import com.example.urpoapp.data.remote.response.LoginResponse
import com.google.gson.Gson
import com.google.gson.JsonParseException
import java.io.IOException

sealed interface AuthResult {

    data class Success(
        val data: LoginResponse
    ) : AuthResult

    data class Error(
        val message: String
    ) : AuthResult
}

class AuthRepository {

    private val api = RetrofitClient.api
    private val gson = Gson()

    suspend fun login(
        email: String,
        password: String
    ): AuthResult {

        return try {

            val response = api.login(
                LoginRequest(
                    email = email.trim(),
                    password = password
                )
            )

            if (response.isSuccessful) {

                val body = response.body()

                if (body != null) {
                    AuthResult.Success(body)
                } else {
                    AuthResult.Error("Получен пустой ответ сервера")
                }

            } else {

                val errorMessage = runCatching {
                    response.errorBody()?.use {
                        gson.fromJson(
                            it.string(),
                            ErrorResponse::class.java
                        )?.message
                    }
                }.getOrNull()

                AuthResult.Error(
                    errorMessage ?: when (response.code()) {
                        400 -> "Некорректные данные запроса"
                        401 -> "Неверная электронная почта или пароль"
                        else -> "Ошибка сервера: ${response.code()}"
                    }
                )
            }

        } catch (e: IOException) {

            AuthResult.Error("Не удалось подключиться к серверу")

        } catch (e: JsonParseException) {

            AuthResult.Error("Некорректный ответ сервера")
        }
    }
}