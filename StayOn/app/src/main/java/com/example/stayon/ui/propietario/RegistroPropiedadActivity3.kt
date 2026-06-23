package com.example.stayon.ui.propietario

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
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
import java.io.File
import java.io.FileInputStream

class RegistroPropiedadActivity3 : AppCompatActivity() {

    private lateinit var textCaracteristicas: TextInputEditText
    private lateinit var botonSeleccionarImagenes: Button
    private lateinit var botonFinalizar: Button
    private val imagenesSeleccionadas: MutableList<File> = mutableListOf()

    private val selectImagesLauncher =
        registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
            if (uris.isNotEmpty()) {
                handleSelectedImages(uris)
            } else {
                Toast.makeText(this, "No se seleccionaron imágenes", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro_propiedad3)

        val tipoPropiedad = intent.getStringExtra("tipo-propiedad")
        val tipoOperacion = intent.getStringExtra("tipo-operacion")
        val precio = intent.getStringExtra("precio")
        val estado = intent.getStringExtra("estado")
        val colonia_calle = intent.getStringExtra("colonia_calle")
        val municipio = intent.getStringExtra("municipio")
        val ubicacion = intent.getStringExtra("ubicacion")

        textCaracteristicas = findViewById(R.id.EdittextDetalles)
        botonSeleccionarImagenes = findViewById(R.id.botonSeleccionar)
        botonFinalizar = findViewById(R.id.botonFinalizar)

        botonSeleccionarImagenes.setOnClickListener {
            selectImagesLauncher.launch("image/*")
        }

        botonFinalizar.setOnClickListener {
            finalizar(
                tipoPropiedad,
                tipoOperacion,
                precio,
                estado,
                municipio,
                colonia_calle,
                ubicacion
            )
        }
    }

    private fun finalizar(
        tipoPropiedad: String?,
        tipoOperacion: String?,
        precio: String?,
        estado: String?,
        municipio: String?,
        colonia_calle: String?,
        ubicacion: String?
    ) {
        val sharedPref = getSharedPreferences("Sesion", Context.MODE_PRIVATE)
        val idUsuario = sharedPref.getString("id_usuario", null)

        val caracteristicas = textCaracteristicas.text.toString().trim()
        if (imagenesSeleccionadas.isEmpty()) {
            Toast.makeText(this, "No se seleccionaron imágenes", Toast.LENGTH_SHORT).show()
            return
        }

        if (caracteristicas.isEmpty()) {
            Toast.makeText(this, "Por favor, complete todos los campos.", Toast.LENGTH_SHORT).show()
            return
        }

        val apiService = retrofitInstance!!.create(ApiService::class.java)

        Log.d(
            "InsertarPropiedad",
            "Usuario: $idUsuario, Tipo: $tipoPropiedad, Operación: $tipoOperacion"
        )
        val call: Call<ApiResponse> = apiService.insertar_propiedad(
            idUsuario.toString(),
            tipoPropiedad.toString(),
            tipoOperacion.toString(),
            estado.toString(),
            municipio.toString(),
            colonia_calle.toString(),
            ubicacion.toString(),
            precio.toString(),
            caracteristicas
        )

        call.enqueue(object : Callback<ApiResponse?> {
            override fun onResponse(call: Call<ApiResponse?>, response: Response<ApiResponse?>) {
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == "true") {
                        val idPropiedad = apiResponse.id_propiedad
                        for (imagen in imagenesSeleccionadas) {
                            val base64 = fileToBase64(imagen)
                            val call: Call<ApiResponse> = apiService.insertar_imagen_propiedad(
                                idPropiedad.toString(),
                                base64.toString()
                            )
                            call.enqueue(object : Callback<ApiResponse?> {
                                override fun onResponse(
                                    call: Call<ApiResponse?>,
                                    response: Response<ApiResponse?>
                                ) {
                                    if (!response.isSuccessful) {
                                        Toast.makeText(
                                            this@RegistroPropiedadActivity3,
                                            "Error al subir imagen",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }

                                override fun onFailure(call: Call<ApiResponse?>, t: Throwable) {
                                    Toast.makeText(
                                        this@RegistroPropiedadActivity3,
                                        "Error: ${t.message}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            })
                        }

                        MaterialAlertDialogBuilder(this@RegistroPropiedadActivity3)
                            .setTitle("Registro")
                            .setMessage("La propiedad ha sido agregada correctamente")
                            .setPositiveButton("Aceptar") { dialog, _ ->
                                val intent = Intent(
                                    this@RegistroPropiedadActivity3,
                                    InicioPropietarioActivity::class.java
                                )
                                intent.flags =
                                    Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                startActivity(intent)
                            }
                            .show()
                    } else {
                        Toast.makeText(
                            this@RegistroPropiedadActivity3,
                            apiResponse?.success ?: "Error desconocido",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    Toast.makeText(
                        this@RegistroPropiedadActivity3,
                        "Error: ${response.message()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<ApiResponse?>, t: Throwable) {
                Toast.makeText(
                    this@RegistroPropiedadActivity3,
                    "Error: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun handleSelectedImages(uris: List<Uri>) {
        imagenesSeleccionadas.clear()
        for (uri in uris) {
            val file = getFileFromUri(uri)
            file?.let { imagenesSeleccionadas.add(it) }
        }

        Toast.makeText(
            this,
            "${imagenesSeleccionadas.size} imagen(es) seleccionada(s)",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun getFileFromUri(uri: Uri): File? {
        return try {
            val file = File.createTempFile("upload_", ".jpg", cacheDir)
            val inputStream = contentResolver.openInputStream(uri)
            val outputStream = file.outputStream()
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun fileToBase64(file: File): String? {
        return try {
            val bytes = FileInputStream(file).use { it.readBytes() }
            Base64.encodeToString(bytes, Base64.DEFAULT)
        } catch (e: Exception) {
            Log.e("Error", "No se puede convertir a base64")
            e.printStackTrace()
            null
        }
    }
}
