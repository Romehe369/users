package com.example.users.ui.users

import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets

data class UserItem(
    val user_id: String,
    val name: String,
    val dni: String,
    val phone: String,
    val email: String,
    val state: String
)

object UserApi {
    private const val BASE = "http://192.168.0.15/mobil/users/"

    suspend fun fetchUsers(): List<UserItem> = withContext(Dispatchers.IO) {
        val url = URL(BASE + "mostrar.php")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
        }
        conn.inputStream.use { input ->
            val text = BufferedReader(InputStreamReader(input)).readText()
            parseUsersJson(text)
        }
    }

    suspend fun createUser(user: UserItem): Boolean = withContext(Dispatchers.IO) {
        sendJsonRequest(BASE + "agregar.php", mapOf(
            "name" to user.name,
            "dni" to user.dni,
            "phone" to user.phone,
            "email" to user.email,
            "state" to user.state
        ), "POST")
    }

    suspend fun editUser(user: UserItem): Boolean = withContext(Dispatchers.IO) {
        sendJsonRequest(BASE + "update.php", mapOf(
            "user_id" to user.user_id,
            "name" to user.name,
            "dni" to user.dni,
            "phone" to user.phone,
            "email" to user.email,
            "state" to user.state
        ), "PUT") // Cambiado a PUT para updates
    }

    suspend fun deleteUser(userId: String): Boolean = withContext(Dispatchers.IO) {
        val url = BASE + "eliminar.php?user_id=$userId"
        sendJsonRequest(url, emptyMap(), "GET")
    }

    fun parseUsersJson(response: String): List<UserItem> {
        val result = mutableListOf<UserItem>()
        try {
            // Try array root
            val array = JSONArray(response)
            for (i in 0 until array.length()) {
                array.optJSONObject(i)?.let { result.add(jsonToUser(it)) }
            }
            return result
        } catch (_: Exception) {
            // Try object with "data" array
        }
        return try {
            val obj = JSONObject(response)
            val data = obj.optJSONArray("data") ?: JSONArray()
            for (i in 0 until data.length()) {
                data.optJSONObject(i)?.let { result.add(jsonToUser(it)) }
            }
            result
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun jsonToUser(o: JSONObject): UserItem {
        return UserItem(
            user_id = o.optString("user_id"),
            name = o.optString("name"),
            dni = o.optString("dni"),
            phone = o.optString("phone"),
            email = o.optString("email"),
            state = o.optString("state")
        )
    }

    // NUEVA: Función genérica para enviar JSON
    private fun sendJsonRequest(
        endpoint: String,
        params: Map<String, String>,
        method: String = "POST"
    ): Boolean {
        val url = URL(endpoint)
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = method
            doOutput = true
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/json")
        }

        val json = buildJsonBody(params)

        conn.outputStream.use { out: OutputStream ->
            BufferedWriter(OutputStreamWriter(out, StandardCharsets.UTF_8)).use { bw ->
                bw.write(json)
            }
        }

        val code = conn.responseCode
        return code in 200..299
    }

    // NUEVA: Construir body JSON
    private fun buildJsonBody(params: Map<String, String>): String {
        val jsonObject = JSONObject()
        params.forEach { (key, value) ->
            jsonObject.put(key, value)
        }
        return jsonObject.toString()
    }

    // OBSOLETA: Eliminar o mantener por si acaso
    private fun postForm(endpoint: String, params: Map<String, String>): Boolean {
        val url = URL(endpoint)
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
        }
        val form = buildFormBody(params)
        conn.outputStream.use { out: OutputStream ->
            BufferedWriter(OutputStreamWriter(out, StandardCharsets.UTF_8)).use { bw ->
                bw.write(form)
            }
        }
        val code = conn.responseCode
        return code in 200..299
    }

    // OBSOLETA: Eliminar o mantener por si acaso
    private fun buildFormBody(params: Map<String, String>): String {
        val builder = Uri.Builder()
        params.forEach { (k, v) -> builder.appendQueryParameter(k, v) }
        val encoded = builder.build().encodedQuery
        return encoded ?: ""
    }
}
