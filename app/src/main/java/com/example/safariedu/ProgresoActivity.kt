package com.example.safariedu
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
class ProgresoActivity:AppCompatActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContentView(R.layout.activity_progreso)
 findViewById<Button>(R.id.btnAtras).setOnClickListener{finish()}
 findViewById<Button>(R.id.btnGanarPuntos).apply{text="Actualizar progreso";setOnClickListener{cargar()}}
 cargar()
 }
 private fun cargar(){val id=getSharedPreferences("SafariEdu",MODE_PRIVATE).getLong("usuarioId",0)
 if(id==0L){Toast.makeText(this,"Regístrate primero",Toast.LENGTH_SHORT).show();return}
 Api.request("/api/progreso/$id"){r,e->if(r==null)Toast.makeText(this,"Error: $e",Toast.LENGTH_LONG).show() else{
 findViewById<TextView>(R.id.tvPuntos).text=r.optInt("puntos").toString()
 findViewById<TextView>(R.id.tvNivel).text=r.optInt("nivel").toString()
 findViewById<TextView>(R.id.tvLogros).text=r.optInt("logros").toString()
 }}
 }
}
