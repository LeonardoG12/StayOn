package com.example.stayon.ui.inquilino

import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.stayon.R
import com.example.stayon.conexion.ApiResponse
import com.example.stayon.conexion.ApiService
import com.example.stayon.conexion.RetrofitClient
import com.example.stayon.ui.MensajesActivity
import com.example.stayon.ui.propietario.adapterimagenmipropiedad
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.NumberFormat
import java.util.Locale

class PropiedadDetallesActivity : AppCompatActivity() {

    private lateinit var carouselRecyclerView: RecyclerView
    private lateinit var textNombre: TextView
    private lateinit var textPrecio: TextView
    private lateinit var textEstadoMunicipio: TextView
    private lateinit var textColoniaCalle: TextView
    private lateinit var btnUbicacion: Button
    private lateinit var textCaracteristicas: TextView
    private lateinit var imagePerfil: ImageView
    private lateinit var textNombreUsuario: TextView
    private lateinit var textTelefono: TextView
    private lateinit var btnFavoritos: MaterialButton
    private lateinit var btnMensaje: Button
    private lateinit var btnMenu: ImageButton
    private var coordenadas = ""
    private var esFavorito = false
    private var id_propietario = ""

    private var numeroImagenes: Int = 0
    private lateinit var carouselAdapter: adapterimagenmipropiedad

    private lateinit var id_pr: String


    private val autoScrollHandler = Handler(Looper.getMainLooper())
    private val autoScrollRunnable = object : Runnable {
        override fun run() {
            scrollToNextItem()
            autoScrollHandler.postDelayed(this, AUTO_SCROLL_DELAY)
        }
    }

    private var currentCarouselPosition = 0
    private val AUTO_SCROLL_DELAY = 4000L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle_propiedad)

        val id_propiedad = intent.getStringExtra("id_propiedad") ?: ""
        id_pr = id_propiedad
        if (id_propiedad.isEmpty()) {
            Toast.makeText(this, "ID de propiedad no encontrado", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        carouselRecyclerView = findViewById(R.id.carouselRecyclerView)
        textNombre = findViewById(R.id.textTitulo)
        textPrecio = findViewById(R.id.textPrecio)
        textEstadoMunicipio = findViewById(R.id.textEstadoMunicipio)
        textColoniaCalle = findViewById(R.id.textColoniaCalle)
        btnUbicacion = findViewById(R.id.ubicacion)
        textCaracteristicas = findViewById(R.id.caracteristicasTexto)
        imagePerfil = findViewById(R.id.imagenPerfil)
        textNombreUsuario = findViewById(R.id.nombreUsuario)
        textTelefono = findViewById(R.id.telefonoUsuario)
        btnFavoritos = findViewById(R.id.btnFavoritos)
        btnMensaje = findViewById(R.id.btnMensaje)
        btnMenu = findViewById(R.id.btnMenu)


        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        carouselRecyclerView.layoutManager = layoutManager

        carouselAdapter = adapterimagenmipropiedad(emptyList()) { imagenId ->
        }

        carouselRecyclerView.adapter = carouselAdapter
        PagerSnapHelper().attachToRecyclerView(carouselRecyclerView)

        cargardatos(id_propiedad)

        btnUbicacion.setOnClickListener {
            val gmmIntentUri = Uri.parse("geo:$coordenadas?q=$coordenadas")
            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
            mapIntent.setPackage("com.google.android.apps.maps")

            if (mapIntent.resolveActivity(packageManager) != null) {
                startActivity(mapIntent)
            } else {
                val browserUri = Uri.parse(
                    "https://www.google.com/maps?q=$coordenadas"
                )
                val browserIntent = Intent(Intent.ACTION_VIEW, browserUri)
                startActivity(browserIntent)
            }
        }
        btnFavoritos.setOnClickListener {
            if (esFavorito) {
                eliminarFavorito(id_propiedad)
            } else {
                agregarFavorito(id_propiedad)
            }
        }

        btnMenu.setOnClickListener {
            val popup = PopupMenu(this, it)
            popup.menuInflater.inflate(R.menu.menu_propiedad, popup.menu)
            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.menu_reportar -> {
                        mostrardialogReporte(id_propiedad)
                        true
                    }

                    else -> false
                }
            }
            popup.show()
        }

        btnMensaje.setOnClickListener {
            val intent = Intent(this@PropiedadDetallesActivity, MensajesActivity::class.java)
            intent.putExtra("id_receptor", id_propietario)
            intent.putExtra("id_propiedad", id_propiedad)
            startActivity(intent)
        }
    }

    private fun mostrardialogReporte(idPropiedad: String) {
        val nombre = textNombre.text.toString()

        val builder = AlertDialog.Builder(this)
        builder.setTitle("Reporte")
            .setMessage("Seleccione el motivo del reporte")
            .setView(R.layout.dialog_reporte)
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
                    this@PropiedadDetallesActivity,
                    "Por favor, complete todos los campos.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }
            enviarReporte(idPropiedad, motivo)

            dialog.dismiss()
        }

    }

    private fun enviarReporte(id_propiedad: String, motivo: String) {
        val sharedPref = getSharedPreferences("Sesion", Context.MODE_PRIVATE)
        val idUsuario = sharedPref.getString("id_usuario", null)
        val apiService = RetrofitClient.retrofitInstance?.create(ApiService::class.java)
        if (apiService == null) {
            Toast.makeText(this, "Error al inicializar API Service", Toast.LENGTH_SHORT).show()
            return
        }

        val call: Call<ApiResponse> =
            apiService.enviar_reporte(idUsuario.toString(), id_propiedad, motivo)

        call.enqueue(object : Callback<ApiResponse?> {
            override fun onResponse(call: Call<ApiResponse?>, response: Response<ApiResponse?>) {
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == "true") {
                        MaterialAlertDialogBuilder(this@PropiedadDetallesActivity)
                            .setTitle("Reporte")
                            .setMessage("El reporte se ha enviado y  se revisara por los administradores del sitio")
                            .setPositiveButton("Aceptar") { dialog, _ ->
                                dialog.dismiss()
                            }
                            .show()
                    }
                } else {

                    Toast.makeText(
                        this@PropiedadDetallesActivity,
                        "Error al cargar imágenes: ${response.message()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<ApiResponse?>, t: Throwable) {
                Log.e("MiPropiedadActivity", "Error de red al cargar imágenes", t)
                Toast.makeText(
                    this@PropiedadDetallesActivity,
                    "Error de conexión: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun eliminarFavorito(id_propiedad: String) {
        val sharedPref = getSharedPreferences("Sesion", Context.MODE_PRIVATE)
        val idUsuario = sharedPref.getString("id_usuario", null)
        val apiService = RetrofitClient.retrofitInstance?.create(ApiService::class.java)
        if (apiService == null) {
            Toast.makeText(this, "Error al inicializar API Service", Toast.LENGTH_SHORT).show()
            return
        }

        val call: Call<ApiResponse> =
            apiService.eliminar_favorito(idUsuario.toString(), id_propiedad)

        call.enqueue(object : Callback<ApiResponse?> {
            override fun onResponse(call: Call<ApiResponse?>, response: Response<ApiResponse?>) {
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == "true") {
                        esFavorito = false
                        cargardatos(id_propiedad)
                        Log.d("message", apiResponse.message.toString())
                        Toast.makeText(
                            this@PropiedadDetallesActivity,
                            "Eliminada de favoritos",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {

                    Toast.makeText(
                        this@PropiedadDetallesActivity,
                        "Error al cargar imágenes: ${response.message()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<ApiResponse?>, t: Throwable) {
                Log.e("MiPropiedadActivity", "Error de red al cargar imágenes", t)
                Toast.makeText(
                    this@PropiedadDetallesActivity,
                    "Error de conexión: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun agregarFavorito(id_propiedad: String) {
        val sharedPref = getSharedPreferences("Sesion", Context.MODE_PRIVATE)
        val idUsuario = sharedPref.getString("id_usuario", null)
        val apiService = RetrofitClient.retrofitInstance?.create(ApiService::class.java)
        if (apiService == null) {
            Toast.makeText(this, "Error al inicializar API Service", Toast.LENGTH_SHORT).show()
            return
        }

        val call: Call<ApiResponse> =
            apiService.agregar_favorito(idUsuario.toString(), id_propiedad)

        call.enqueue(object : Callback<ApiResponse?> {
            override fun onResponse(call: Call<ApiResponse?>, response: Response<ApiResponse?>) {
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == "true") {
                        cargardatos(id_propiedad)
                        Log.d("message", apiResponse.message.toString())
                        Toast.makeText(
                            this@PropiedadDetallesActivity,
                            "Agregada a favoritos",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {

                    Toast.makeText(
                        this@PropiedadDetallesActivity,
                        "Error al cargar imágenes: ${response.message()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<ApiResponse?>, t: Throwable) {
                Log.e("MiPropiedadActivity", "Error de red al cargar imágenes", t)
                Toast.makeText(
                    this@PropiedadDetallesActivity,
                    "Error de conexión: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun cargardatos(id_propiedad: String) {
        val sharedPref = getSharedPreferences("Sesion", Context.MODE_PRIVATE)
        val idUsuario = sharedPref.getString("id_usuario", null)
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
                        textNombre.text =
                            "${propiedad?.tipo_propiedad} en ${propiedad?.tipo_operacion}"
                        textPrecio.text = formato.format(precio)
                        textEstadoMunicipio.text = "${propiedad?.estado}, ${propiedad?.municipio}"
                        textColoniaCalle.text = propiedad?.colonia_calle
                        coordenadas = propiedad?.ubicacion.toString()
                        textCaracteristicas.text =
                            formatearCadena(propiedad?.caracteristicas.toString())
                        id_propietario = propiedad?.id_usuario.toString()

                        textNombreUsuario.text = propiedad?.nombre_propietario
                        textTelefono.text = "Tel: ${propiedad?.telefono}"

                        if (propiedad?.foto_perfil.isNullOrEmpty()) {
                            Glide.with(this@PropiedadDetallesActivity)
                                .load(R.drawable.profile_holder)
                                .circleCrop()
                                .into(imagePerfil)

                        } else {
                            val baseUrl = "${RetrofitClient.BASE_URLAPI}"
                            val fullImageUrl = baseUrl + propiedad?.foto_perfil
                            Glide.with(this@PropiedadDetallesActivity)
                                .load(fullImageUrl)
                                .circleCrop()
                                .into(imagePerfil)
                        }

                        val imagenesRecibidas = propiedad?.imagenes
                        if (imagenesRecibidas != null) {
                            numeroImagenes = imagenesRecibidas.size
                        }
                        if (!imagenesRecibidas.isNullOrEmpty()) {
                            carouselAdapter.updateImages(emptyList())
                            carouselAdapter.updateImages(imagenesRecibidas)
                            Log.d("MiPropiedadActivity", "Lista de imágenes recibidas:")
                            startAutoScroll()

                        } else {
                            carouselAdapter.updateImages(emptyList())
                            Log.d(
                                "MiPropiedadActivity",
                                "Respuesta exitosa pero sin imágenes en la propiedad."
                            )
                        }
                    } else {
                        Log.d("sucess", apiResponse?.message.toString())
                    }
                } else {

                    Toast.makeText(
                        this@PropiedadDetallesActivity,
                        "Error al cargar imágenes: ${response.message()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<ApiResponse?>, t: Throwable) {
                Log.e("MiPropiedadActivity", "Error de red al cargar imágenes", t)
                Toast.makeText(
                    this@PropiedadDetallesActivity,
                    "Error de conexión: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })

        val call2: Call<ApiResponse> =
            apiService.verificar_favorito(idUsuario.toString(), id_propiedad)

        call2.enqueue(object : Callback<ApiResponse?> {
            override fun onResponse(call: Call<ApiResponse?>, response: Response<ApiResponse?>) {
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == "true") {
                        if (apiResponse.favorita == "true") {
                            esFavorito = true
                            cambiarIcono()
                            Log.d("message", apiResponse.message.toString())
                        } else {
                            esFavorito = false
                            cambiarIcono()
                            Log.d("message", apiResponse?.message.toString())
                        }
                    } else {
                        Log.d("message", apiResponse?.message.toString())
                    }
                } else {

                    Toast.makeText(
                        this@PropiedadDetallesActivity,
                        "Error al cargar imágenes: ${response.message()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<ApiResponse?>, t: Throwable) {
                Log.e("MiPropiedadActivity", "Error de red al cargar imágenes", t)
                Toast.makeText(
                    this@PropiedadDetallesActivity,
                    "Error de conexión: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun cambiarIcono() {
        if (esFavorito) {
            btnFavoritos.setIconResource(R.drawable.heart_filled)
        } else {
            btnFavoritos.setIconResource(R.drawable.heart_outlined)
        }
    }

    private fun formatearCadena(cadena: String): String {
        return cadena.split(",")
            .map { it.trim() }
            .joinToString("\n") { "• $it" }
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

}