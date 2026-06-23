package com.example.stayon.ui.inquilino

import android.Manifest
import android.content.Context.MODE_PRIVATE
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.example.stayon.R
import com.example.stayon.conexion.ApiResponse
import com.example.stayon.conexion.ApiService
import com.example.stayon.conexion.RetrofitClient
import com.example.stayon.conexion.RetrofitClient.retrofitInstance
import com.example.stayon.ui.BienvenidaActivity
import com.example.stayon.ui.propietario.EditarUsuarioActivity
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.FileInputStream
import java.nio.charset.Charset

class PerfilInquilinoFragment : Fragment() {
    private lateinit var imagePerfil: ImageView
    private lateinit var textNombre: TextView
    private lateinit var btnEditar: Button
    private lateinit var btnCerrarSesion: Button
    private val imagenesSeleccionadas: MutableList<File> = mutableListOf()

    private lateinit var textUbicacion: TextView
    private lateinit var bntEditarUbicacion: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onResume() {
        super.onResume()
        cargardatos()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?

    ): View? = inflater.inflate(R.layout.fragment_perfil_inquilino, container, false)

    private val selectImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                handleSelectedImage(uri)
                actualizarimagen()
            } else {
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Usuario")
                    .setMessage("No se selecciono ninguna imagen")
                    .setPositiveButton("Aceptar") { dialog, _ ->
                        dialog.dismiss()
                    }
                    .show()
            }
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        super.onViewCreated(view, savedInstanceState)
        imagePerfil = view.findViewById(R.id.imgPerfil)
        textNombre = view.findViewById(R.id.textNombre)
        btnEditar = view.findViewById(R.id.btnEditar)
        btnCerrarSesion = view.findViewById(R.id.btnCerrarSesion)
        textUbicacion = view.findViewById(R.id.textUbicacion)
        bntEditarUbicacion = view.findViewById(R.id.btnUbicacion)

        cargardatos()

        imagePerfil.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Usuario")
                .setMessage("Agregar una foto de perfil")
                .setPositiveButton("Aceptar") { dialog, _ ->
                    selectImageLauncher.launch("image/*")
                }
                .setNeutralButton("Cancelar") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
        }

        btnEditar.setOnClickListener {
            val intent = Intent(requireContext(), EditarUsuarioActivity::class.java)
            startActivity(intent)
        }

        bntEditarUbicacion.setOnClickListener {
            mostrarDialogEstado()
        }

        btnCerrarSesion.setOnClickListener {
            val sharedPref = requireContext().getSharedPreferences("Sesion", MODE_PRIVATE)
            with(sharedPref.edit()) {
                clear()
                apply()
            }
            val intent = Intent(requireContext(), BienvenidaActivity::class.java)
            startActivity(intent)
            activity?.finish()
        }

    }

    private fun mostrarDialogEstado() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Editar")
            .setMessage("Seleccione el estado y el municipio donde desea buscar, podra cambiarlo en perfil")
            .setView(R.layout.dialog_estado)
            .setPositiveButton("Aceptar", null)
            .setNegativeButton(
                "Cancelar",
                DialogInterface.OnClickListener { dialog, id -> dialog.cancel() })

        val dialog = builder.create()
        dialog.show()

        val dropDownEstados = dialog.findViewById<AutoCompleteTextView>(R.id.autoCompleteEstados)
        val dropDownMunicipios =
            dialog.findViewById<AutoCompleteTextView>(R.id.autoCompleteMunicipios)

        val jsonStr = loadJSONFromAsset("estados_municipios.json")
        if (jsonStr != null) {
            val estadosList = mutableListOf<String>()
            val municipiosMap = mutableMapOf<String, List<String>>()

            val jsonObject = JSONObject(jsonStr)
            val keys = jsonObject.keys()
            while (keys.hasNext()) {
                val estado = keys.next()
                estadosList.add(estado)

                val municipiosArray = jsonObject.getJSONArray(estado)
                val municipios = mutableListOf<String>()
                for (i in 0 until municipiosArray.length()) {
                    municipios.add(municipiosArray.getString(i))
                }
                municipiosMap[estado] = municipios
            }

            val estadoAdapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                estadosList
            )
            dropDownEstados?.setAdapter(estadoAdapter)

            dropDownEstados?.setOnItemClickListener { parent, _, position, _ ->
                val estadoSeleccionado = parent.getItemAtPosition(position).toString()
                val municipios = municipiosMap[estadoSeleccionado] ?: emptyList()
                val municipioAdapter =
                    ArrayAdapter(
                        requireContext(),
                        android.R.layout.simple_dropdown_item_1line,
                        municipios
                    )
                dropDownMunicipios?.setAdapter(municipioAdapter)
                dropDownMunicipios?.setText("")
            }
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                var estado = dropDownEstados?.text.toString()
                var municipios = dropDownMunicipios?.text.toString()

                if (estado.isEmpty() || municipios.isEmpty()) {
                    Toast.makeText(
                        requireContext(),
                        "Por favor, complete todos los campos.",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }
                actualizardato("estado",estado,false)
                actualizardato("municipio",municipios,true)

                cargardatos()
                dialog.dismiss()
            }

        }
    }

    private fun cargardatos() {
        val sharedPref = requireContext().getSharedPreferences("Sesion", MODE_PRIVATE)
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
                        val ruta = usuario?.foto_perfil
                        if (ruta != null) {
                            val baseUrl = "${RetrofitClient.BASE_URLAPI}"
                            val fullImageUrl = baseUrl + ruta
                            Glide.with(requireContext())
                                .load(fullImageUrl)
                                .circleCrop()
                                .into(imagePerfil)
                        }
                        textNombre.text = usuario?.nombre
                        var estado = usuario?.estado
                        var municipio = usuario?.municipio

                        if (!estado.isNullOrEmpty()) {
                            textUbicacion.text = "${estado}, ${municipio}"
                            bntEditarUbicacion.text = "Editar ubicación"
                        }
                    } else {
                        val errorMessage = apiResponse?.success ?: "Error desconocido"
                        Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Error: ${response.message()}",
                        Toast.LENGTH_SHORT
                    ).show()
                    println(response.message())
                }
            }

            override fun onFailure(call: Call<ApiResponse?>?, t: Throwable) {
                Toast.makeText(requireContext(), "Error: " + t.message, Toast.LENGTH_SHORT).show()
                println(t.message)
            }

        })
    }

    private fun actualizarimagen() {
        val sharedPref = requireContext().getSharedPreferences("Sesion", MODE_PRIVATE)
        val idUsuario = sharedPref.getString("id_usuario", null)
        val imagenbase64 = fileToBase64(imagenesSeleccionadas.get(0))

        Log.d("idusuario", idUsuario.toString())
        val apiService = retrofitInstance!!.create(ApiService::class.java)
        val call: Call<ApiResponse> =
            apiService.actualizar_foto_usuario(idUsuario.toString(), imagenbase64.toString())

        call.enqueue(object : Callback<ApiResponse?> {
            override fun onResponse(call: Call<ApiResponse?>, response: Response<ApiResponse?>) {
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == "true") {
                        MaterialAlertDialogBuilder(requireContext())
                            .setTitle("Usuario")
                            .setMessage("La imagen se ha subido correctamente")
                            .setPositiveButton("Aceptar") { dialog, _ ->
                                dialog.dismiss()
                            }
                            .show()
                        cargardatos()
                    } else {
                        val errorMessage = apiResponse?.success ?: "Error desconocido"
                        Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Error: ${response.message()}",
                        Toast.LENGTH_SHORT
                    ).show()
                    println(response.message())
                }
            }

            override fun onFailure(call: Call<ApiResponse?>?, t: Throwable) {
                Toast.makeText(requireContext(), "Error: " + t.message, Toast.LENGTH_SHORT).show()
                println(t.message)
            }

        })
    }

    private fun handleSelectedImage(uri: Uri) {
        imagenesSeleccionadas.clear()
        val file = getFileFromUri(uri)
        file?.let { imagenesSeleccionadas.add(it) }

        Toast.makeText(
            requireContext(),
            "Imagen seleccionada",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun getFileFromUri(uri: Uri): File? {
        return try {
            val file = File.createTempFile("upload_", ".jpg", requireContext().cacheDir)
            val inputStream = requireContext().contentResolver.openInputStream(uri)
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

    private fun loadJSONFromAsset(fileName: String): String? {
        return try {
            val inputStream = requireContext().assets.open(fileName)
            val size = inputStream.available()
            val buffer = ByteArray(size)
            inputStream.read(buffer)
            inputStream.close()
            String(buffer, Charset.forName("UTF-8"))
        } catch (ex: Exception) {
            Log.e("JSONLoadError", "Error al cargar JSON", ex)
            null
        }
    }

    private fun actualizardato(accion: String, nuevoDato: String, notificacion: Boolean) {
        val sharedPref = requireContext().getSharedPreferences("Sesion", MODE_PRIVATE)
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
                        if (notificacion) {
                            MaterialAlertDialogBuilder(requireContext())
                                .setTitle("Usuario")
                                .setMessage("El dato se ha actualizado correctamente")
                                .setPositiveButton("Aceptar") { dialog, _ ->
                                    dialog.dismiss()
                                }
                                .show()
                            cargardatos()
                        }
                    } else {
                        val errorMessage = apiResponse?.success ?: "Error desconocido"
                        Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT)
                            .show()
                    }
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Error: ${response.message()}",
                        Toast.LENGTH_SHORT
                    ).show()
                    println(response.message())
                }
            }

            override fun onFailure(call: Call<ApiResponse?>?, t: Throwable) {
                Toast.makeText(
                    requireContext(),
                    "Error: " + t.message,
                    Toast.LENGTH_SHORT
                ).show()
                println(t.message)
            }

        })
    }
}

