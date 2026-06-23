package com.example.stayon.ui.propietario

import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import com.example.stayon.R
import com.example.stayon.conexion.ApiResponse
import com.example.stayon.conexion.ApiService
import com.example.stayon.conexion.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

class DetallesOcupacionActivity : AppCompatActivity() {
    private lateinit var textnombre: TextView
    private lateinit var textinicio: TextView
    private lateinit var textdiapago: TextView
    private lateinit var textdiasfaltantes: TextView
    private lateinit var btnEliminar: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.dialog_detalles_ocupacion)
        val id_propiedad = intent.getStringExtra("id_propiedad") ?: ""
        textnombre = findViewById(R.id.tvNombre)
        textinicio = findViewById(R.id.tvFechaInicio)
        textdiapago = findViewById(R.id.tvDiaPago)
        textdiasfaltantes = findViewById(R.id.tvDiasRestantes)
        btnEliminar = findViewById(R.id.btnEliminar)
        cargardatos(id_propiedad)

        btnEliminar.setOnClickListener {
            eliminarOcupacion(id_propiedad)
        }

    }

    private fun eliminarOcupacion(id_propiedad: String) {
        val apiService = RetrofitClient.retrofitInstance?.create(ApiService::class.java)
        if (apiService == null) {
            Toast.makeText(this, "Error al inicializar API Service", Toast.LENGTH_SHORT).show()
            return
        }
        val call: Call<ApiResponse> = apiService.eliminar_ocupacion(id_propiedad)
        call.enqueue(object : Callback<ApiResponse?> {
            override fun onResponse(call: Call<ApiResponse?>, response: Response<ApiResponse?>) {
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == "true") {
                        finish()
                    } else {
                        Log.d("sucess", "false")
                    }
                } else {

                    Toast.makeText(
                        this@DetallesOcupacionActivity,
                        "Error al cargar imágenes: ${response.message()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            override fun onFailure(call: Call<ApiResponse?>, t: Throwable) {
                Log.e("MiPropiedadActivity", "Error de red al cargar imágenes", t)
                Toast.makeText(
                    this@DetallesOcupacionActivity,
                    "Error de conexión: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun cargardatos(id_propiedad: String) {
        val apiService = RetrofitClient.retrofitInstance?.create(ApiService::class.java)
        if (apiService == null) {
            Toast.makeText(this, "Error al inicializar API Service", Toast.LENGTH_SHORT).show()
            return
        }
        val call: Call<ApiResponse> = apiService.obtener_ocupacion(id_propiedad)
        call.enqueue(object : Callback<ApiResponse?> {
            @RequiresApi(Build.VERSION_CODES.O)
            override fun onResponse(call: Call<ApiResponse?>, response: Response<ApiResponse?>) {
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == "true") {
                        val propiedad = apiResponse.ocupacion?.get(0)
                        textnombre.text = "Nombre: ${propiedad?.nombre_usuario}"
                        textinicio.text =
                            "Inicio: ${propiedad?.fecha_inicio?.let { obtenerFechaSinHora(it) }}"
                        textdiapago.text = "Día de pago: ${propiedad?.dia_pago}"
                        textdiasfaltantes.text = "Días hasta el siguiente pago: ${
                            propiedad?.dia_pago?.toIntOrNull()
                                ?.let { diasParaDiaPago(it) }
                        }"
                    } else {
                        Log.d("sucess", "false")
                    }
                } else {

                    Toast.makeText(
                        this@DetallesOcupacionActivity,
                        "Error al cargar imágenes: ${response.message()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<ApiResponse?>, t: Throwable) {
                Log.e("MiPropiedadActivity", "Error de red al cargar imágenes", t)
                Toast.makeText(
                    this@DetallesOcupacionActivity,
                    "Error de conexión: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun obtenerFechaSinHora(fechaHoraStr: String): String {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        val fechaHora = LocalDateTime.parse(fechaHoraStr, formatter)
        return fechaHora.toLocalDate().toString()
    }


    @RequiresApi(Build.VERSION_CODES.O)
    fun diasParaDiaPago(diaPago: Int): Long {
        val hoy = LocalDate.now()

        val ultimoDiaDelMes = hoy.lengthOfMonth()
        val diaPagoAjustado = if (diaPago > ultimoDiaDelMes) ultimoDiaDelMes else diaPago

        var proximoDiaPago = hoy.withDayOfMonth(diaPagoAjustado)

        if (hoy.dayOfMonth > diaPagoAjustado) {
            val siguienteMes = hoy.plusMonths(1)
            val ultimoDiaSiguienteMes = siguienteMes.lengthOfMonth()
            val diaPagoSiguiente =
                if (diaPago > ultimoDiaSiguienteMes) ultimoDiaSiguienteMes else diaPago
            proximoDiaPago = siguienteMes.withDayOfMonth(diaPagoSiguiente)
        }

        return ChronoUnit.DAYS.between(hoy, proximoDiaPago)
    }

}
