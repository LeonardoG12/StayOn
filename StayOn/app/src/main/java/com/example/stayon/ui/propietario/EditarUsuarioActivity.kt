package com.example.stayon.ui.propietario

import android.content.DialogInterface
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.stayon.R
import com.example.stayon.conexion.ApiResponse
import com.example.stayon.conexion.ApiService
import com.example.stayon.conexion.RetrofitClient.retrofitInstance
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EditarUsuarioActivity : AppCompatActivity() {

    private lateinit var textNombre: TextView
    private lateinit var textCorreo: TextView
    private lateinit var textTelefono: TextView
    private lateinit var editnombre: ImageView
    private lateinit var editCorreo: ImageView
    private lateinit var editTelefono: ImageView
    private lateinit var btnContrasena: Button


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editar_usuario)
        textNombre = findViewById(R.id.textNombre)
        textCorreo = findViewById(R.id.textCorreo)
        textTelefono = findViewById(R.id.textTelefono)
        editnombre = findViewById(R.id.btn_edit_nombre)
        editCorreo = findViewById(R.id.btn_edit_correo)
        editTelefono = findViewById(R.id.btn_edit_telefono)
        btnContrasena = findViewById(R.id.btn_edit_contrasena)


        cargardatos()

        editnombre.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Usuario")
                .setMessage("Editar el nombre de usuario")
                .setPositiveButton("Aceptar") { dialog, _ ->
                    mostrarDialogNombre();
                }
                .setNeutralButton("Cancelar") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
        }

        editCorreo.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Usuario")
                .setMessage("Editar el correo electronico")
                .setPositiveButton("Aceptar") { dialog, _ ->
                    mostrarDialogCorreo();
                }
                .setNeutralButton("Cancelar") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
        }

        editTelefono.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Usuario")
                .setMessage("Editar el telefono")
                .setPositiveButton("Aceptar") { dialog, _ ->
                    mostrarDialogTelefono();
                }
                .setNeutralButton("Cancelar") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
        }

        btnContrasena.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Usuario")
                .setMessage("Cambiar la contraseña")
                .setPositiveButton("Aceptar") { dialog, _ ->
                    mostrarDialogVerificarContrasena(1);
                }
                .setNeutralButton("Cancelar") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
        }

    }

    private fun mostrarDialogVerificarContrasena(numero:Int) {
        var accion= ""
        if (numero==1){
            accion= "Escriba la contraseña actual"
        }else{
            accion= "Escriba la nueva contraseña"
        }

        val builder = AlertDialog.Builder(this)
        builder.setTitle("Editar")
            .setMessage(accion)
            .setView(R.layout.dialog_contrasena)
            .setPositiveButton("Aceptar", null)
            .setNegativeButton(
                "Cancelar",
                DialogInterface.OnClickListener { dialog, id -> dialog.cancel() })

        val dialog = builder.create()
        dialog.show()
        var dialogContrasena = dialog.findViewById<TextInputEditText>(R.id.dialogContrasena)

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            var contrasena = dialogContrasena?.text.toString()
            if (contrasena.isEmpty()) {
                Toast.makeText(
                    this,
                    "Por favor, complete todos los campos.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }
            if (numero==1){
                verificarcontrasena(contrasena)
            }else{
                actualizardato("contrasena",contrasena)
            }

            dialog.dismiss()
        }
    }

    private fun verificarcontrasena(contrasenaActual: String) {
        val sharedPref = getSharedPreferences("Sesion", MODE_PRIVATE)
        val idUsuario = sharedPref.getString("id_usuario", null)
        Log.d("idusuario", idUsuario.toString())
        val apiService = retrofitInstance!!.create(ApiService::class.java)
        val call: Call<ApiResponse> =
            apiService.editar_datos_usuario(idUsuario.toString(), "verificar_contrasena", contrasenaActual)

        call.enqueue(object : Callback<ApiResponse?> {
            override fun onResponse(call: Call<ApiResponse?>, response: Response<ApiResponse?>) {
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == "true") {
                        mostrarDialogVerificarContrasena(2);
                    } else {
                        MaterialAlertDialogBuilder(this@EditarUsuarioActivity)
                            .setTitle("Usuario")
                            .setMessage("La contraseña es incorrecta")
                            .setPositiveButton("Aceptar") { dialog, _ ->
                                dialog.dismiss()
                            }
                            .show()
                    }
                } else {
                    Toast.makeText(
                        this@EditarUsuarioActivity,
                        "Error: ${response.message()}",
                        Toast.LENGTH_SHORT
                    ).show()
                    println(response.message())
                }
            }

            override fun onFailure(call: Call<ApiResponse?>?, t: Throwable) {
                Toast.makeText(
                    this@EditarUsuarioActivity,
                    "Error: " + t.message,
                    Toast.LENGTH_SHORT
                ).show()
                println(t.message)
            }

        })
    }

    private fun mostrarDialogNombre() {
        val nombre = textNombre.text.toString()

        val builder = AlertDialog.Builder(this)
        builder.setTitle("Editar")
            .setMessage("Escriba el nombre")
            .setView(R.layout.dialog_nombre)
            .setPositiveButton("Aceptar", null)
            .setNegativeButton(
                "Cancelar",
                DialogInterface.OnClickListener { dialog, id -> dialog.cancel() })

        val dialog = builder.create()
        dialog.show()
        var nombreDialog = dialog.findViewById<TextInputEditText>(R.id.dialogNombre)
        nombreDialog?.setText(nombre)

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            var nuevoNombre = nombreDialog?.text.toString()
            if (nuevoNombre.isEmpty()) {
                Toast.makeText(
                    this,
                    "Por favor, complete todos los campos.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }
            actualizardato("nombre", nuevoNombre)
            dialog.dismiss()
        }
    }

    private fun mostrarDialogCorreo() {
        val correo = textCorreo.text.toString()

        val builder = AlertDialog.Builder(this)
        builder.setTitle("Editar")
            .setMessage("Escriba el correo electronico")
            .setView(R.layout.dialog_correo)
            .setPositiveButton("Aceptar", null)
            .setNegativeButton(
                "Cancelar",
                DialogInterface.OnClickListener { dialog, id -> dialog.cancel() })

        val dialog = builder.create()
        dialog.show()
        var correoDialog = dialog.findViewById<TextInputEditText>(R.id.dialogCorreo)
        correoDialog?.setText(correo)

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            var nuevoCorreo = correoDialog?.text.toString()
            if (nuevoCorreo.isEmpty()) {
                Toast.makeText(
                    this,
                    "Por favor, complete todos los campos.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }
            actualizardato("correo", nuevoCorreo)
            dialog.dismiss()
        }

    }

    private fun mostrarDialogTelefono() {
        val telefono = textTelefono.text.toString()

        val builder = AlertDialog.Builder(this)
        builder.setTitle("Editar")
            .setMessage("Escriba el correo electronico")
            .setView(R.layout.dialog_telefono)
            .setPositiveButton("Aceptar", null)
            .setNegativeButton(
                "Cancelar",
                DialogInterface.OnClickListener { dialog, id -> dialog.cancel() })

        val dialog = builder.create()
        dialog.show()
        var telefonoDialog = dialog.findViewById<TextInputEditText>(R.id.dialogTelefono)
        telefonoDialog?.setText(telefono)

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            var nuevoTelefono = telefonoDialog?.text.toString()
            if (nuevoTelefono.isEmpty()) {
                Toast.makeText(
                    this,
                    "Por favor, complete todos los campos.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }
            actualizardato("telefono", nuevoTelefono)
            dialog.dismiss()
        }

    }

    private fun actualizardato(accion: String, nuevoDato: String) {
        val sharedPref = getSharedPreferences("Sesion", MODE_PRIVATE)
        val idUsuario = sharedPref.getString("id_usuario", null)
        Log.d("idusuario", idUsuario.toString())
        val apiService = retrofitInstance!!.create(ApiService::class.java)
        val call: Call<ApiResponse> =
            apiService.editar_datos_usuario(idUsuario.toString(), accion, nuevoDato)

        call.enqueue(object : Callback<ApiResponse?> {
            override fun onResponse(call: Call<ApiResponse?>, response: Response<ApiResponse?>) {
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == "true") {
                        MaterialAlertDialogBuilder(this@EditarUsuarioActivity)
                            .setTitle("Usuario")
                            .setMessage("El dato se ha actualizado correctamente")
                            .setPositiveButton("Aceptar") { dialog, _ ->
                                dialog.dismiss()
                            }
                            .show()
                        cargardatos()
                    } else {
                        val errorMessage = apiResponse?.success ?: "Error desconocido"
                        Toast.makeText(this@EditarUsuarioActivity, errorMessage, Toast.LENGTH_SHORT)
                            .show()
                    }
                } else {
                    Toast.makeText(
                        this@EditarUsuarioActivity,
                        "Error: ${response.message()}",
                        Toast.LENGTH_SHORT
                    ).show()
                    println(response.message())
                }
            }

            override fun onFailure(call: Call<ApiResponse?>?, t: Throwable) {
                Toast.makeText(
                    this@EditarUsuarioActivity,
                    "Error: " + t.message,
                    Toast.LENGTH_SHORT
                ).show()
                println(t.message)
            }

        })
    }

    private fun cargardatos() {
        val sharedPref = getSharedPreferences("Sesion", MODE_PRIVATE)
        val idUsuario = sharedPref.getString("id_usuario", null)
        Log.d("idusuario", idUsuario.toString())
        val apiService = retrofitInstance!!.create(ApiService::class.java)
        val call: Call<ApiResponse> = apiService.obtener_usuario(idUsuario.toString())

        call.enqueue(object : Callback<ApiResponse?> {
            override fun onResponse(call: Call<ApiResponse?>, response: Response<ApiResponse?>) {
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == "true") {
                        var usuario = apiResponse.usuario
                        textNombre.text = usuario?.nombre
                        textCorreo.text = usuario?.correo
                        textTelefono.text = usuario?.telefono
                    } else {
                        val errorMessage = apiResponse?.success ?: "Error desconocido"
                        Toast.makeText(this@EditarUsuarioActivity, errorMessage, Toast.LENGTH_SHORT)
                            .show()
                    }
                } else {
                    Toast.makeText(
                        this@EditarUsuarioActivity,
                        "Error: ${response.message()}",
                        Toast.LENGTH_SHORT
                    ).show()
                    println(response.message())
                }
            }

            override fun onFailure(call: Call<ApiResponse?>?, t: Throwable) {
                Toast.makeText(
                    this@EditarUsuarioActivity,
                    "Error: " + t.message,
                    Toast.LENGTH_SHORT
                ).show()
                println(t.message)
            }

        })
    }

}