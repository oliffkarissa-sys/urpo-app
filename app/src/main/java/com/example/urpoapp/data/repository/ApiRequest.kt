package com.example.urpoapp.data.repository

import com.example.urpoapp.data.remote.response.ErrorResponse
import com.google.gson.Gson
import com.google.gson.JsonParseException
import retrofit2.Response
import java.io.IOException

private val gson = Gson()

suspend fun <T> safeApiCall(
    request: suspend () -> Response<T>
): ApiResult<T> {

    return try {

        val response = request()

        if (response.isSuccessful) {

            val body = response.body()

            if (body != null) {
                ApiResult.Success(body)
            } else {
                ApiResult.Error(
                    "Получен пустой ответ сервера"
                )
            }

        } else {

            val message = runCatching {
                response.errorBody()?.use {
                    gson.fromJson(
                        it.string(),
                        ErrorResponse::class.java
                    )?.message
                }
            }.getOrNull()

            ApiResult.Error(
                message ?: when (response.code()) {
                    400 -> "Некорректные данные запроса"
                    401 -> "Требуется повторная авторизация"
                    403 -> "Недостаточно прав доступа"
                    404 -> "Данные не найдены"
                    409 -> "Операция недоступна"
                    else -> "Ошибка сервера: ${response.code()}"
                }
            )
        }

    } catch (e: IOException) {

        ApiResult.Error(
            "Не удалось подключиться к серверу"
        )

    } catch (e: JsonParseException) {

        ApiResult.Error(
            "Некорректный ответ сервера"
        )
    }
}