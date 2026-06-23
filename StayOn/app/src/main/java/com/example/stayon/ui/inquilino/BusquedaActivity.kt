package com.example.stayon.ui.inquilino

import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.stayon.R
import com.example.stayon.conexion.ApiResponse
import com.example.stayon.conexion.ApiService
import com.example.stayon.conexion.RetrofitClient.retrofitInstance
import com.example.stayon.ui.propietario.MiPropiedadActivity
import com.example.stayon.ui.propietario.adapterPropiedadesInquilino
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.nio.charset.Charset

class BusquedaActivity : AppCompatActivity() {
    private lateinit var reciclerPropiedad: RecyclerView
    private lateinit var textNoPropiedades: TextView
    private lateinit var btnbuscar:Button
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_busqueda)
        reciclerPropiedad = findViewById(R.id.recycler)
        textNoPropiedades = findViewById(R.id.textNopropiedades)
        btnbuscar = findViewById(R.id.btnBusqueda)
        reciclerPropiedad.layoutManager = LinearLayoutManager(this)
        cargarfiltros()
        btnbuscar.setOnClickListener {
            cargarfiltros()
        }
    }

    private fun cargarfiltros() {
        val inflater = LayoutInflater.from(this)
        val dialogView = inflater.inflate(R.layout.dialog_busqueda, null)

        val builder = AlertDialog.Builder(this)
            .setTitle("Buscar")
            .setMessage("Seleccione los filtros de búsqueda")
            .setView(dialogView)
            .setPositiveButton("Aceptar", null)
            .setNegativeButton("Cancelar") { dialog, _ -> dialog.cancel() }

        val dialog = builder.create()
        dialog.show()

        val textPrecioDe = dialogView.findViewById<TextInputEditText>(R.id.EditTextPreciode)
        val textPrecioHasta = dialogView.findViewById<TextInputEditText>(R.id.EditTextPreciohasta)
        val dropDownTipoOperacion =
            dialogView.findViewById<AutoCompleteTextView>(R.id.DropDown_TipoOperacion)
        val dropDownEstados =
            dialogView.findViewById<AutoCompleteTextView>(R.id.autoCompleteEstados)
        val dropDownMunicipios =
            dialogView.findViewById<AutoCompleteTextView>(R.id.autoCompleteMunicipios)
        val dropdownTipoPropiedad =
            dialogView.findViewById<AutoCompleteTextView>(R.id.DropDown_TipoPropiedad)
        val dropdownSubtipo =
            dialogView.findViewById<AutoCompleteTextView>(R.id.DropDown_SubtipoPropiedad)
        val layoutSubtipo = dialogView.findViewById<TextInputLayout>(R.id.dropdownSubtipo)

        // TextWatcher para Precio De
        var currentTextPrecioDe = ""
        textPrecioDe?.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                val input = s.toString()
                if (input != currentTextPrecioDe) {
                    textPrecioDe.removeTextChangedListener(this)
                    val cleanString = input.replace("[^\\d]".toRegex(), "")
                    if (cleanString.isNotEmpty()) {
                        val parsed = cleanString.toDouble()
                        val formatted = java.text.NumberFormat
                            .getCurrencyInstance(java.util.Locale("es", "MX"))
                            .format(parsed / 100)
                        currentTextPrecioDe = formatted
                        textPrecioDe.setText(formatted)
                        textPrecioDe.setSelection(formatted.length)
                    }
                    textPrecioDe.addTextChangedListener(this)
                }
            }
        })

        // TextWatcher para Precio Hasta
        var currentTextPrecioHasta = ""
        textPrecioHasta?.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                val input = s.toString()
                if (input != currentTextPrecioHasta) {
                    textPrecioHasta.removeTextChangedListener(this)
                    val cleanString = input.replace("[^\\d]".toRegex(), "")
                    if (cleanString.isNotEmpty()) {
                        val parsed = cleanString.toDouble()
                        val formatted = java.text.NumberFormat
                            .getCurrencyInstance(java.util.Locale("es", "MX"))
                            .format(parsed / 100)
                        currentTextPrecioHasta = formatted
                        textPrecioHasta.setText(formatted)
                        textPrecioHasta.setSelection(formatted.length)
                    }
                    textPrecioHasta.addTextChangedListener(this)
                }
            }
        })

        // Adaptador dinámico para subtipo según tipo de propiedad
        dropdownTipoPropiedad?.setOnItemClickListener { _, _, _, _ ->
            val tipoSeleccionado = dropdownTipoPropiedad.text.toString()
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
                layoutSubtipo?.visibility = View.VISIBLE
            } else {
                layoutSubtipo?.visibility = View.GONE
            }
        }

        // Cargar estados y municipios desde JSON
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
        }

        // Validación y obtención de valores al presionar "Aceptar"
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            var precioDe = textPrecioDe?.text?.toString()?.trim()
            var precioHasta = textPrecioHasta?.text?.toString()?.trim()
            var estado = dropDownEstados?.text?.toString()?.trim()
            var municipio = dropDownMunicipios?.text?.toString()?.trim()
            var tipo = dropdownTipoPropiedad?.text?.toString()?.trim()
            var tipooperacion = dropDownTipoOperacion?.text.toString().trim()
            var subtipo = dropdownSubtipo?.text?.toString()?.trim()
            var tipopropiedad = ""

            if (precioDe.isNullOrEmpty() || precioHasta.isNullOrEmpty() ||
                estado.isNullOrEmpty() || municipio.isNullOrEmpty() ||
                tipo.isNullOrEmpty()
            ) {
                Toast.makeText(this, "Por favor, complete todos los campos", Toast.LENGTH_SHORT)
                    .show()

                if (precioDe.isNullOrEmpty()) textPrecioDe?.error = "Requerido"
                if (precioHasta.isNullOrEmpty()) textPrecioHasta?.error = "Requerido"
                if (estado.isNullOrEmpty()) dropDownEstados?.error = "Requerido"
                if (municipio.isNullOrEmpty()) dropDownMunicipios?.error = "Requerido"
                if (tipo.isNullOrEmpty()) dropdownTipoPropiedad?.error = "Requerido"

            } else {
                val precioDeRaw = precioDe.replace("[^\\d.]".toRegex(), "").toDoubleOrNull()
                val precioHastaRaw = precioHasta.replace("[^\\d.]".toRegex(), "").toDoubleOrNull()

                // Asignar tipopropiedad según la lógica
                tipopropiedad = if (tipo != "Otros") {
                    dropdownSubtipo?.text?.toString()?.trim().orEmpty()
                } else {
                    tipo
                }

                // Imprimir los valores
                Log.d("DebugFiltros", "Tipopropiedad: $tipopropiedad")
                Log.d("DebugFiltros", "Tipo Operación: $tipooperacion")
                Log.d("DebugFiltros", "Precio de: $precioDe")
                Log.d("DebugFiltros", "Precio hasta: $precioHasta")
                Log.d("DebugFiltros", "Estado: $estado")
                Log.d("DebugFiltros", "Municipio: $municipio")
                busqueda(tipopropiedad,tipooperacion,precioDeRaw.toString(),precioHastaRaw.toString(),estado,municipio)

                dialog.dismiss()
            }
        }


    }

    private fun busqueda(tipopropiedad: String, tipooperacion: String, precioDe: String, precioHasta: String, estado: String, municipio: String) {
        val apiService = retrofitInstance!!.create(ApiService::class.java)

        val call: Call<ApiResponse> = apiService.obtener_busqueda(tipopropiedad,tipooperacion,estado,municipio,precioDe,precioHasta)

        call.enqueue(object : Callback<ApiResponse?> {
            override fun onResponse(call: Call<ApiResponse?>, response: Response<ApiResponse?>) {
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == "true") {
                        val propiedades = apiResponse.propiedades ?: emptyList()

                        if (propiedades.isEmpty()) {
                            textNoPropiedades.visibility = View.VISIBLE
                        } else {
                            reciclerPropiedad.adapter =
                                adapterPropiedadesInquilino(propiedades) { eventoId ->
                                    val intent = Intent(
                                        this@BusquedaActivity,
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
                        this@BusquedaActivity,
                        "Error: ${response.message()}",
                        Toast.LENGTH_SHORT
                    ).show()
                    println(response.message())
                }
            }

            override fun onFailure(call: Call<ApiResponse?>?, t: Throwable) {
                Toast.makeText(this@BusquedaActivity, "Error: " + t.message, Toast.LENGTH_SHORT).show()
                println(t.message)
            }

        })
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

}
