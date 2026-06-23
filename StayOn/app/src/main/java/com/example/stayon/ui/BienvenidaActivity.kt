package com.example.stayon.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.stayon.R
import com.example.stayon.ui.inquilino.InicioInquilinoActivity
import com.example.stayon.ui.propietario.InicioPropietarioActivity

class BienvenidaActivity  : AppCompatActivity() {
private lateinit var boton_iniciosesion:Button
private lateinit var boton_registro:Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.bienvenida_activity)
        boton_iniciosesion= findViewById(R.id.boton_iniciosesion)
        boton_registro= findViewById(R.id.boton_registro)
        val sharedPref = getSharedPreferences("Sesion", MODE_PRIVATE)
        val isLoggedIn = sharedPref.getBoolean("is_logged_in", false)

        if (isLoggedIn) {
            val tipoCuenta = sharedPref.getString("tipo_usuario", "")
            val intent = if (tipoCuenta == "propietario") {
                Intent(this@BienvenidaActivity, InicioPropietarioActivity::class.java)
            } else {
                Intent(this@BienvenidaActivity, InicioInquilinoActivity::class.java)
            }
            startActivity(intent)
            finish()
        }

        boton_iniciosesion.setOnClickListener{
            val intent= Intent(this@BienvenidaActivity,InicioSesionActivity::class.java)
            startActivity(intent)
        }
        boton_registro.setOnClickListener{
            val intent= Intent(this@BienvenidaActivity,RegistroActivity1::class.java)
            startActivity(intent)
        }

    }
}