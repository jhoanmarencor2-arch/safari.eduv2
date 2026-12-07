package com.example.safariedu

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MenuActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_menu)

        val nombre = intent.getStringExtra("nombre") ?: "Usuario"
        val edad = intent.getIntExtra("edad", 0)

        val btnActividad = findViewById<Button>(R.id.btnActividad)
        val btnJuegos = findViewById<Button>(R.id.btnJuegos)
        val btnProgreso = findViewById<Button>(R.id.btnProgreso)
        val btnPerfil = findViewById<Button>(R.id.btnPerfil)

        btnActividad.setOnClickListener {

            val intent = Intent(
                this,
                ActividadesActivity::class.java
            )

            intent.putExtra("nombre", nombre)
            intent.putExtra("edad", edad)

            startActivity(intent)
        }

        btnJuegos.setOnClickListener {

            val intent = Intent(
                this,
                JuegosActivity::class.java
            )

            intent.putExtra("nombre", nombre)
            intent.putExtra("edad", edad)

            startActivity(intent)
        }

        btnProgreso.setOnClickListener {

            val intent = Intent(
                this,
                ProgresoActivity::class.java
            )

            intent.putExtra("nombre", nombre)
            intent.putExtra("edad", edad)

            startActivity(intent)
        }

        btnPerfil.setOnClickListener {

            val intent = Intent(
                this,
                PerfilActivity::class.java
            )

            intent.putExtra("nombre", nombre)
            intent.putExtra("edad", edad)

            startActivity(intent)
        }
    }
}