package com.example.urpoapp.data.repository

import com.example.urpoapp.data.remote.RetrofitClient
import com.example.urpoapp.data.remote.response.Equipment
import com.example.urpoapp.data.remote.response.ErrorResponse
import com.google.gson.Gson
import com.google.gson.JsonParseException
import java.io.IOException

sealed interface EquipmentResult {

    data class Success(
        val data: List<Equipment>
    ) : EquipmentResult

    data class Error(
        val message: String
    ) : EquipmentResult
}

class EquipmentRepository {

    private val api = RetrofitClient.api
    private val gson = Gson()

    suspend fun getEquipment(
        search: String? = null,
        typeId: Int? = null,
        statusId: Int? = null
    ): EquipmentResult {

        return try {

            val response = api.getEquipment(
                search = search,
                typeId = typeId,
                statusId = statusId
            )

            if (response.isSuccessful) {

                val body = response.body()

                if (body != null) {
                    EquipmentResult.Success(body)
                } else {
                    EquipmentResult.Error("Получен пустой ответ сервера")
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

                EquipmentResult.Error(
                    message ?: when (response.code()) {
                        401 -> "Требуется повторная авторизация"
                        403 -> "Недостаточно прав доступа"
                        else -> "Ошибка сервера: ${response.code()}"
                    }
                )
            }

        } catch (e: IOException) {

            EquipmentResult.Error(
                "Не удалось подключиться к серверу"
            )

        } catch (e: JsonParseException) {

            EquipmentResult.Error(
                "Некорректный ответ сервера"
            )
        }
    }
}