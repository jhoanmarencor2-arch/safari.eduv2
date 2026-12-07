package com.example.safariedu
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
class JuegosActivity:AppCompatActivity() {
 override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState);setContentView(R.layout.activity_juegos)
  mapOf(R.id.btnRompecabezas to "ROMPECABEZAS",R.id.btnMatematicas to "MATEMATICAS",R.id.btnLectura to "LECTURA",R.id.btnEmpezar to "MATEMATICAS").forEach { (id,tipo)->findViewById<Button>(id).setOnClickListener { startActivity(Intent(this,MiniJuegoActivity::class.java).putExtra("tipo",tipo)) } }
 }
}
