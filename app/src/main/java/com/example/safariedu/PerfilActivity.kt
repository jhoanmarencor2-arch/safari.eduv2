package com.example.safariedu

import android.os.Bundle
import android.content.Intent
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class PerfilActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_perfil)

        val btnAtras = findViewById<Button>(R.id.btnAtras)

        val tvNombre = findViewById<TextView>(R.id.tvNombre)
        val tvEdad = findViewById<TextView>(R.id.tvEdadPerfil)

        val nombre = intent.getStringExtra("nombre") ?: "Usuario"
        val edad = intent.getIntExtra("edad", 0)

        tvNombre.text = getSharedPreferences("SafariEdu",MODE_PRIVATE).getString("nombre",nombre)
        tvEdad.text = "${getSharedPreferences("SafariEdu",MODE_PRIVATE).getInt("edad",edad)} años"

        findViewById<Button>(R.id.btnCerrarSesion).setOnClickListener {
            getSharedPreferences("SafariEdu", MODE_PRIVATE).edit()
                .remove("usuarioId").remove("nombre").remove("edad").remove("token").apply()
            startActivity(Intent(this, LoginActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
            finish()
        }

        btnAtras.setOnClickListener {
            finish()
        }
    }
}