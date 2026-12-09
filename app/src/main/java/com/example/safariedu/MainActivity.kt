
package com.example.safariedu

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicializar API y acceso al token JWT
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

                // Sin conexión: conservar sesión local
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

        // NUEVO: botón para leer la política
        val btnLeerPolitica = findViewById<Button>(
            R.id.btnLeerPolitica
        )

        // NUEVO: casilla de aceptación
        val cbAceptarPrivacidad = findViewById<CheckBox>(
            R.id.cbAceptarPrivacidad
        )

        var edadUsuario = 0
        var fechaSeleccionada = false

        // NUEVO: abrir pantalla de política de privacidad
        btnLeerPolitica.setOnClickListener {
            startActivity(
                Intent(
                    this,
                    PoliticaPrivacidadActivity::class.java
                )
            )
        }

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

                    fechaSeleccionada = true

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

        // Ir al inicio de sesión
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

            // Validar campos
            if (
                nombre.isBlank() ||
                !android.util.Patterns.EMAIL_ADDRESS
                    .matcher(correo).matches() ||
                clave.length < 8 ||
                !fechaSeleccionada
            ) {
                Toast.makeText(
                    this,
                    "Completa los datos; contraseña mínimo 8 caracteres",
                    Toast.LENGTH_LONG
                ).show()

                return@setOnClickListener
            }

            // NUEVO: exigir aceptación de la política
            if (!cbAceptarPrivacidad.isChecked) {
                Toast.makeText(
                    this,
                    "Debes leer y aceptar la política de privacidad",
                    Toast.LENGTH_LONG
                ).show()

                return@setOnClickListener
            }

            // Mostrar aviso antes de enviar el registro
            mostrarAvisoPrivacidad {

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
    }

    // Aviso de privacidad antes del registro
    private fun mostrarAvisoPrivacidad(
        alContinuar: () -> Unit
    ) {
        AlertDialog.Builder(this)
            .setTitle("🔒 Aviso de privacidad - Safari.edu")
            .setMessage(
                """
                Safari.edu es una aplicación educativa
                dirigida a niños, adolescentes y adultos.

                DATOS RECOPILADOS

                Nombre, correo electrónico, edad
                y contraseña.

                FINALIDAD

                Los datos se utilizan para crear la
                cuenta, permitir el inicio de sesión
                y guardar el progreso educativo,
                los puntos y los logros.

                PROTECCIÓN DE DATOS

                Las contraseñas se almacenan mediante
                hash. La información de la cuenta
                y del progreso se almacena en una
                base de datos conectada al servidor
                de Safari.edu.

                DERECHOS

                Los titulares y sus representantes
                legales pueden solicitar información,
                actualización, corrección o eliminación
                de datos conforme a la normativa aplicable.

                MENORES DE EDAD

                El tratamiento de datos de niños,
                niñas y adolescentes requiere garantías
                especiales y la autorización previa,
                expresa e informada del representante
                legal cuando corresponda.

                IMPORTANTE

                Esta aceptación no sustituye la
                autorización parental verificable
                requerida para cuentas infantiles.

                Contacto:
                privacidad.safariedu@gmail.com
                """.trimIndent()
            )
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Continuar") { _, _ ->
                alContinuar()
            }
            .show()
    }

    // Calcular edad desde la fecha de nacimiento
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
