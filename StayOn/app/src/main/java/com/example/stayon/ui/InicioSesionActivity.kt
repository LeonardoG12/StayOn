package com.example.stayon.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.stayon.R
import com.example.stayon.conexion.ApiResponse
import com.example.stayon.conexion.ApiService
import com.example.stayon.conexion.RetrofitClient.retrofitInstance
import com.example.stayon.ui.inquilino.InicioInquilinoActivity
import com.example.stayon.ui.propietario.InicioPropietarioActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class InicioSesionActivity : AppCompatActivity() {
    private lateinit var textcorreo:TextInputEditText
    private lateinit var textcontrasena:TextInputEditText
    private lateinit var botonInicio:Button
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inicio_sesion)
        textcorreo=findViewById(R.id.textCorreo)
        textcontrasena=findViewById(R.id.textContrasena)
        botonInicio=findViewById(R.id.btnInicio)

        botonInicio.setOnClickListener {
            iniciarsesion()
        }
    }

    private fun iniciarsesion() {
        val correo=textcorreo.text.toString().trim()
        val contrasena=textcontrasena.text.toString().trim()

        if (correo.isEmpty() || contrasena.isEmpty()) {
            Toast.makeText(this@InicioSesionActivity, "Por favor, complete todos los campos.", Toast.LENGTH_SHORT).show()
            return
        }
        if (Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            val apiService = retrofitInstance!!.create(ApiService::class.java)
            val call: Call<ApiResponse> = apiService.iniciar_sesion(correo,contrasena)

            call.enqueue(object : Callback<ApiResponse?> {
                override fun onResponse(call: Call<ApiResponse?>, response: Response<ApiResponse?>) {
                    if (response.isSuccessful) {
                        val apiResponse = response.body()
                        if (apiResponse?.success == "true") {
                            val id = apiResponse.id_usuario
                            val tipo_cuenta = apiResponse.tipo_usuario
                            val estado_cuenta = apiResponse.estado_cuenta

                            if (estado_cuenta=="habilitada") {
                                val sharedPref = getSharedPreferences("Sesion", MODE_PRIVATE)
                                with(sharedPref.edit()) {
                                    putString("id_usuario", id)
                                    putString("tipo_usuario", tipo_cuenta)
                                    putBoolean("is_logged_in", true)
                                    putString("estado", "")
                                    putString("municipio", "")
                                    apply()
                                }

                                val intent = if (tipo_cuenta == "propietario") {
                                    Intent(
                                        this@InicioSesionActivity,
                                        InicioPropietarioActivity::class.java
                                    )
                                } else {
                                    Intent(
                                        this@InicioSesionActivity,
                                        InicioInquilinoActivity::class.java
                                    )
                                }
                                startActivity(intent)
                                finish()
                            }else{
                                MaterialAlertDialogBuilder(this@InicioSesionActivity)
                                    .setTitle("Cuenta")
                                    .setMessage("Tu cuenta ha sido desactivada, si crees que es injusto manda un correo a:")
                                    .setPositiveButton("Aceptar") { dialog, _ ->
                                        dialog.dismiss()
                                    }
                                    .show()
                            }

                        } else {
                            val errorMessage = apiResponse?.success ?: "Error desconocido"
                            Toast.makeText(this@InicioSesionActivity, errorMessage, Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(
                            this@InicioSesionActivity,
                            "Error: ${response.message()}",
                            Toast.LENGTH_SHORT
                        ).show()
                        println(response.message())
                    }
                }
                override fun onFailure(call: Call<ApiResponse?>?, t: Throwable) {
                    Toast.makeText(this@InicioSesionActivity, "Error: " + t.message, Toast.LENGTH_SHORT).show()
                    println( t.message)
                }
            })
        } else {

            Toast.makeText(this@InicioSesionActivity, "Por favor, ingrese un correo valido.", Toast.LENGTH_SHORT).show()

        }
    }
}