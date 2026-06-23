package com.example.stayon.ui


import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.stayon.R
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout


class RegistroActivity1 : AppCompatActivity() {
    private lateinit var boton_siguiente: Button
    private lateinit var text_nombre:TextInputEditText
    private lateinit var text_tipoUsuario:AutoCompleteTextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro1)
        boton_siguiente=findViewById(R.id.Boton_Siguiente)
        text_nombre=findViewById(R.id.textNombre)
        text_tipoUsuario=findViewById(R.id.DropDown_TipoUsuario)
        boton_siguiente.setOnClickListener {
            siguiente()
        }

    }

    private fun siguiente() {
        var nombre=text_nombre.text.toString().trim()
        var tipoUsuario=text_tipoUsuario.text.toString().trim()

        if(nombre.isEmpty() || tipoUsuario.isEmpty()){
            Toast.makeText(this@RegistroActivity1, "Por favor, complete todos los campos.", Toast.LENGTH_SHORT).show()
            return
        }
        if(tipoUsuario!="Propietario"){
            tipoUsuario="inquilino"
        }else{
            tipoUsuario="propietario"
        }
        val intent = Intent(this@RegistroActivity1, RegistroActivity2::class.java)
        intent.putExtra("nombre", nombre)
        intent.putExtra("tipoUsuario", tipoUsuario)
        startActivity(intent)
    }
}