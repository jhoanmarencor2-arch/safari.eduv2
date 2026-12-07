package com.example.safariedu

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import kotlin.random.Random

class MiniJuegoActivity:AppCompatActivity() {
 private lateinit var panel:LinearLayout
 private var completado=false
 override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState)
  panel=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(28,38,28,38);setBackgroundResource(R.drawable.safari_jungle)}
  val scroll=ScrollView(this);scroll.addView(panel);setContentView(scroll)
  val tipo=intent.getStringExtra("tipo") ?: "MATEMATICAS"
  texto("🦁  SAFARI.EDU  🌴",30)
  texto("✨ $tipo ✨",26)
  when(tipo){"MATEMATICAS"->matematicas();"LECTURA"->lectura();"ROMPECABEZAS"->rompecabezas();"DIBUJAR"->dibujo(false);"COLOREAR"->dibujo(true);"MUSICA"->musica()}
  boton("← Volver"){finish()}
 }
 private fun texto(t:String,size:Int=20):TextView { val v=TextView(this).apply{text=t;textSize=size.toFloat();setTextColor(Color.WHITE);setPadding(8,18,8,18);gravity=android.view.Gravity.CENTER;setTypeface(null,android.graphics.Typeface.BOLD)};panel.addView(v);return v }
 private fun boton(t:String,accion:()->Unit){panel.addView(Button(this).apply{text=t;textSize=18f;isAllCaps=false;setTextColor(Color.rgb(26,69,49));setBackgroundResource(R.drawable.safari_lime);setPadding(10,14,10,14);setOnClickListener{accion()}},LinearLayout.LayoutParams(-1,android.widget.LinearLayout.LayoutParams.WRAP_CONTENT).apply{topMargin=14})}
 private fun premio(){ if(completado)return;completado=true
  val id=getSharedPreferences("SafariEdu",MODE_PRIVATE).getLong("usuarioId",0)
  if(id==0L){texto("Actividad completada. No hay usuario registrado.");return}
  Api.request("/api/progreso/$id","POST",JSONObject().put("puntos",10)){r,e->texto(if(r!=null)"¡Bien! +10 puntos. Total: ${r.optInt("puntos")}" else "Actividad completada, pero no se guardaron puntos: $e")}
 }
 private fun matematicas(){val x=Random.nextInt(1,11);val y=Random.nextInt(1,11);texto("¿Cuánto es $x + $y?");val entrada=EditText(this).apply{inputType=2;hint="Tu respuesta"};panel.addView(entrada);boton("Comprobar"){if(entrada.text.toString().toIntOrNull()==x+y)premio() else texto("Inténtalo otra vez")}}
 private fun lectura(){texto("Lee: El león vive en la sabana.");texto("¿Dónde vive el león?");boton("En la sabana"){premio()};boton("En el océano"){texto("Inténtalo otra vez")}}
 private fun rompecabezas(){texto("Ordena los números de menor a mayor: 3, 1, 2");val entrada=EditText(this).apply{hint="Ejemplo: 1 2 3"};panel.addView(entrada);boton("Comprobar"){if(entrada.text.toString().trim().replace(","," ").replace(Regex("\\s+")," ")=="1 2 3")premio() else texto("Inténtalo otra vez")}}
 private fun dibujo(colorear:Boolean){texto(if(colorear)"Pinta con el dedo sobre el lienzo" else "Dibuja libremente con el dedo");val lienzo=DrawView(colorear);panel.addView(lienzo,LinearLayout.LayoutParams(-1,950));boton("Cambiar color"){lienzo.cambiarColor()};boton("Borrar"){lienzo.borrar()};boton("Terminar actividad"){premio()}}
 private fun musica(){texto("Toca las notas para crear una melodía");val sonidos=listOf(261,293,329,349,392);val nombres=listOf("DO","RE","MI","FA","SOL");nombres.forEachIndexed{index,n->boton(n){val tone=android.media.ToneGenerator(android.media.AudioManager.STREAM_MUSIC,65);tone.startTone(android.media.ToneGenerator.TONE_DTMF_1+index,250);android.os.Handler(mainLooper).postDelayed({tone.release()},350)}};boton("Terminar melodía"){premio()}}
 inner class DrawView(private val colorear:Boolean):View(this){private val trazos=mutableListOf<Pair<Float,Float>>();private val paint=Paint(3).apply{color=Color.BLUE;strokeWidth=12f;strokeCap=Paint.Cap.ROUND};private var colorIndex=0;private val colores=intArrayOf(Color.BLUE,Color.RED,Color.GREEN,Color.YELLOW,Color.MAGENTA)
  override fun onDraw(c:Canvas){c.drawColor(Color.WHITE);if(colorear){val p=Paint(3).apply{color=Color.LTGRAY;style=Paint.Style.STROKE;strokeWidth=7f};c.drawCircle(width/2f,height/2f,Math.min(width,height)*0.35f,p)};for((x,y) in trazos)c.drawCircle(x,y,7f,paint)}
  override fun onTouchEvent(e:MotionEvent):Boolean {
   when(e.actionMasked) {
    MotionEvent.ACTION_DOWN -> {
     parent?.requestDisallowInterceptTouchEvent(true)
     trazos.add(e.x to e.y)
     invalidate()
     return true
    }
    MotionEvent.ACTION_MOVE -> {
     parent?.requestDisallowInterceptTouchEvent(true)
     trazos.add(e.x to e.y)
     invalidate()
     return true
    }
    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
     parent?.requestDisallowInterceptTouchEvent(false)
     return true
    }
   }
   return super.onTouchEvent(e)
  }
  fun cambiarColor(){colorIndex=(colorIndex+1)%colores.size;paint.color=colores[colorIndex];invalidate()};fun borrar(){trazos.clear();invalidate()}
 }
}
