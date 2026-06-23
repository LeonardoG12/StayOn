package com.example.stayon.ui.inquilino

import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.os.Bundle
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
import com.example.stayon.conexion.RetrofitClient.retrofitInstance
import com.example.stayon.ui.propietario.MiPropiedadActivity
import com.example.stayon.ui.propietario.adapterPropiedadesInquilino
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class FavoritosInquilinnoFragment : Fragment(){
    private lateinit var reciclerPropiedad: RecyclerView
    private lateinit var textNoPropiedades: TextView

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

    ): View? = inflater.inflate(R.layout.fragment_favoritos_inquilino, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        reciclerPropiedad = view.findViewById(R.id.recyclerPropiedades)
        textNoPropiedades = view.findViewById(R.id.textNopropiedades)
        reciclerPropiedad.layoutManager = LinearLayoutManager(requireContext())
        cargardatos()

    }

    private fun cargardatos() {
        val sharedPref = requireContext().getSharedPreferences("Sesion", MODE_PRIVATE)
        val idUsuario = sharedPref.getString("id_usuario", null)
        val apiService = retrofitInstance!!.create(ApiService::class.java)
        val call: Call<ApiResponse> = apiService.obtener_favoritos(idUsuario.toString())

        call.enqueue(object : Callback<ApiResponse?> {
            override fun onResponse(call: Call<ApiResponse?>, response: Response<ApiResponse?>) {
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == "true") {

                        val propiedades = apiResponse.propiedades ?: emptyList()

                        if (propiedades.isEmpty()) {
                            textNoPropiedades.visibility = View.VISIBLE
                            reciclerPropiedad.adapter =
                                adapterPropiedadesInquilino(propiedades) { eventoId ->
                                    val intent = Intent(
                                        requireContext(),
                                        MiPropiedadActivity::class.java
                                    ).apply {
                                        putExtra("id_propiedad", eventoId)
                                    }
                                    startActivity(intent)
                                }
                        } else {

                            reciclerPropiedad.adapter =
                                adapterPropiedadesInquilino(propiedades) { eventoId ->
                                    val intent = Intent(
                                        requireContext(),
                                        PropiedadDetallesActivity::class.java
                                    ).apply {
                                        putExtra("id_propiedad", eventoId)
                                    }
                                    startActivity(intent)
                                }
                        }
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

}