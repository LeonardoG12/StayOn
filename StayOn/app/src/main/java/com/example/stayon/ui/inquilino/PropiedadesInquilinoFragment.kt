package com.example.stayon.ui.inquilino

import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.stayon.R
import com.example.stayon.conexion.ApiResponse
import com.example.stayon.conexion.ApiService
import com.example.stayon.conexion.MisPropiedades
import com.example.stayon.conexion.RetrofitClient.retrofitInstance
import com.example.stayon.ui.BienvenidaActivity
import com.example.stayon.ui.propietario.MiPropiedadActivity
import com.example.stayon.ui.propietario.adapterPropiedadesInquilino
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.nio.charset.Charset

class PropiedadesInquilinoFragment : Fragment() {

    private lateinit var btnBusqueda: Button
    private lateinit var reciclerPropiedad: RecyclerView
    private lateinit var btnVerMas: TextView
    private lateinit var btnTipoOperacion: MaterialButtonToggleGroup
    private lateinit var textNoPropiedades: TextView
    private var lissIds: MutableList<String> = mutableListOf()
    private var listaConsultadas: MutableList<MisPropiedades> = mutableListOf()
    private var estado = ""
    private var municipio = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onResume() {
        super.onResume()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?

    ): View? = inflater.inflate(R.layout.fragment_propiedades_inquilino, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        btnBusqueda = view.findViewById(R.id.btnBusqueda)
        reciclerPropiedad = view.findViewById(R.id.recyclerPropiedades)
        btnVerMas = view.findViewById(R.id.btnvermas)
        btnTipoOperacion = view.findViewById(R.id.toggleButton)
        textNoPropiedades = view.findViewById(R.id.textNopropiedades)

        reciclerPropiedad.layoutManager = LinearLayoutManager(requireContext())
        verificar_cuenta()
        cargardatos1()

        btnBusqueda.setOnClickListener {
            val intent = Intent(requireContext(),BusquedaActivity::class.java)
            startActivity(intent)

        }

        var actual = ""
        btnTipoOperacion.addOnButtonCheckedListener { group, checkedId, isChecked ->
            if (isChecked) {
                when (checkedId) {
                    R.id.btnAlquilar -> {
                        lissIds.clear()
                        listaConsultadas.clear()
                        actual = "alquiler"
                        cargardatos(actual)
                    }

                    R.id.btnComprar -> {
                        listaConsultadas.clear()
                        lissIds.clear()
                        actual = "venta"
                        cargardatos(actual)
                    }
                }
            }
        }

        btnVerMas.setOnClickListener {
            cargardatos(actual)
        }


    }

    private fun cargardatos(operacion: String) {

        val apiService = retrofitInstance!!.create(ApiService::class.java)
        val excluirIdsString = if (lissIds.isEmpty()) "" else lissIds.joinToString(",")
        val call: Call<ApiResponse> = apiService.obtener_propiedades_inicio(
            estado,
            municipio,
            operacion,
            excluirIdsString
        )

        call.enqueue(object : Callback<ApiResponse?> {
            override fun onResponse(call: Call<ApiResponse?>, response: Response<ApiResponse?>) {
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == "true") {

                        val propiedades = apiResponse.propiedades ?: emptyList()

                        if (propiedades.isEmpty()) {
                            textNoPropiedades.visibility = View.VISIBLE
                            btnVerMas.visibility = View.GONE
                            reciclerPropiedad.adapter =
                                adapterPropiedadesInquilino(listaConsultadas) { eventoId ->
                                    val intent = Intent(
                                        requireContext(),
                                        MiPropiedadActivity::class.java
                                    ).apply {
                                        putExtra("id_propiedad", eventoId)
                                    }
                                    startActivity(intent)
                                }
                        } else {
                            if (propiedades?.size!! < 10) {
                                textNoPropiedades.visibility = View.VISIBLE
                                btnVerMas.visibility = View.GONE
                            } else {
                                textNoPropiedades.visibility = View.GONE
                                btnVerMas.visibility = View.VISIBLE
                            }
                            for (propiedad in propiedades) {
                                lissIds.add(propiedad.id.toString())
                                listaConsultadas.add(propiedad)
                            }
                            reciclerPropiedad.adapter =
                                adapterPropiedadesInquilino(listaConsultadas) { eventoId ->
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


    private fun mostrarDialogEstado() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Editar")
            .setMessage("Seleccione el estado y el municipio donde desea buscar, podra cambiarlo en perfil")
            .setView(R.layout.dialog_estado)
            .setPositiveButton("Aceptar", null)

        val dialog = builder.create()
        dialog.setCanceledOnTouchOutside(false)
        dialog.setOnKeyListener { _, keyCode, event ->
            keyCode == KeyEvent.KEYCODE_BACK
        }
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
                actualizardato("estado", estado, false)
                actualizardato("municipio", municipios, true)
                cargardatos("alquiler")
                dialog.dismiss()
            }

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

    private fun cargardatos1() {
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
                        var resestado = usuario?.estado
                        var resmunicipio = usuario?.municipio
                        Log.d("estado", estado)
                        Log.d("estado", municipio)
                        if (resestado.isNullOrEmpty() || resmunicipio.isNullOrEmpty()) {
                            mostrarDialogEstado()
                        } else {
                            estado = resestado
                            municipio = resmunicipio
                            cargardatos("alquiler")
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
                            cargardatos1()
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
                        if(estado_cuenta!="habilitada") {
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
                println( t.message)

            }

        })
    }
}