package com.example.stayon.ui.propietario

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.stayon.R
import com.google.android.gms.location.*
import com.google.android.gms.maps.*
import com.google.android.gms.maps.model.*
import com.google.android.material.textfield.TextInputEditText
import org.json.JSONObject
import java.nio.charset.Charset

class RegistroPropiedadActivity2 : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var map: GoogleMap
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var textEstado: AutoCompleteTextView
    private lateinit var textMunicipio: AutoCompleteTextView
    private lateinit var textColoniaCalle: TextInputEditText
    private lateinit var botonSiguiente: Button
    private var coordenadasTexto: String? = null
    private var ubicacionSeleccionada: LatLng? = null
    private var tipoPropiedad: String? = null
    private var tipoOperacion: String? = null
    private var precio: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro_propiedad2)

        tipoPropiedad = intent.getStringExtra("tipo-propiedad")
        tipoOperacion = intent.getStringExtra("tipo-operacion")
        precio = intent.getStringExtra("precio")

        textEstado = findViewById(R.id.autoCompleteEstados)
        textMunicipio = findViewById(R.id.autoCompleteMunicipios)
        botonSiguiente = findViewById(R.id.botonSiguiente)
        textColoniaCalle = findViewById(R.id.EditColoniaCalle)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        val mapFragment =
            supportFragmentManager.findFragmentById(R.id.mapFragment) as SupportMapFragment
        mapFragment.getMapAsync(this)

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

            val estadoAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, estadosList)
            textEstado.setAdapter(estadoAdapter)

            textEstado.setOnItemClickListener { parent, _, position, _ ->
                val estadoSeleccionado = parent.getItemAtPosition(position).toString()
                val municipios = municipiosMap[estadoSeleccionado] ?: emptyList()
                val municipioAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, municipios)
                textMunicipio.setAdapter(municipioAdapter)
                textMunicipio.setText("")
            }
        }

        botonSiguiente.setOnClickListener {
            siguientepaso1()
        }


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

    private fun siguientepaso1() {
        val estado = textEstado.text.toString().trim()
        val municipio = textMunicipio.text.toString().trim()
        val colonia_calle = textColoniaCalle.text.toString().trim()

        if (estado.isEmpty() || municipio.isEmpty() || colonia_calle.isEmpty()) {
            Toast.makeText(this, "Por favor, complete todos los campos.", Toast.LENGTH_SHORT).show()
            return
        }

        if (ubicacionSeleccionada == null) {
            Toast.makeText(this, "Debes seleccionar una ubicación en el mapa", Toast.LENGTH_SHORT)
                .show()
            return
        }

        val intent = Intent(this, RegistroPropiedadActivity3::class.java).apply {
            putExtra("tipo-propiedad", tipoPropiedad)
            putExtra("tipo-operacion", tipoOperacion)
            putExtra("precio", precio)
            putExtra("estado", estado)
            putExtra("municipio", municipio)
            putExtra("colonia_calle", colonia_calle)
            putExtra("ubicacion", coordenadasTexto)
        }

        startActivity(intent)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        enableMyLocation()

        map.setOnMapClickListener { latLng ->
            map.clear()
            map.addMarker(MarkerOptions().position(latLng).title("Ubicación seleccionada"))
            ubicacionSeleccionada = latLng
            coordenadasTexto = "${latLng.latitude},${latLng.longitude}"
        }
    }

    private fun enableMyLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            == PackageManager.PERMISSION_GRANTED
        ) {
            map.isMyLocationEnabled = true
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                location?.let {
                    val latLng = LatLng(it.latitude, it.longitude)
                    map.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 16f))
                }
            }
        } else {
            requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 1001)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1001 && grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            enableMyLocation()
        }
    }


}
