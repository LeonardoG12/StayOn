package com.example.stayon.ui

import android.content.Context
import android.content.DialogInterface
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.stayon.R
import com.example.stayon.conexion.ApiResponse
import com.example.stayon.conexion.ApiService
import com.example.stayon.conexion.RetrofitClient
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MensajesActivity : AppCompatActivity() {
    private lateinit var imagePerfil: ImageView
    private lateinit var textNombre: TextView
    private lateinit var listView: ListView
    private lateinit var textMensaje: TextInputEditText
    private lateinit var btnEnviar: Button
    private lateinit var btnMenu: ImageButton
    private var idPropiedad = ""
    private lateinit var btnperfil:LinearLayout
    private lateinit var textasignar:TextView
    private var propietario = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mensajes)
        val id_propiedad = intent.getStringExtra("id_propiedad") ?: ""
        val id_receptor = intent.getStringExtra("id_receptor") ?: ""
        propietario = intent.getStringExtra("propietario")?:""

        imagePerfil = findViewById(R.id.imagenPerfil)
        imagePerfil = findViewById(R.id.imagenPerfil)
        textNombre = findViewById(R.id.nombreUsuario)
        listView = findViewById(R.id.chat_list_view)
        textMensaje = findViewById(R.id.textMensaje)
        btnEnviar = findViewById(R.id.btnEnviar)
        btnMenu = findViewById(R.id.btnMenu)
        btnperfil = findViewById(R.id.userInfoLayout)
        textasignar = findViewById(R.id.asignar_propiedad)
        cargardatos(id_receptor)

        if (!id_propiedad.isNullOrEmpty()) {
            textMensaje.setText("Hola estoy interesado en tu propiedad")
            idPropiedad=id_propiedad
        }

        btnEnviar.setOnClickListener {
            enviarMensaje(id_receptor)
        }

        btnMenu.setOnClickListener {
            val popup = PopupMenu(this, it)
            popup.menuInflater.inflate(R.menu.menu_conversacion, popup.menu)
            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.menu_reportar -> {
                        mostrardialogReporte(id_receptor)
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }
        btnperfil.setOnClickListener {

        }
    }

    private fun mostrardialogReporte(id_reportado: String) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Reporte")
            .setMessage("Seleccione el motivo del reporte")
            .setView(R.layout.dialog_reporte_usuario)
            .setPositiveButton("Aceptar", null)
            .setNegativeButton(
                "Cancelar",
                DialogInterface.OnClickListener { dialog, id -> dialog.cancel() })

        val dialog = builder.create()
        dialog.show()
        val dropdownMotivos = dialog.findViewById<AutoCompleteTextView>(R.id.dropdownMotivo)
        val textMotivo = dialog.findViewById<TextInputEditText>(R.id.textMotivo)

        dropdownMotivos?.setOnItemClickListener { parent, view, position, id ->
            val motivo = parent.getItemAtPosition(position).toString()
            if (motivo == "Otro") {
                textMotivo?.visibility = View.VISIBLE
            } else {
                textMotivo?.visibility = View.GONE
            }
        }


        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            var motivo = dropdownMotivos?.text.toString().trim()
            if (motivo == "Otro") {
                motivo = textMotivo?.text.toString().trim()
            }
            if (motivo.isNullOrEmpty()) {
                Toast.makeText(
                    this,
                    "Por favor, complete todos los campos.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            enviarReporte(id_reportado, motivo)

            dialog.dismiss()
        }

    }

    private fun enviarReporte(id_reportado: String, motivo: String) {
        val sharedPref = getSharedPreferences("Sesion", Context.MODE_PRIVATE)
        val idUsuario = sharedPref.getString("id_usuario", null)
        val apiService = RetrofitClient.retrofitInstance?.create(ApiService::class.java)
        if (apiService == null) {
            Toast.makeText(this, "Error al inicializar API Service", Toast.LENGTH_SHORT).show()
            return
        }

        val call: Call<ApiResponse> =
            apiService.enviar_reporte_usuario(idUsuario.toString(), id_reportado, motivo)

        call.enqueue(object : Callback<ApiResponse?> {
            override fun onResponse(call: Call<ApiResponse?>, response: Response<ApiResponse?>) {
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == "true") {
                        MaterialAlertDialogBuilder(this@MensajesActivity)
                            .setTitle("Reporte")
                            .setMessage("El reporte se ha enviado y  se revisara por los administradores del sitio")
                            .setPositiveButton("Aceptar") { dialog, _ ->
                                dialog.dismiss()
                            }
                            .show()
                    }
                } else {

                    Toast.makeText(
                        this@MensajesActivity,
                        "Error al cargar imágenes: ${response.message()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<ApiResponse?>, t: Throwable) {
                Log.e("MiPropiedadActivity", "Error de red al cargar imágenes", t)
                Toast.makeText(
                    this@MensajesActivity,
                    "Error de conexión: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun enviarMensaje(id_receptor: String) {
        val sharedPref = getSharedPreferences("Sesion", Context.MODE_PRIVATE)
        val idUsuario = sharedPref.getString("id_usuario", null)
        val mensaje = textMensaje.text.toString().trim()
        val mensajeFinal = if (!idPropiedad.isNullOrEmpty()) {
            "$mensaje [propiedad:$idPropiedad]"
        } else {
            mensaje
        }

        if (mensaje.isNullOrEmpty()){
            Toast.makeText(this, "Escriba algo en el campo de texto", Toast.LENGTH_SHORT).show()
            return
        }
        val apiService = RetrofitClient.retrofitInstance?.create(ApiService::class.java)
        if (apiService == null) {
            Toast.makeText(this, "Error al inicializar API Service", Toast.LENGTH_SHORT).show()
            return
        }
        val call2: Call<ApiResponse> =
            apiService.enviar_mensaje(idUsuario.toString(), id_receptor,mensajeFinal)

        call2.enqueue(object : Callback<ApiResponse?> {
            override fun onResponse(call: Call<ApiResponse?>, response: Response<ApiResponse?>) {
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == "true") {
                        cargardatos(id_receptor)
                        textMensaje.setText("")
                    } else {
                        Log.d("error", apiResponse?.message.toString())
                    }

                } else {

                    Toast.makeText(
                        this@MensajesActivity,
                        "Error al enviar el mensaje: ${response.message()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<ApiResponse?>, t: Throwable) {
                Log.e("MiPropiedadActivity", "Error de red al cargar el chat", t)
                Toast.makeText(
                    this@MensajesActivity,
                    "Error de conexión: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun cargardatos(id_receptor: String) {
        val sharedPref = getSharedPreferences("Sesion", Context.MODE_PRIVATE)
                val idUsuario = sharedPref.getString("id_usuario", null)
        val apiService = RetrofitClient.retrofitInstance?.create(ApiService::class.java)
        if (apiService == null) {
            Toast.makeText(this, "Error al inicializar API Service", Toast.LENGTH_SHORT).show()
            return
        }
        val call2: Call<ApiResponse> =
            apiService.obtener_mensajes(idUsuario.toString(), id_receptor)

        call2.enqueue(object : Callback<ApiResponse?> {
            override fun onResponse(call: Call<ApiResponse?>, response: Response<ApiResponse?>) {
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == "true") {
                        textNombre.text = apiResponse.usuario?.nombre
                        var foto = apiResponse.usuario?.foto_perfil
                        if (foto.isNullOrEmpty()) {
                            Glide.with(this@MensajesActivity)
                                .load(R.drawable.profile_holder)
                                .circleCrop()
                                .into(imagePerfil)
                        } else {
                            val baseUrl = "${RetrofitClient.BASE_URLAPI}"
                            val fullImageUrl = baseUrl + foto
                            Glide.with(this@MensajesActivity)
                                .load(fullImageUrl)
                                .circleCrop()
                                .into(imagePerfil)
                        }
                        val mensajes = apiResponse.mensajes
                        if (!mensajes.isNullOrEmpty()) {
                            val adapter = adapterMensajes(
                                this@MensajesActivity, mensajes,
                                idUsuario.toString(),
                                propietario
                            )
                            listView.adapter = adapter
                        }

                    } else {
                        Log.d("error", apiResponse?.message.toString())
                    }

                } else {

                    Toast.makeText(
                        this@MensajesActivity,
                        "Error al cargar el chat: ${response.message()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            override fun onFailure(call: Call<ApiResponse?>, t: Throwable) {
                Log.e("MiPropiedadActivity", "Error de red al cargar el chat", t)
                Toast.makeText(
                    this@MensajesActivity,
                    "Error de conexión: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

}