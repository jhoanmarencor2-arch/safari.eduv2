package com.example.safariedu
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
class ActividadesActivity:AppCompatActivity() {
 override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState);setContentView(R.layout.activity_actividades)
 findViewById<Button>(R.id.btnAtras).setOnClickListener{finish()}
 mapOf(R.id.btnDibujar to "DIBUJAR",R.id.btnColorear to "COLOREAR",R.id.btnMusica to "MUSICA").forEach{(id,tipo)->findViewById<Button>(id).setOnClickListener{startActivity(Intent(this,MiniJuegoActivity::class.java).putExtra("tipo",tipo))}}
 }
}
