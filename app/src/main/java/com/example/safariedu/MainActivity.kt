
package com.example.safariedu

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicializar API para acceder al token JWT
        Api.inicializar(applicationContext)

        setContentView(R.layout.activity_main)

        // Recuperar sesión guardada
        val preferencias = getSharedPreferences(
            "SafariEdu",
            MODE_PRIVATE
        )

        val usuarioGuardado = preferencias.getLong(
            "usuarioId",
            0L
        )

        if (usuarioGuardado > 0L) {

            Api.request("/usuarios/$usuarioGuardado") { respuesta, error ->

                if (
                    respuesta != null &&
                    respuesta.optLong("id") == usuarioGuardado
                ) {
                    val nombreGuardado = respuesta.optString(
                        "nombre",
                        preferencias.getString("nombre", "") ?: ""
                    )

                    val edadGuardada = respuesta.optInt(
                        "edad",
                        preferencias.getInt("edad", 0)
                    )

                    preferencias.edit()
                        .putString("nombre", nombreGuardado)
                        .putInt("edad", edadGuardada)
                        .apply()

                    startActivity(
                        Intent(this, MenuActivity::class.java)
                            .putExtra("nombre", nombreGuardado)
                            .putExtra("edad", edadGuardada)
                    )

                    finish()

                } else if (
                    error != null &&
                    (
                            error.contains("404") ||
                                    error.contains(
                                        "no encontrado",
                                        ignoreCase = true
                                    )
                            )
                ) {
                    preferencias.edit()
                        .remove("usuarioId")
                        .remove("nombre")
                        .remove("edad")
                        .remove("token")
                        .apply()
                }

                // Sin conexión: no borrar sesión local
            }
        }

        // Componentes del registro
        val etNombre = findViewById<EditText>(
            R.id.etNombre
        )

        val etFecha = findViewById<EditText>(
            R.id.etFecha
        )

        val tvEdad = findViewById<TextView>(
            R.id.tvEdad
        )

        val btnRegistrarse = findViewById<Button>(
            R.id.btnRegistrarse
        )

        var edadUsuario = 0

        // Seleccionar fecha de nacimiento
        etFecha.setOnClickListener {

            val calendario = Calendar.getInstance()
            val fechaMaxima = Calendar.getInstance()

            val selectorFecha = DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->

                    val fechaNacimiento = Calendar.getInstance()

                    fechaNacimiento.set(
                        year,
                        month,
                        dayOfMonth
                    )

                    etFecha.setText(
                        String.format(
                            "%02d/%02d/%04d",
                            dayOfMonth,
                            month + 1,
                            year
                        )
                    )

                    edadUsuario = calcularEdad(
                        fechaNacimiento,
                        fechaMaxima
                    )

                    tvEdad.text = "Edad: $edadUsuario años"
                },
                calendario.get(Calendar.YEAR),
                calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_MONTH)
            )

            selectorFecha.datePicker.maxDate =
                fechaMaxima.timeInMillis

            selectorFecha.show()
        }

        // Ir a inicio de sesión
        findViewById<Button>(
            R.id.btnIrLogin
        ).setOnClickListener {

            startActivity(
                Intent(this, LoginActivity::class.java)
            )
        }

        // Registrar nuevo usuario
        btnRegistrarse.setOnClickListener {

            val nombre = etNombre.text.toString().trim()

            val correo = findViewById<EditText>(
                R.id.etCorreo
            ).text.toString().trim()

            val clave = findViewById<EditText>(
                R.id.etContrasena
            ).text.toString()

            if (
                nombre.isBlank() ||
                !android.util.Patterns.EMAIL_ADDRESS
                    .matcher(correo).matches() ||
                clave.length < 8 ||
                etFecha.text.isBlank()
            ) {
                Toast.makeText(
                    this,
                    "Completa los datos; contraseña mínimo 8 caracteres",
                    Toast.LENGTH_LONG
                ).show()

                return@setOnClickListener
            }

            btnRegistrarse.isEnabled = false

            val datos = JSONObject()
                .put("nombre", nombre)
                .put("correo", correo)
                .put("password", clave)
                .put("edad", edadUsuario)

            Api.request(
                "/usuarios",
                "POST",
                datos
            ) { result, error ->

                btnRegistrarse.isEnabled = true

                if (result == null) {

                    Toast.makeText(
                        this,
                        "No se pudo registrar: $error",
                        Toast.LENGTH_LONG
                    ).show()

                } else {

                    // El usuario debe iniciar sesión
                    // para recibir su token JWT
                    Toast.makeText(
                        this,
                        "Registro exitoso. Ahora inicia sesión.",
                        Toast.LENGTH_LONG
                    ).show()

                    startActivity(
                        Intent(
                            this,
                            LoginActivity::class.java
                        )
                    )

                    finish()
                }
            }
        }
    }

    // Calcular edad a partir de fecha de nacimiento
    private fun calcularEdad(
        fechaNacimiento: Calendar,
        fechaActual: Calendar
    ): Int {

        var edad =
            fechaActual.get(Calendar.YEAR) -
                    fechaNacimiento.get(Calendar.YEAR)

        if (
            fechaActual.get(Calendar.MONTH) <
            fechaNacimiento.get(Calendar.MONTH) ||

            (
                    fechaActual.get(Calendar.MONTH) ==
                            fechaNacimiento.get(Calendar.MONTH) &&

                            fechaActual.get(Calendar.DAY_OF_MONTH) <
                            fechaNacimiento.get(Calendar.DAY_OF_MONTH)
                    )
        ) {
            edad--
        }

        return edad
    }
}
