package com.example.stayon.ui.inquilino

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.stayon.R
import com.example.stayon.conexion.ApiResponse
import com.example.stayon.conexion.ApiService
import com.example.stayon.conexion.RetrofitClient
import com.example.stayon.ui.MensajesActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MensajesPropietarioFragment : Fragment() {
    private lateinit var recyclerConversacion: RecyclerView
    private lateinit var textnoConversaciones: TextView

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

    ): View? = inflater.inflate(R.layout.fragment_conversaciones_inquilino, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        recyclerConversacion = view.findViewById(R.id.recyclerConversaciones)
        textnoConversaciones = view.findViewById(R.id.textNoConversaciones)
        recyclerConversacion.layoutManager = LinearLayoutManager(requireContext())
        cargardatos()
    }

    private fun cargardatos() {
        val sharedPref = requireContext().getSharedPreferences("Sesion", Context.MODE_PRIVATE)
        val idUsuario = sharedPref.getString("id_usuario", null)
        val apiService = RetrofitClient.retrofitInstance?.create(ApiService::class.java)
        if (apiService == null) {
            Toast.makeText(requireContext(), "Error al inicializar API Service", Toast.LENGTH_SHORT)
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
                        if (listaConversaciones.isNullOrEmpty()) {
                            textnoConversaciones.visibility = View.VISIBLE

                        } else {
                            textnoConversaciones.visibility = View.GONE
                            recyclerConversacion.adapter =
                                adapterConversaciones(listaConversaciones) { receptorId ->
                                    val intent = Intent(
                                        requireContext(),
                                        MensajesActivity ::class.java
                                    ).apply {
                                        putExtra("id_receptor", receptorId)
                                        putExtra("propietario", "si")
                                    }
                                    startActivity(intent)
                                }
                        }

                    } else {
                        Log.d("error", apiResponse?.message.toString())
                    }

                } else {

                    Toast.makeText(
                        requireContext(), "Error al enviar el mensaje: ${response.message()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<ApiResponse?>, t: Throwable) {
                Log.e("MiPropiedadActivity", "Error de red al cargar el chat", t)
                Toast.makeText(
                    requireContext(),
                    "Error de conexión: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

}