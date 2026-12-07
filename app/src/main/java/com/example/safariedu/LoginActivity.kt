
package com.example.safariedu

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Api.inicializar(applicationContext)

        setContentView(R.layout.activity_login)

        val correo = findViewById<EditText>(R.id.etLoginCorreo)
        val clave = findViewById<EditText>(R.id.etLoginClave)
        val entrar = findViewById<Button>(R.id.btnEntrar)

        findViewById<Button>(R.id.btnVolverRegistro)
            .setOnClickListener {
                startActivity(
                    Intent(this, MainActivity::class.java)
                )
                finish()
            }

        entrar.setOnClickListener {

            val email = correo.text.toString().trim()
            val password = clave.text.toString()

            if (
                !android.util.Patterns.EMAIL_ADDRESS
                    .matcher(email).matches() ||
                password.isBlank()
            ) {
                Toast.makeText(
                    this,
                    "Escribe tu correo y contraseña",
                    Toast.LENGTH_LONG
                ).show()

                return@setOnClickListener
            }

            entrar.isEnabled = false

            val body = JSONObject()
                .put("correo", email)
                .put("password", password)

            Api.request(
                "/api/auth/login",
                "POST",
                body
            ) { respuesta, error ->

                entrar.isEnabled = true

                val usuario = respuesta?.optJSONObject("usuario")
                val id = usuario?.optLong("id") ?: 0L
                val token = respuesta?.optString("token") ?: ""

                if (
                    respuesta == null ||
                    usuario == null ||
                    id <= 0L ||
                    token.isBlank()
                ) {
                    Toast.makeText(
                        this,
                        error ?: "No se pudo iniciar sesión",
                        Toast.LENGTH_LONG
                    ).show()

                } else {

                    val prefs = getSharedPreferences(
                        "SafariEdu",
                        MODE_PRIVATE
                    )

                    val nombre = usuario.optString(
                        "nombre",
                        "Explorador"
                    )

                    val edad = usuario.optInt("edad", 0)

                    prefs.edit()
                        .putLong("usuarioId", id)
                        .putString("nombre", nombre)
                        .putInt("edad", edad)
                        .putString("token", token)
                        .apply()

                    Api.request("/usuarios/$id") { perfil, _ ->

                        val edadReal = perfil?.optInt(
                            "edad",
                            edad
                        ) ?: edad

                        prefs.edit()
                            .putInt("edad", edadReal)
                            .apply()

                        startActivity(
                            Intent(
                                this,
                                MenuActivity::class.java
                            )
                                .putExtra("nombre", nombre)
                                .putExtra("edad", edadReal)
                                .addFlags(
                                    Intent.FLAG_ACTIVITY_NEW_TASK or
                                            Intent.FLAG_ACTIVITY_CLEAR_TASK
                                )
                        )

                        finish()
                    }
                }
            }
        }
    }
}
