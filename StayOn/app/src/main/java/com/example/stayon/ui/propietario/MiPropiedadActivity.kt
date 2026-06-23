package com.example.stayon.ui.propietario

import android.Manifest
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.InputFilter
import android.util.Base64
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.example.stayon.R
import com.example.stayon.conexion.ApiResponse
import com.example.stayon.conexion.ApiService
import com.example.stayon.conexion.Conversacion
import com.example.stayon.conexion.RetrofitClient
import com.example.stayon.conexion.RetrofitClient.retrofitInstance
import com.example.stayon.ui.MensajesActivity
import com.example.stayon.ui.inquilino.adapterConversaciones
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.nio.charset.Charset
import java.text.NumberFormat
import java.util.Locale

class MiPropiedadActivity : AppCompatActivity() {

    private lateinit var carouselRecyclerView: RecyclerView
    private var numeroImagenes: Int = 0
    private lateinit var carouselAdapter: adapterimagenmipropiedad
    private lateinit var textTipoOperacion: TextView
    private lateinit var textTipoPropiedad: TextView
    private lateinit var textColonia: TextView
    private lateinit var textEstado: TextView
    private lateinit var ubicacion: String
    private lateinit var btnVisible: Button
    private lateinit var btnVerMapa: Button
    private lateinit var texttPrecio: TextView
    private lateinit var textCaracteristicas: TextView
    private lateinit var btnImagenes: Button
    private lateinit var textNoImagenes: TextView
    private lateinit var editTipoPropiedad: ImageView
    private lateinit var editTipoOperacion: ImageView
    private lateinit var editEstado: ImageView
    private lateinit var editColonia: ImageView
    private lateinit var editUbicacion: ImageView
    private lateinit var editPrecio: ImageView
    private lateinit var editCaracteristicas: ImageView
    private lateinit var btneliminarPropiedad: Button
    private lateinit var btnOcupacion: Button
    private lateinit var id_pr: String
    private val imagenesSeleccionadas = mutableListOf<Uri>()
    private var personas_conversaciones: MutableList<Conversacion> = mutableListOf()


    private val selectImagesLauncher =
        registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
            if (uris.isNullOrEmpty()) {
                Toast.makeText(this, "No se seleccionaron imágenes", Toast.LENGTH_SHORT).show()
                MaterialAlertDialogBuilder(this@MiPropiedadActivity)
                    .setTitle("Subida de imágenes")
                    .setMessage("No se seleccionaron imagenes")
                    .setPositiveButton("Aceptar") { dialog, _ ->

                    }
                    .show()
            } else {
                imagenesSeleccionadas.clear()
                imagenesSeleccionadas.addAll(uris)
                val total = imagenesSeleccionadas.size
                var subidasCompletadas = 0

                MaterialAlertDialogBuilder(this@MiPropiedadActivity)
                    .setTitle("Subida de imágenes")
                    .setMessage("¿Desea subir las imágenes seleccionadas?")
                    .setPositiveButton("Aceptar") { dialog, _ ->
                        val apiService = retrofitInstance!!.create(ApiService::class.java)
                        for (imagen in imagenesSeleccionadas) {
                            val base64 = fileToBase64(imagen)
                            val call: Call<ApiResponse> = apiService.insertar_imagen_propiedad(
                                id_pr,
                                base64
                            )
                            call.enqueue(object : Callback<ApiResponse?> {
                                override fun onResponse(
                                    call: Call<ApiResponse?>,
                                    response: Response<ApiResponse?>
                                ) {
                                    if (response.isSuccessful) {
                                        val apiResponse = response.body()
                                        if (apiResponse?.success == "true") {
                                            subidasCompletadas++
                                            verificarSubidasCompletadas()
                                        } else {
                                            subidasCompletadas++
                                            verificarSubidasCompletadas()
                                            Toast.makeText(
                                                this@MiPropiedadActivity,
                                                "Error al subir imagen",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                }

                                override fun onFailure(call: Call<ApiResponse?>, t: Throwable) {
                                    Toast.makeText(
                                        this@MiPropiedadActivity,
                                        "Error: ${t.message}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }

                                fun verificarSubidasCompletadas() {
                                    if (subidasCompletadas == total) {
                                        cargardatos(id_pr)
                                    }
                                }
                            })
                        }

                    }
                    .setNeutralButton("Cancelar", null)
                    .show()
            }
        }


    private val autoScrollHandler = Handler(Looper.getMainLooper())
    private val autoScrollRunnable = object : Runnable {
        override fun run() {
            scrollToNextItem()
            autoScrollHandler.postDelayed(this, AUTO_SCROLL_DELAY)
        }
    }

    private var currentCarouselPosition = 0
    private val AUTO_SCROLL_DELAY = 4000L

    override fun onResume() {
        super.onResume()
        Log.d("carga de datos n",id_pr)
        cargardatos(id_pr)
        cargarOcupacion(id_pr)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mi_propiedad)

        val id_propiedad = intent.getStringExtra("id_propiedad") ?: ""
        id_pr = id_propiedad
        if (id_propiedad.isEmpty()) {
            Toast.makeText(this, "ID de propiedad no encontrado", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        carouselRecyclerView = findViewById(R.id.carouselRecyclerView)
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        carouselRecyclerView.layoutManager = layoutManager

        carouselAdapter = adapterimagenmipropiedad(emptyList()) { imagenId ->
            if (btnVisible.text == "Activar publicacion") {
                eliminarImagnen(id_propiedad, imagenId)
            } else {
                MaterialAlertDialogBuilder(this@MiPropiedadActivity)
                    .setTitle("Propiedad")
                    .setMessage("La publicacion se ocultara a otros usuarios para eliminar imagenes de la propiedad")
                    .setPositiveButton("Aceptar") { dialog, _ ->
                        desactivarPublicacion(id_propiedad, false)
                        eliminarImagnen(id_propiedad, imagenId)
                    }
                    .setNeutralButton("Cancelar") { dialog, _ ->

                    }
                    .show()
            }
        }

        carouselRecyclerView.adapter = carouselAdapter
        PagerSnapHelper().attachToRecyclerView(carouselRecyclerView)
        textTipoOperacion = findViewById(R.id.tipo_operacion)
        textTipoPropiedad = findViewById(R.id.tipo_propiedad)
        textEstado = findViewById(R.id.estado)
        textColonia = findViewById(R.id.colonia_calle)
        btnVerMapa = findViewById(R.id.ubicacion)
        texttPrecio = findViewById(R.id.precio)
        textCaracteristicas = findViewById(R.id.caracteristicas)
        btnVisible = findViewById(R.id.visible)
        btnImagenes = findViewById(R.id.agregarImagenes)
        textNoImagenes = findViewById(R.id.noImagenes)
        editTipoPropiedad = findViewById(R.id.btn_edit_tipo_propiedad)
        editTipoOperacion = findViewById(R.id.btn_edit_tipo_operacion)
        editEstado = findViewById(R.id.btn_edit_estado)
        editUbicacion = findViewById(R.id.btn_edit_ubicacion)
        editColonia = findViewById(R.id.btn_edit_colonia)
        editPrecio = findViewById(R.id.btn_edit_precio)
        btnOcupacion = findViewById(R.id.btnOcupacion)
        editCaracteristicas = findViewById(R.id.btn_edit_caracteristicas)
        btneliminarPropiedad = findViewById(R.id.eliminarPropiedad)

        cargardatos(id_propiedad)
        cargarOcupacion(id_propiedad)


        btnVerMapa.setOnClickListener {
            val gmmIntentUri = Uri.parse("geo:$ubicacion?q=$ubicacion")
            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
            mapIntent.setPackage("com.google.android.apps.maps")

            if (mapIntent.resolveActivity(packageManager) != null) {
                startActivity(mapIntent)
            } else {
                val browserUri = Uri.parse("https://www.google.com/maps?q=$ubicacion")
                val browserIntent = Intent(Intent.ACTION_VIEW, browserUri)
                startActivity(browserIntent)
            }
        }

        btnVisible.setOnClickListener {
            if (btnVisible.text == "Activar publicacion") {
                if (numeroImagenes >= 1) {
                    val apiService = retrofitInstance!!.create(ApiService::class.java)
                    val call: Call<ApiResponse> =
                        apiService.editar_detalle_propiedad(id_propiedad, "visible", "si")

                    call.enqueue(object : Callback<ApiResponse?> {
                        override fun onResponse(
                            call: Call<ApiResponse?>,
                            response: Response<ApiResponse?>
                        ) {
                            if (response.isSuccessful) {
                                val apiResponse = response.body()
                                if (apiResponse?.success == "true") {
                                    MaterialAlertDialogBuilder(this@MiPropiedadActivity)
                                        .setTitle("Registro")
                                        .setMessage("La publicacion es visible ahora para otros usuarios")
                                        .setPositiveButton("Aceptar") { dialog, _ ->
                                            cargardatos(id_propiedad)
                                        }
                                        .show()
                                } else {
                                    Toast.makeText(
                                        this@MiPropiedadActivity,
                                        "Error: ${apiResponse?.message}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            } else {
                                Toast.makeText(
                                    this@MiPropiedadActivity,
                                    "Error: ${response.message()}",
                                    Toast.LENGTH_SHORT
                                ).show()
                                println(response.message())
                            }
                        }

                        override fun onFailure(call: Call<ApiResponse?>?, t: Throwable) {
                            Toast.makeText(
                                this@MiPropiedadActivity,
                                "Error: " + t.message,
                                Toast.LENGTH_SHORT
                            ).show()
                            println(t.message)
                        }

                    })
                } else {
                    MaterialAlertDialogBuilder(this@MiPropiedadActivity)
                        .setTitle("Registro")
                        .setMessage("Para hacer visible la publicacion a otros usuarios la propiedad debe tener al menos una imagen")
                        .setPositiveButton("Aceptar") { dialog, _ ->
                            cargardatos(id_propiedad)
                        }
                        .show()
                }
            } else {
                desactivarPublicacion(id_propiedad, true)
            }
        }

        btnImagenes.setOnClickListener {
            if (btnVisible.text == "Activar publicacion") {
                selectImagesLauncher.launch("image/*")
            } else {
                MaterialAlertDialogBuilder(this@MiPropiedadActivity)
                    .setTitle("Propiedad")
                    .setMessage("La publicacion se ocultara a otros usuarios para agregar nuevas imagenes")
                    .setPositiveButton("Aceptar") { dialog, _ ->
                        desactivarPublicacion(id_propiedad, false)
                        selectImagesLauncher.launch("image/*")
                    }
                    .setNeutralButton("Cancelar") { dialog, _ ->

                    }
                    .show()
            }
        }

        editTipoPropiedad.setOnClickListener {
            if (btnVisible.text == "Activar publicacion") {
                mostrarDialogTipoPropiedad(id_propiedad)
            } else {
                MaterialAlertDialogBuilder(this@MiPropiedadActivity)
                    .setTitle("Propiedad")
                    .setMessage("La publicacion se ocultara a otros usuarios para editar los detalles de la propiedad")
                    .setPositiveButton("Aceptar") { dialog, _ ->
                        desactivarPublicacion(id_propiedad, false)
                        mostrarDialogTipoPropiedad(id_propiedad)
                    }
                    .setNeutralButton("Cancelar") { dialog, _ ->

                    }
                    .show()
            }
        }

        editTipoOperacion.setOnClickListener {
            if (btnVisible.text == "Activar publicacion") {
                mostrarDialogTipoOperacion(id_propiedad)
            } else {
                MaterialAlertDialogBuilder(this@MiPropiedadActivity)
                    .setTitle("Propiedad")
                    .setMessage("La publicacion se ocultara a otros usuarios para editar los detalles de la propiedad")
                    .setPositiveButton("Aceptar") { dialog, _ ->
                        desactivarPublicacion(id_propiedad, false)
                        mostrarDialogTipoOperacion(id_propiedad)
                    }
                    .setNeutralButton("Cancelar") { dialog, _ ->

                    }
                    .show()
            }
        }

        editEstado.setOnClickListener {
            if (btnVisible.text == "Activar publicacion") {
                mostrarDialogEstado(id_propiedad)
            } else {
                MaterialAlertDialogBuilder(this@MiPropiedadActivity)
                    .setTitle("Propiedad")
                    .setMessage("La publicacion se ocultara a otros usuarios para editar los detalles de la propiedad")
                    .setPositiveButton("Aceptar") { dialog, _ ->
                        desactivarPublicacion(id_propiedad, false)
                        mostrarDialogEstado(id_propiedad)
                    }
                    .setNeutralButton("Cancelar") { dialog, _ ->

                    }
                    .show()
            }
        }

        editColonia.setOnClickListener {
            if (btnVisible.text == "Activar publicacion") {
                mostrarDialogColonia(id_propiedad)
            } else {
                MaterialAlertDialogBuilder(this@MiPropiedadActivity)
                    .setTitle("Propiedad")
                    .setMessage("La publicacion se ocultara a otros usuarios para editar los detalles de la propiedad")
                    .setPositiveButton("Aceptar") { dialog, _ ->
                        desactivarPublicacion(id_propiedad, false)
                        mostrarDialogColonia(id_propiedad)
                    }
                    .setNeutralButton("Cancelar") { dialog, _ ->

                    }
                    .show()
            }
        }

        editUbicacion.setOnClickListener {
            if (btnVisible.text == "Activar publicacion") {
                mostrarDialogUbicacion(id_propiedad)
            } else {
                MaterialAlertDialogBuilder(this@MiPropiedadActivity)
                    .setTitle("Propiedad")
                    .setMessage("La publicacion se ocultara a otros usuarios para editar los detalles de la propiedad")
                    .setPositiveButton("Aceptar") { dialog, _ ->
                        desactivarPublicacion(id_propiedad, false)
                        mostrarDialogUbicacion(id_propiedad)
                    }
                    .setNeutralButton("Cancelar") { dialog, _ ->

                    }
                    .show()
            }
        }

        editPrecio.setOnClickListener {
            if (btnVisible.text == "Activar publicacion") {
                mostrarDialogPrecio(id_propiedad)
            } else {
                MaterialAlertDialogBuilder(this@MiPropiedadActivity)
                    .setTitle("Propiedad")
                    .setMessage("La publicacion se ocultara a otros usuarios para editar los detalles de la propiedad")
                    .setPositiveButton("Aceptar") { dialog, _ ->
                        desactivarPublicacion(id_propiedad, false)
                        mostrarDialogPrecio(id_propiedad)
                    }
                    .setNeutralButton("Cancelar") { dialog, _ ->

                    }
                    .show()
            }
        }

        editCaracteristicas.setOnClickListener {
            val caracteristicas = textCaracteristicas.text.toString()
            if (btnVisible.text == "Activar publicacion") {
                mostrarDialogCaracteristicas(id_propiedad, caracteristicas)
            } else {
                MaterialAlertDialogBuilder(this@MiPropiedadActivity)
                    .setTitle("Propiedad")
                    .setMessage("La publicacion se ocultara a otros usuarios para editar los detalles de la propiedad")
                    .setPositiveButton("Aceptar") { dialog, _ ->
                        desactivarPublicacion(id_propiedad, false)
                        mostrarDialogCaracteristicas(id_propiedad, caracteristicas)
                    }
                    .setNeutralButton("Cancelar") { dialog, _ ->

                    }
                    .show()
            }
        }

        btneliminarPropiedad.setOnClickListener {
            eliminarpropiedad(id_propiedad)
        }

        btnOcupacion.setOnClickListener {
            if (btnOcupacion.text == "Asignar ocupacion") {
                cargarConversaciones(id_propiedad)
            } else {
                val intent = Intent(this, DetallesOcupacionActivity::class.java)
                intent.putExtra("id_propiedad", id_propiedad)
                startActivity(intent)
            }
        }
    }

    private fun mostrarDialogAsignarOcupacion(id_propiedad: String) {
        val inflater = layoutInflater
        val view = inflater.inflate(R.layout.dialog_ocupacion, null)

        val autocompletetextConversacion =
            view.findViewById<AutoCompleteTextView>(R.id.autoCompleteusuario)

        val nombreConversacionMap = personas_conversaciones.associateBy { it.nombre }
        val nombres = nombreConversacionMap.keys.toList()
        val editDiaPago = view.findViewById<TextInputEditText>(R.id.editDiaPago)

        val filter = InputFilter { source, start, end, dest, dstart, dend ->
            val nuevoTexto = (dest.substring(0, dstart) + source + dest.substring(dend))
            val numero = nuevoTexto.toIntOrNull()

            if (numero != null && numero in 1..28) {
                null
            } else {
                ""
            }
        }

        editDiaPago.filters = arrayOf(filter)


        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, nombres)
        autocompletetextConversacion.setAdapter(adapter)

        val builder = AlertDialog.Builder(this)
        builder.setTitle("Asignar ocupación")
            .setMessage("Seleccione el usuario que ocupará la casa")
            .setView(view)
            .setPositiveButton("Aceptar", null)
            .setNegativeButton("Cancelar") { dialog, _ -> dialog.cancel() }

        val dialog = builder.create()
        dialog.show()


        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val nombreSeleccionado = autocompletetextConversacion.text.toString()

            val conversacionSeleccionada = nombreConversacionMap[nombreSeleccionado]
            val usuarioIdSeleccionado = conversacionSeleccionada?.usuario_id

            if (usuarioIdSeleccionado != null) {
                Log.d("AutoComplete", "ID seleccionado: $usuarioIdSeleccionado")
                val diaPagoTexto = editDiaPago.text.toString()
                val diaPago = diaPagoTexto.toIntOrNull()

                if (diaPago == null || diaPago !in 1..28) {
                    editDiaPago.error = "El día debe estar entre 1 y 28"
                    return@setOnClickListener
                }
                asignarPropiedad(id_propiedad, usuarioIdSeleccionado, diaPago)
                dialog.dismiss()
            } else {
                autocompletetextConversacion.error = "Seleccione un usuario válido"
            }
        }
    }

    private fun asignarPropiedad(idPropiedad: String, usuarioIdSeleccionado: String, diaPago: Int) {
        val apiService = retrofitInstance!!.create(ApiService::class.java)
        val call: Call<ApiResponse> =
            apiService.insertar_ocupacion(idPropiedad, usuarioIdSeleccionado, diaPago.toString())

        call.enqueue(object : Callback<ApiResponse?> {
            override fun onResponse(
                call: Call<ApiResponse?>,
                response: Response<ApiResponse?>
            ) {
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == "true") {
                        MaterialAlertDialogBuilder(this@MiPropiedadActivity)
                            .setTitle("Propiedad")
                            .setMessage("Se ha asignado la propiedad correctamente")
                            .setPositiveButton("Aceptar") { dialog, _ ->
                                cargardatos(idPropiedad)
                                cargarOcupacion(idPropiedad)
                            }
                            .show()
                    } else {
                        Toast.makeText(
                            this@MiPropiedadActivity,
                            "Error: ${apiResponse?.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    Toast.makeText(
                        this@MiPropiedadActivity,
                        "Error: ${response.message()}",
                        Toast.LENGTH_SHORT
                    ).show()
                    println(response.message())
                }
            }

            override fun onFailure(call: Call<ApiResponse?>?, t: Throwable) {
                Toast.makeText(
                    this@MiPropiedadActivity,
                    "Error: 1" + t.message,
                    Toast.LENGTH_SHORT
                ).show()
                println(t.message)
            }

        })
    }

    private fun cargarConversaciones(id_propiedad: String) {
        val sharedPref = getSharedPreferences("Sesion", Context.MODE_PRIVATE)
        val idUsuario = sharedPref.getString("id_usuario", null)
        val apiService = RetrofitClient.retrofitInstance?.create(ApiService::class.java)
        if (apiService == null) {
            Toast.makeText(this, "Error al inicializar API Service", Toast.LENGTH_SHORT)
                .show()
            return
        }
        val call2: Call<ApiResponse> =
            apiService.obtener_conversaciones(idUsuario.toString())

        call2.enqueue(object : Callback<ApiResponse?> {
            override fun onResponse(call: Call<ApiResponse?>, response: Response<ApiResponse?>) {
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == "true") {
                        var listaConversaciones = apiResponse.conversaciones
                        if (listaConversaciones != null) {
                            personas_conversaciones = listaConversaciones
                        }
                        mostrarDialogAsignarOcupacion(id_propiedad)
                    } else {
                        Log.d("error", apiResponse?.message.toString())
                    }

                } else {

                    Toast.makeText(
                        this@MiPropiedadActivity,
                        "Error al enviar el mensaje: ${response.message()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<ApiResponse?>, t: Throwable) {
                Log.e("MiPropiedadActivity", "Error de red al cargar el chat", t)
                Toast.makeText(
                    this@MiPropiedadActivity,
                    "Error de conexión: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun cargarOcupacion(id_propiedad: String) {
        val apiService = RetrofitClient.retrofitInstance?.create(ApiService::class.java)
        if (apiService == null) {
            Toast.makeText(this, "Error al inicializar API Service", Toast.LENGTH_SHORT).show()
            return
        }
        val call: Call<ApiResponse> = apiService.verificar_ocupacion(id_propiedad)
        call.enqueue(object : Callback<ApiResponse?> {
            override fun onResponse(call: Call<ApiResponse?>, response: Response<ApiResponse?>) {
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == "true") {
                        if (apiResponse.ocupada == "true") {
                            btnOcupacion.text = "Ver detalles ocupacion"
                        }else{
                            btnOcupacion.text = "Asignar ocupacion"
                        }
                    } else {
                        Log.d("sucess", "false")
                    }
                } else {

                    Toast.makeText(
                        this@MiPropiedadActivity,
                        "Error al cargar imágenes: ${response.message()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<ApiResponse?>, t: Throwable) {
                Log.e("MiPropiedadActivity", "Error de red al cargar imágenes", t)
                Toast.makeText(
                    this@MiPropiedadActivity,
                    "Error de conexión: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun mostrarDialogColonia(id_propiedad: String) {

        val builder = AlertDialog.Builder(this)
        builder.setTitle("Editar")
            .setMessage("Escriba la colonia y la calle de su propiedad")
            .setView(R.layout.dialog_colonia)
            .setPositiveButton("Aceptar", null)
            .setNegativeButton(
                "Cancelar",
                DialogInterface.OnClickListener { dialog, id -> dialog.cancel() })

        val dialog = builder.create()
        dialog.show()

        val textcolonia = dialog.findViewById<TextInputEditText>(R.id.EditColoniaCalle)

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val colonia = textcolonia?.text.toString().trim()

            if (colonia.isEmpty()) {
                Toast.makeText(
                    this,
                    "Por favor, complete todos los campos.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            actualizarDato(id_propiedad, "colonia_calle", colonia)
            dialog.dismiss()
        }


    }

    private fun eliminarpropiedad(id_propiedad: String) {
        MaterialAlertDialogBuilder(this@MiPropiedadActivity)
            .setTitle("Propiedad")
            .setMessage("¿Seguro que desea eliminar la propiedad?")
            .setPositiveButton("Aceptar") { dialog, _ ->

                val apiService = retrofitInstance!!.create(ApiService::class.java)
                val call: Call<ApiResponse> =
                    apiService.eliminarpropiedad(id_propiedad)

                call.enqueue(object : Callback<ApiResponse?> {
                    override fun onResponse(
                        call: Call<ApiResponse?>,
                        response: Response<ApiResponse?>
                    ) {
                        if (response.isSuccessful) {
                            val apiResponse = response.body()
                            if (apiResponse?.success == "true") {
                                finish()
                            } else {
                                Toast.makeText(
                                    this@MiPropiedadActivity,
                                    "Error: ${apiResponse?.message}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        } else {
                            Toast.makeText(
                                this@MiPropiedadActivity,
                                "Error: ${response.message()}",
                                Toast.LENGTH_SHORT
                            ).show()
                            println(response.message())
                        }
                    }

                    override fun onFailure(call: Call<ApiResponse?>?, t: Throwable) {
                        Toast.makeText(
                            this@MiPropiedadActivity,
                            "Error: " + t.message,
                            Toast.LENGTH_SHORT
                        ).show()
                        println(t.message)
                    }
                })
            }
            .setNeutralButton("Cancelar") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun eliminarImagnen(id_propiedad: String, id_imagen: String) {
        MaterialAlertDialogBuilder(this@MiPropiedadActivity)
            .setTitle("Eliminar")
            .setMessage("¿Desea eliminar la imagen seleccionada?")
            .setPositiveButton("Aceptar") { dialog, _ ->
                val apiService = retrofitInstance!!.create(ApiService::class.java)
                val call: Call<ApiResponse> = apiService.editar_detalle_propiedad(
                    id_propiedad,
                    "eliminar_imagen",
                    id_imagen
                )
                call.enqueue(object : Callback<ApiResponse?> {
                    override fun onResponse(
                        call: Call<ApiResponse?>,
                        response: Response<ApiResponse?>
                    ) {
                        if (response.isSuccessful) {
                            val apiResponse = response.body()
                            if (apiResponse?.success == "true") {
                                cargardatos(id_propiedad)
                            } else {
                                Toast.makeText(
                                    this@MiPropiedadActivity,
                                    "Error: ${apiResponse?.message}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        } else {
                            Toast.makeText(
                                this@MiPropiedadActivity,
                                "Error: ${response.message()}",
                                Toast.LENGTH_SHORT
                            ).show()
                            println(response.message())
                        }
                    }

                    override fun onFailure(call: Call<ApiResponse?>?, t: Throwable) {
                        Toast.makeText(
                            this@MiPropiedadActivity,
                            "Error: " + t.message,
                            Toast.LENGTH_SHORT
                        ).show()
                        println(t.message)
                    }

                })
            }
            .setNeutralButton("Cancelar") { dialog, which ->
            }
            .show()
    }

    private fun mostrarDialogCaracteristicas(
        id_propiedad: String,
        caracteristicas_actuales: String
    ) {

        val builder = AlertDialog.Builder(this)
        val dialogLayout = layoutInflater.inflate(R.layout.dialog_caracteristicas, null)

        builder.setTitle("Editar")
            .setMessage("Escriba las caracteristicas de su propiedad")
            .setView(dialogLayout) // Usa el layout inflado
            .setPositiveButton("Aceptar", null)
            .setNegativeButton("Cancelar") { dialog, _ -> dialog.cancel() }

        val dialog = builder.create()

        val textCaracteristicas =
            dialogLayout.findViewById<TextInputEditText>(R.id.EdittextDetalles)

        textCaracteristicas?.setText(caracteristicas_actuales)

        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val caracteristicas = textCaracteristicas?.text.toString()

            if (caracteristicas.isEmpty()) {
                Toast.makeText(
                    this,
                    "Por favor, complete todos los campos.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            } else {
                actualizarDato(id_propiedad, "caracteristicas", caracteristicas)
                dialog.dismiss()
            }
        }
    }

    private fun mostrarDialogPrecio(id_propiedad: String) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Editar")
            .setMessage("Establesca el precio")
            .setView(R.layout.dialog_precio)
            .setPositiveButton("Aceptar", null)
            .setNegativeButton(
                "Cancelar",
                DialogInterface.OnClickListener { dialog, id -> dialog.cancel() })

        val dialog = builder.create()
        dialog.show()

        val textPrecio = dialog.findViewById<TextInputEditText>(R.id.EditTextPrecio)
        var currentText = ""
        textPrecio?.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: android.text.Editable?) {
                if (s.toString() != currentText) {
                    textPrecio.removeTextChangedListener(this)

                    val cleanString = s.toString().replace("[^\\d]".toRegex(), "")

                    if (cleanString.isNotEmpty()) {
                        val parsed = cleanString.toDouble()
                        val formatted =
                            java.text.NumberFormat.getCurrencyInstance(java.util.Locale("es", "MX"))
                                .format(parsed / 100)

                        currentText = formatted
                        textPrecio.setText(formatted)
                        textPrecio.setSelection(formatted.length)
                    }

                    textPrecio.addTextChangedListener(this)
                }
            }
        })
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val rawPrecio = textPrecio?.text.toString().trim()
            val precioStr = rawPrecio.replace("[^\\d.]".toRegex(), "")

            if (precioStr.isEmpty()) {
                Toast.makeText(
                    this,
                    "Por favor, complete todos los campos.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val precioDouble = precioStr.toDoubleOrNull()
            if (precioDouble == null || precioDouble <= 0) {
                Toast.makeText(
                    this,
                    "El precio debe ser un número mayor que 0.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            actualizarDato(id_propiedad, "precio", precioStr)
            dialog.dismiss()
        }

    }

    private fun mostrarDialogUbicacion(id_propiedad: String) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_ubicacion, null)

        val builder = AlertDialog.Builder(this)
        builder.setTitle("Editar")
            .setMessage("Seleccione la ubicación de su propiedad")
            .setView(dialogView)
            .setPositiveButton("Aceptar", null)
            .setNegativeButton("Cancelar") { dialog, _ -> dialog.cancel() }

        val dialog = builder.create()
        dialog.show()

        val mapFragment =
            supportFragmentManager.findFragmentById(R.id.mapFragment) as? SupportMapFragment
                ?: SupportMapFragment.newInstance().also {
                    supportFragmentManager.beginTransaction().replace(R.id.mapFragment, it).commit()
                }

        var coordenadasTexto: String? = null
        var ubicacionSeleccionada: LatLng? = null

        mapFragment.getMapAsync { googleMap ->
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

            mapFragment.getMapAsync { googleMap ->
                googleMap.setOnMapClickListener { latLng ->
                    googleMap.clear()
                    googleMap.addMarker(
                        MarkerOptions().position(latLng).title("Ubicación seleccionada")
                    )
                    ubicacionSeleccionada = latLng
                    coordenadasTexto = "${latLng.latitude},${latLng.longitude}"
                }

                if (ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ) ==
                    PackageManager.PERMISSION_GRANTED
                ) {
                    googleMap.isMyLocationEnabled = true
                    fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                        location?.let {
                            val latLng = LatLng(it.latitude, it.longitude)
                            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 16f))
                        }
                    }
                }
            }

            googleMap.setOnMapClickListener { latLng ->
                googleMap.clear()
                googleMap.addMarker(
                    MarkerOptions().position(latLng).title("Ubicación seleccionada")
                )
                ubicacionSeleccionada = latLng
                coordenadasTexto = "${latLng.latitude},${latLng.longitude}"
            }
        }

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            if (ubicacionSeleccionada != null) {
                actualizarDato(id_propiedad, "ubicacion", coordenadasTexto ?: "")
                dialog.dismiss()
            } else {
                Toast.makeText(
                    this,
                    "Por favor, seleccione una ubicación en el mapa.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }
        }
    }

    private fun mostrarDialogEstado(id_propiedad: String) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Editar")
            .setMessage("Seleccione el estado y el municipio donde se ubica la propiedad")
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

            val estadoAdapter =
                ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, estadosList)
            dropDownEstados?.setAdapter(estadoAdapter)

            dropDownEstados?.setOnItemClickListener { parent, _, position, _ ->
                val estadoSeleccionado = parent.getItemAtPosition(position).toString()
                val municipios = municipiosMap[estadoSeleccionado] ?: emptyList()
                val municipioAdapter =
                    ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, municipios)
                dropDownMunicipios?.setAdapter(municipioAdapter)
                dropDownMunicipios?.setText("")
            }
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                var estado = dropDownEstados?.text.toString()
                var municipios = dropDownMunicipios?.text.toString()

                if (estado.isEmpty() || municipios.isEmpty()) {
                    Toast.makeText(
                        this,
                        "Por favor, complete todos los campos.",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }
                actualizarDato(id_propiedad, "estado", estado)
                actualizarDato(id_propiedad, "municipio", municipios)
                dialog.dismiss()
            }

        }
    }

    private fun mostrarDialogTipoOperacion(id_propiedad: String) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Editar")
            .setMessage("Seleccione el tipo de operacion")
            .setView(R.layout.dialog_tipo_operacion)
            .setPositiveButton("Aceptar", null)
            .setNegativeButton(
                "Cancelar",
                DialogInterface.OnClickListener { dialog, id -> dialog.cancel() })

        val dialog = builder.create()
        dialog.show()

        val dropDownTipo = dialog.findViewById<AutoCompleteTextView>(R.id.DropDown_TipoOperacion)
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            var tipooperacion = dropDownTipo?.text.toString()
            if (tipooperacion.isEmpty()) {
                Toast.makeText(
                    this,
                    "Por favor, complete todos los campos.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }
            tipooperacion = if (tipooperacion == "Alquilar") "alquiler" else "venta"

            actualizarDato(id_propiedad, "tipo_operacion", tipooperacion)
            dialog.dismiss()
        }
    }

    private fun mostrarDialogTipoPropiedad(id_propiedad: String) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Editar")
            .setMessage("Seleccione el tipo de propiedad")
            .setView(R.layout.dialog_tipo_propiedad)
            .setPositiveButton("Aceptar", null)
            .setNegativeButton(
                "Cancelar",
                DialogInterface.OnClickListener { dialog, id -> dialog.cancel() })

        val dialog = builder.create()
        dialog.show()
        val dropdownTipo =
            dialog.findViewById<AutoCompleteTextView>(R.id.DropDown_TipoPropiedad)
        val dropdownSubtipo =
            dialog.findViewById<AutoCompleteTextView>(R.id.DropDown_SubtipoPropiedad)
        val layoutSubtipo = dialog.findViewById<TextInputLayout>(R.id.dropdownSubtipo)
        dropdownTipo?.setOnItemClickListener { _, _, _, _ ->
            val tipoSeleccionado = dropdownTipo.text.toString()
            val subtipoArrayId = when (tipoSeleccionado) {
                "Residencial" -> R.array.subtipos_residencial
                "Comercial" -> R.array.subtipos_comercial
                "Industrial" -> R.array.subtipos_industrial
                "Terrenos" -> R.array.subtipos_terrenos
                "Vacacional" -> R.array.subtipos_vacacionales
                else -> null
            }

            if (subtipoArrayId != null) {
                val adapter = ArrayAdapter.createFromResource(
                    this,
                    subtipoArrayId,
                    android.R.layout.simple_dropdown_item_1line
                )
                dropdownSubtipo?.setAdapter(adapter)
                dropdownSubtipo?.setText("", false)
                layoutSubtipo?.visibility = android.view.View.VISIBLE
            } else {
                layoutSubtipo?.visibility = android.view.View.GONE
            }
        }
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            var tipopropiedad = dropdownTipo?.text.toString().trim()
            if (tipopropiedad.isEmpty()) {
                Toast.makeText(
                    this,
                    "Por favor, complete todos los campos.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }
            if (dropdownTipo?.text.toString() != "Otros" && dropdownSubtipo?.text.toString().trim()
                    .isEmpty()
            ) {
                Toast.makeText(this, "Seleccione un subtipo de propiedad.", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener
            } else {
                tipopropiedad = dropdownSubtipo?.text.toString().trim()
            }

            actualizarDato(id_propiedad, "tipo_propiedad", tipopropiedad)
            dialog.dismiss()
        }
    }

    private fun desactivarPublicacion(id_propiedad: String, desactivarMensaje: Boolean) {
        val apiService = retrofitInstance!!.create(ApiService::class.java)
        val call: Call<ApiResponse> =
            apiService.editar_detalle_propiedad(id_propiedad, "visible", "no")

        call.enqueue(object : Callback<ApiResponse?> {
            override fun onResponse(
                call: Call<ApiResponse?>,
                response: Response<ApiResponse?>
            ) {
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == "true") {
                        if (desactivarMensaje != false) {
                            MaterialAlertDialogBuilder(this@MiPropiedadActivity)
                                .setTitle("Propiedad")
                                .setMessage("La publicacion se ha ocultado para otros usuarios")
                                .setPositiveButton("Aceptar") { dialog, _ ->
                                    cargardatos(id_propiedad)
                                }
                                .show()
                        }
                    } else {
                        Toast.makeText(
                            this@MiPropiedadActivity,
                            "Error: ${apiResponse?.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    Toast.makeText(
                        this@MiPropiedadActivity,
                        "Error: ${response.message()}",
                        Toast.LENGTH_SHORT
                    ).show()
                    println(response.message())
                }
            }

            override fun onFailure(call: Call<ApiResponse?>?, t: Throwable) {
                Toast.makeText(
                    this@MiPropiedadActivity,
                    "Error: " + t.message,
                    Toast.LENGTH_SHORT
                ).show()
                println(t.message)
            }
        })
    }

    private fun actualizarDato(id_propiedad: String, accion: String, nuevo_dato: String) {
        val apiService = retrofitInstance!!.create(ApiService::class.java)
        val call: Call<ApiResponse> =
            apiService.editar_detalle_propiedad(id_propiedad, accion, nuevo_dato)

        call.enqueue(object : Callback<ApiResponse?> {
            override fun onResponse(
                call: Call<ApiResponse?>,
                response: Response<ApiResponse?>
            ) {
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == "true") {
                        MaterialAlertDialogBuilder(this@MiPropiedadActivity)
                            .setTitle("Propiedad")
                            .setMessage("Se ha actualizado la propiedad correctamente")
                            .setPositiveButton("Aceptar") { dialog, _ ->
                                cargardatos(id_propiedad)
                            }
                            .show()
                    } else {
                        Toast.makeText(
                            this@MiPropiedadActivity,
                            "Error: ${apiResponse?.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    Toast.makeText(
                        this@MiPropiedadActivity,
                        "Error: ${response.message()}",
                        Toast.LENGTH_SHORT
                    ).show()
                    println(response.message())
                }
            }

            override fun onFailure(call: Call<ApiResponse?>?, t: Throwable) {
                Toast.makeText(
                    this@MiPropiedadActivity,
                    "Error: " + t.message,
                    Toast.LENGTH_SHORT
                ).show()
                println(t.message)
            }

        })
    }

    private fun cargardatos(id_propiedad: String) {
        val formato = NumberFormat.getCurrencyInstance(Locale("es", "MX"))
        val apiService = RetrofitClient.retrofitInstance?.create(ApiService::class.java)
        if (apiService == null) {
            Toast.makeText(this, "Error al inicializar API Service", Toast.LENGTH_SHORT).show()
            return
        }

        val call: Call<ApiResponse> = apiService.mostrar_detalles_propiedad(id_propiedad)

        call.enqueue(object : Callback<ApiResponse?> {
            override fun onResponse(call: Call<ApiResponse?>, response: Response<ApiResponse?>) {
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == "true") {
                        val propiedad = apiResponse.propiedad
                        var precio = propiedad?.precio?.toDouble()
                        var resultado =
                            if (propiedad?.visible == "si") "Desactivar publicacion" else "Activar publicacion"
                        btnVisible.text = resultado
                        val tipoOperacion = propiedad?.tipo_operacion
                        val operacionmayuscula = mayusculaInicio(tipoOperacion.toString())
                        if (tipoOperacion != "alquiler") {
                            btnOcupacion.visibility = View.GONE
                        }
                        textTipoOperacion.text = operacionmayuscula
                        textTipoPropiedad.text = propiedad?.tipo_propiedad
                        textEstado.text = "${propiedad?.estado}, ${propiedad?.municipio}"
                        textColonia.text = propiedad?.colonia_calle
                        texttPrecio.text =
                            precio?.let { formato.format(it) } ?: "Precio no disponible"
                        textCaracteristicas.text = propiedad?.caracteristicas
                        ubicacion = propiedad?.ubicacion.toString()
                        val imagenesRecibidas = propiedad?.imagenes
                        if (imagenesRecibidas != null) {
                            numeroImagenes = imagenesRecibidas.size
                        }
                        if (!imagenesRecibidas.isNullOrEmpty()) {
                            carouselAdapter.updateImages(emptyList())
                            carouselAdapter.updateImages(imagenesRecibidas)
                            textNoImagenes.visibility = View.GONE
                            Log.d("MiPropiedadActivity", "Lista de imágenes recibidas:")
                            startAutoScroll()

                        } else {
                            carouselAdapter.updateImages(emptyList())
                            textNoImagenes.visibility = View.VISIBLE
                            Log.d(
                                "MiPropiedadActivity",
                                "Respuesta exitosa pero sin imágenes en la propiedad."
                            )
                        }
                    } else {
                        Log.d("sucess", "false")
                    }
                } else {

                    Toast.makeText(
                        this@MiPropiedadActivity,
                        "Error al cargar imágenes: ${response.message()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<ApiResponse?>, t: Throwable) {
                Log.e("MiPropiedadActivity", "Error de red al cargar imágenes", t)
                Toast.makeText(
                    this@MiPropiedadActivity,
                    "Error de conexión: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun scrollToNextItem() {
        val itemCount = carouselAdapter.itemCount
        if (itemCount == 0) {
            stopAutoScroll()
            return
        }
        currentCarouselPosition = (currentCarouselPosition + 1) % itemCount
        carouselRecyclerView.smoothScrollToPosition(currentCarouselPosition)
    }

    private fun startAutoScroll() {
        stopAutoScroll()
        autoScrollHandler.postDelayed(autoScrollRunnable, AUTO_SCROLL_DELAY)
    }

    private fun stopAutoScroll() {
        autoScrollHandler.removeCallbacks(autoScrollRunnable)
    }

    override fun onDestroy() {
        super.onDestroy()
        stopAutoScroll()
    }

    fun fileToBase64(uri: Uri): String {
        val inputStream = contentResolver.openInputStream(uri)
        val bytes = inputStream?.readBytes()
        inputStream?.close()
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    private fun loadJSONFromAsset(fileName: String): String? {
        return try {
            val inputStream = assets.open(fileName)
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

    fun mayusculaInicio(text: String): String {
        return text.first().uppercaseChar() + text.substring(1)
    }
}