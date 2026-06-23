package com.example.stayon.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.stayon.R
import com.example.stayon.conexion.ApiResponse
import com.example.stayon.conexion.ApiService
import com.example.stayon.conexion.RetrofitClient.retrofitInstance
import com.google.android.material.textfield.TextInputEditText
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RegistroActivity2 : AppCompatActivity() {
    private lateinit var textTelefono: TextInputEditText
    private lateinit var textCorreo: TextInputEditText
    private lateinit var textContrasena: TextInputEditText
    private lateinit var nombre:String
    private lateinit var tipoUsuario:String
    private lateinit var boton_registro:Button
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro2)
        textTelefono=findViewById(R.id.textTelefono)
        textCorreo=findViewById(R.id.textCorreo)
        textContrasena=findViewById(R.id.textContrasena)
        nombre = intent.getStringExtra("nombre").toString()
        tipoUsuario = intent.getStringExtra("tipoUsuario").toString()
        boton_registro=findViewById(R.id.Boton_Finalizar)

        boton_registro.setOnClickListener {
            crearcuenta()
        }

    }

    private fun crearcuenta() {
        var telefono= textTelefono.text.toString().trim()
        var correo=textCorreo.text.toString().trim()
        var contrasena=textContrasena.text.toString().trim()

        if (telefono.isEmpty() || correo.isEmpty()||contrasena.isEmpty() || nombre.isEmpty()|| tipoUsuario.isEmpty()){
            Toast.makeText(this@RegistroActivity2, "Por favor, complete todos los campos.", Toast.LENGTH_SHORT).show()
            return
        }
        if (Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            val apiService = retrofitInstance!!.create(ApiService::class.java)
            val call: Call<ApiResponse> = apiService.crear_usuario(nombre,correo,telefono,contrasena,tipoUsuario)

            call.enqueue(object : Callback<ApiResponse?> {
                override fun onResponse(call: Call<ApiResponse?>, response: Response<ApiResponse?>) {
                    if (response.isSuccessful) {
                        val apiResponse = response.body()
                        if (apiResponse?.success == "true") {
                            Toast.makeText(this@RegistroActivity2, "Cuenta creada exitosamente, inicie sesion", Toast.LENGTH_SHORT).show()
                            val intent= Intent(this@RegistroActivity2,InicioSesionActivity::class.java)
                            startActivity(intent)
                            finish()
                        } else {
                            val errorMessage = apiResponse?.success ?: "Error desconocido"
                            Toast.makeText(this@RegistroActivity2, errorMessage, Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(
                            this@RegistroActivity2,
                            "Error: ${response.message()}",
                            Toast.LENGTH_SHORT
                        ).show()
                        println(response.message())
                    }
                }
                override fun onFailure(call: Call<ApiResponse?>?, t: Throwable) {
                    Toast.makeText(this@RegistroActivity2, "Error: " + t.message, Toast.LENGTH_SHORT).show()
                    println( t.message)
                }

            })

        } else {

            Toast.makeText(this@RegistroActivity2, "Por favor, ingrese un correo valido.", Toast.LENGTH_SHORT).show()

        }
    }
}
