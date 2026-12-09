
package com.example.safariedu

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class PoliticaPrivacidadActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_politica_privacidad)

        val tvPolitica = findViewById<TextView>(
            R.id.tvPolitica
        )

        tvPolitica.text = """
            POLÍTICA DE PRIVACIDAD Y TRATAMIENTO
            DE DATOS PERSONALES

            SAFARI.EDU

            Versión: 1.0
            Fecha: 8 de diciembre de 2026

            RESPONSABLES DEL TRATAMIENTO

            Jhoan Manuel Marenco Rodriguez
            Mariana Barrera Hernández

            Domicilio:
            Barranquilla, Atlántico, Colombia

            Correo electrónico:
            privacidad.safariedu@gmail.com


            1. INTRODUCCIÓN

            Safari.edu es una aplicación educativa
            dirigida a niños, adolescentes y adultos.

            Su finalidad es apoyar el aprendizaje
            mediante juegos, actividades interactivas
            y herramientas educativas.

            Los responsables reconocen la importancia
            de proteger los datos personales de los
            usuarios, conforme a la legislación
            colombiana aplicable.


            2. DATOS PERSONALES RECOPILADOS

            Safari.edu puede recopilar y almacenar:

            - Nombre del usuario.
            - Correo electrónico.
            - Edad.
            - Curso académico, cuando corresponda.
            - Credenciales de autenticación.
            - Puntos y progreso educativo.
            - Logros obtenidos en la aplicación.

            Las contraseñas se almacenan utilizando
            mecanismos de hash y no en texto plano.


            3. FINALIDAD DEL TRATAMIENTO

            Los datos personales se utilizan para:

            - Crear y administrar cuentas.
            - Permitir el inicio de sesión.
            - Guardar el progreso educativo.
            - Registrar puntos y logros.
            - Atender solicitudes de los usuarios.
            - Mantener el funcionamiento y la
              seguridad de Safari.edu.


            4. PROTECCIÓN DE MENORES DE EDAD

            Safari.edu reconoce que los datos
            personales de niños, niñas y adolescentes
            requieren protección especial.

            El tratamiento de estos datos debe
            respetar el interés superior del menor,
            sus derechos fundamentales y las
            disposiciones legales aplicables.

            Antes de habilitar cuentas infantiles
            para uso público, Safari.edu deberá
            implementar un procedimiento de
            autorización parental verificable.

            La simple aceptación de esta política
            no sustituye dicha autorización.


            5. ALMACENAMIENTO Y SEGURIDAD

            Safari.edu utiliza un backend desarrollado
            con Node.js y una base de datos PostgreSQL.

            La infraestructura tecnológica se aloja
            mediante servicios de Render.

            Los responsables deberán implementar
            medidas técnicas y organizativas para
            proteger la información frente a accesos
            no autorizados, pérdida o alteración.

            Ningún sistema informático puede
            garantizar seguridad absoluta.


            6. DERECHOS DE LOS TITULARES

            Los titulares de los datos personales
            y sus representantes legales podrán:

            - Conocer sus datos personales.
            - Solicitar su actualización.
            - Solicitar su rectificación.
            - Consultar el uso de sus datos.
            - Presentar consultas y reclamos.
            - Solicitar la eliminación de sus datos
              cuando corresponda legalmente.
            - Revocar autorizaciones en los casos
              permitidos por la legislación.


            7. CONSULTAS Y RECLAMOS

            Para realizar solicitudes relacionadas
            con el tratamiento de datos personales,
            los usuarios podrán comunicarse al correo:

            privacidad.safariedu@gmail.com

            Los responsables atenderán las solicitudes
            conforme a los procedimientos y plazos
            establecidos por la legislación colombiana.


            8. CONSERVACIÓN DE DATOS

            Los datos personales se conservarán
            durante el tiempo necesario para cumplir
            las finalidades autorizadas y las
            obligaciones legales aplicables.

            Cuando proceda, los titulares podrán
            solicitar su eliminación mediante
            el correo oficial de privacidad.


            9. PROVEEDORES TECNOLÓGICOS

            Safari.edu utiliza servicios tecnológicos
            para alojar su backend y base de datos.

            Antes de la publicación pública deberán
            verificarse las condiciones de tratamiento,
            almacenamiento y transferencia de datos
            aplicables a dichos proveedores.


            10. MODIFICACIONES

            Safari.edu podrá actualizar esta política
            cuando cambien sus funcionalidades,
            procesos de tratamiento o requisitos legales.

            Las modificaciones relevantes serán
            comunicadas mediante los canales disponibles.


            11. CONTACTO

            Aplicación: Safari.edu

            Responsables:
            Jhoan Manuel Marenco Rodriguez
            Mariana Barrera Hernández

            Ciudad:
            Barranquilla, Atlántico, Colombia

            Correo:
            privacidad.safariedu@gmail.com


            IMPORTANTE

            Esta política de privacidad describe 
            cómo Safari.edu recopila, utiliza, 
            almacena y protege los datos personales 
            de sus usuarios.

            Antes del lanzamiento público deben
            completarse los datos de contacto
            requeridos, los períodos de conservación,
            la revisión de proveedores y el mecanismo
            de autorización parental verificable.
        """.trimIndent()
    }
}
