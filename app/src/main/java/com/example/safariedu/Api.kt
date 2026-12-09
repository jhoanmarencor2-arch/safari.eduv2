
package com.example.safariedu

import android.content.Context
import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

object Api {

    // Dirección del backend local
    const val BASE = "https://safariedu-backendv2.onrender.com"


    private var appContext: Context? = null

    fun inicializar(context: Context) {
        appContext = context.applicationContext
    }

    fun request(
        path: String,
        method: String = "GET",
        body: JSONObject? = null,
        callback: (JSONObject?, String?) -> Unit
    ) {
        thread {
            var conn: HttpURLConnection? = null

            try {
                conn = URL(BASE + path).openConnection()
                        as HttpURLConnection

                conn.requestMethod = method
                conn.connectTimeout = 5000
                conn.readTimeout = 5000

                // Leer el token de la sesión
                val prefs = appContext?.getSharedPreferences(
                    "SafariEdu",
                    Context.MODE_PRIVATE
                )

                val token = prefs?.getString("token", null)

                // Enviar token JWT al backend
                if (!token.isNullOrBlank()) {
                    conn.setRequestProperty(
                        "Authorization",
                        "Bearer $token"
                    )
                }

                // Enviar información JSON
                if (body != null) {
                    conn.doOutput = true
                    conn.setRequestProperty(
                        "Content-Type",
                        "application/json"
                    )

                    conn.outputStream.use {
                        it.write(
                            body.toString().toByteArray(
                                Charsets.UTF_8
                            )
                        )
                    }
                }

                val codigo = conn.responseCode

                val stream = if (codigo in 200..299) {
                    conn.inputStream
                } else {
                    conn.errorStream
                }

                val resultado = stream?.bufferedReader()?.use {
                    it.readText()
                } ?: "{}"

                val json = try {
                    JSONObject(resultado)
                } catch (_: Exception) {
                    JSONObject()
                }

                Handler(Looper.getMainLooper()).post {
                    if (codigo in 200..299) {
                        callback(json, null)
                    } else {
                        callback(
                            null,
                            json.optString(
                                "mensaje",
                                "HTTP $codigo"
                            ).ifBlank { "HTTP $codigo" }
                        )
                    }
                }

            } catch (e: Exception) {
                Handler(Looper.getMainLooper()).post {
                    callback(
                        null,
                        e.message ?: "Sin conexión"
                    )
                }
            } finally {
                conn?.disconnect()
            }
        }
    }
}
