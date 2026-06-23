package com.example.stayon.ui.propietario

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
import com.example.stayon.conexion.RetrofitClient.retrofitInstance
import com.example.stayon.ui.BienvenidaActivity
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.floatingactionbutton.FloatingActionButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MisPropiedadesFragment : Fragment() {

    private lateinit var reciclerpropiedades: RecyclerView
    private lateinit var nopropiedades: TextView
    private lateinit var btnMostrar: MaterialButtonToggleGroup
    private var actual = "todas"


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onResume() {
        super.onResume()
        cargarmispropiedades(actual)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?

    ): View? = inflater.inflate(R.layout.fragment_mis_propiedades, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val fab: FloatingActionButton = view.findViewById(R.id.floating_action_button)
        reciclerpropiedades = view.findViewById(R.id.reciclerMisPropiedades)
        nopropiedades = view.findViewById(R.id.textNoPropiedades)
        btnMostrar = view.findViewById(R.id.toggleButton)
        reciclerpropiedades.layoutManager = LinearLayoutManager(requireContext())

        verificar_cuenta()
        cargarmispropiedades(actual)

        fab.setOnClickListener {
            val intent = Intent(requireActivity(), RegistroPropiedadActivity1::class.java)
            startActivity(intent)
        }

        btnMostrar.addOnButtonCheckedListener { group, checkedId, isChecked ->
            if (isChecked) {
                when (checkedId) {
                    R.id.btnTodas -> {
                        actual = "todas"
                        cargarmispropiedades(actual)
                    }

                    R.id.btnVisibles -> {
                        actual = "visibles"
                        cargarmispropiedades(actual)
                    }

                    R.id.btnNoVisibles -> {
                        actual = "invisibles"
                        cargarmispropiedades(actual)
                    }

                    R.id.btnOcupadas -> {
                        actual = "ocupadas"
                        cargarmispropiedades(actual)
                    }
                }
            }
        }
    }

    private fun cargarmispropiedades(accion: String) {
        val sharedPref = requireActivity().getSharedPreferences("Sesion", Context.MODE_PRIVATE)
        val idUsuario = sharedPref.getString("id_usuario", null)
        val apiService = retrofitInstance!!.create(ApiService::class.java)
        val call: Call<ApiResponse> =
            apiService.mostrar_mis_propiedades(idUsuario.toString(), accion)

        call.enqueue(object : Callback<ApiResponse?> {
            override fun onResponse(call: Call<ApiResponse?>, response: Response<ApiResponse?>) {
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == "true") {
                        val propiedades = apiResponse.propiedades_usuario ?: emptyList()
                        if (propiedades.isEmpty()) {
                            nopropiedades.visibility = View.VISIBLE
                            reciclerpropiedades.adapter =
                                adapterMisPropiedades(propiedades) { eventoId ->
                                    val intent = Intent(
                                        requireContext(),
                                        MiPropiedadActivity::class.java
                                    ).apply {
                                        putExtra("id_propiedad", eventoId)
                                    }
                                    startActivity(intent)
                                }
                        } else {
                            nopropiedades.visibility = View.GONE
                            reciclerpropiedades.adapter =
                                adapterMisPropiedades(propiedades) { eventoId ->
                                    val intent = Intent(
                                        requireContext(),
                                        MiPropiedadActivity::class.java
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

    private fun verificar_cuenta() {
        val sharedPref = requireActivity().getSharedPreferences("Sesion", Context.MODE_PRIVATE)
        val idUsuario = sharedPref.getString("id_usuario", null)
        val apiService = retrofitInstance!!.create(ApiService::class.java)
        val call: Call<ApiResponse> = apiService.verificar_cuenta(idUsuario.toString())

        call.enqueue(object : Callback<ApiResponse?> {
            override fun onResponse(call: Call<ApiResponse?>, response: Response<ApiResponse?>) {
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == "true") {
                        val estado_cuenta = apiResponse.estado_cuenta
                        if (estado_cuenta != "habilitada") {
                            Log.d("estado", "${apiResponse.estado_cuenta}")
                            val intent = Intent(requireContext(), BienvenidaActivity::class.java)
                            startActivity(intent)
                            requireActivity().finish()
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

