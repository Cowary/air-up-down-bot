package org.cowary

import com.google.gson.Gson
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration

class ApiClient(
    private val baseUrl: String,
    private val identity: String,
    private val password: String
) {
    private val httpClient = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10))
        .build()

    private var authToken: String? = null

    /**
     * Выполняет авторизацию и сохраняет токен.
     * @return true, если авторизация успешна, иначе false.
     */
    fun authenticate(): Boolean {
        val requestBody = """{"identity": "$identity", "password": "$password"}"""

        val request = HttpRequest.newBuilder()
            .uri(URI.create("$baseUrl/api/collections/_superusers/auth-with-password"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(requestBody))
            .build()

        try {
            val response = httpClient.send(request, HttpResponse.BodyHandlers.ofString())
            if (response.statusCode() == 200) {
                val responseBody = response.body()
                val tokenStart = responseBody.indexOf("\"token\":\"") + 9 // 9 - длина строки "token":
                val tokenEnd = responseBody.indexOf("\"", tokenStart)
                if (tokenStart > 8 && tokenEnd > tokenStart) { // Проверяем, что токен найден
                    authToken = responseBody.substring(tokenStart, tokenEnd)
                    println("Успешная авторизация. Получен токен: ${authToken!!.take(10)}...") // Выводим начало токена
                    return true
                } else {
                    println("Ошибка: Не удалось извлечь токен из ответа.")
                    return false
                }
            } else {
                println("Ошибка авторизации. Код ответа: ${response.statusCode()}")
                println("Тело ответа: ${response.body()}")
                return false
            }
        } catch (e: Exception) {
            println("Исключение при авторизации: ${e.message}")
            e.printStackTrace()
            return false
        }
    }

    /**
     * Выполняет GET-запрос к указанному пути с использованием токена.
     * @param path Путь API, например, "/api/upsnap/wake/100"
     * @return Тело ответа или null в случае ошибки.
     */
    fun get(path: String): String? {
        if (authToken == null) {
            println("Ошибка: Попытка выполнить запрос без авторизации.")
            return null
        }

        val request = HttpRequest.newBuilder()
            .uri(URI.create("$baseUrl$path"))
            .header("Authorization", "Bearer $authToken")
            .header("Content-Type", "application/json")
            .GET()
            .build()

        try {
            val response = httpClient.send(request, HttpResponse.BodyHandlers.ofString())
            if (response.statusCode() in 200..299) {
                println("Запрос к $path успешен. Код: ${response.statusCode()}")
                return response.body()
            } else {
                println("Ошибка запроса к $path. Код ответа: ${response.statusCode()}")
                println("Тело ответа: ${response.body()}")
                return null
            }
        } catch (e: Exception) {
            println("Исключение при выполнении запроса к $path: ${e.message}")
            e.printStackTrace()
            return null
        }
    }

    fun getDevicesIdList(): RecordsRs? {
        val request = HttpRequest.newBuilder()
            .uri(URI.create("$baseUrl/api/collections/devices/records"))
            .header("Authorization", "Bearer $authToken")
            .header("Content-Type", "application/json")
            .GET()
            .build()
        try {
            val response = httpClient.send(request,
                HttpResponse.BodyHandlers.ofString())
            println("Get device ID list, response: ${response.body()}")
            return Gson().fromJson(response.body(), RecordsRs::class.java)
        } catch (e: Exception) {
            println("Error while get device id: ${e.message}")
            e.printStackTrace()
            return null
        }
    }
}