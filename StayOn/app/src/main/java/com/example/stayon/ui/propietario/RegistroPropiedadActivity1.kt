package com.example.stayon.ui.propietario

import android.os.Bundle
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.stayon.R
import com.google.android.material.textfield.TextInputEditText
import android.widget.ArrayAdapter
import com.google.android.material.textfield.TextInputLayout

class RegistroPropiedadActivity1 : AppCompatActivity() {

    private lateinit var dropdownOperacion: AutoCompleteTextView
    private lateinit var dropdownTipo: AutoCompleteTextView
    private lateinit var dropdownSubtipo: AutoCompleteTextView
    private lateinit var layoutSubtipo: TextInputLayout
    private lateinit var textPrecio: TextInputEditText
    private lateinit var botonSiguiente: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro_propiedad1) // Asegúrate de usar el layout correcto

        dropdownTipo = findViewById(R.id.DropDown_TipoPropiedad)
        dropdownSubtipo = findViewById(R.id.DropDown_SubtipoPropiedad)
        dropdownOperacion = findViewById(R.id.DropDown_TipoOperacion)
        layoutSubtipo = findViewById(R.id.dropdownSubtipo)
        textPrecio = findViewById(R.id.EditTextPrecio)
        botonSiguiente = findViewById(R.id.BotonSiguiente)

        var currentText = ""
        textPrecio.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: android.text.Editable?) {
                if (s.toString() != currentText) {
                    textPrecio.removeTextChangedListener(this)

                    val cleanString = s.toString().replace("[^\\d]".toRegex(), "")

                    if (cleanString.isNotEmpty()) {
                        val parsed = cleanString.toDouble()
                        val formatted = java.text.NumberFormat.getCurrencyInstance(java.util.Locale("es", "MX")).format(parsed / 100)

                        currentText = formatted
                        textPrecio.setText(formatted)
                        textPrecio.setSelection(formatted.length)
                    }

                    textPrecio.addTextChangedListener(this)
                }
            }
        })

        dropdownTipo.setOnItemClickListener { _, _, _, _ ->
            val tipoSeleccionado = dropdownTipo.text.toString()
            val subtipoArrayId = when (tipoSeleccionado) {
                "Residencial" -> R.array.subtipos_residencial
                "Comercial" -> R.array.subtipos_comercial
                "Industrial" -> R.array.subtipos_industrial
                "Terrenos" -> R.array.subtipos_terrenos
                "Vacacionales" -> R.array.subtipos_vacacionales
                else -> null
            }

            if (subtipoArrayId != null) {
                val adapter = ArrayAdapter.createFromResource(
                    this,
                    subtipoArrayId,
                    android.R.layout.simple_dropdown_item_1line
                )
                dropdownSubtipo.setAdapter(adapter)
                dropdownSubtipo.setText("", false)
                layoutSubtipo.visibility = android.view.View.VISIBLE
            } else {
                layoutSubtipo.visibility = android.view.View.GONE
            }
        }

        botonSiguiente.setOnClickListener {
            siguientepaso()
        }
    }

    private fun siguientepaso() {
        var tipopropiedad = dropdownTipo.text.toString().trim()
        var tipooperacion = dropdownOperacion.text.toString().trim()
        val rawPrecio = textPrecio.text.toString().trim()
        val textprecio = rawPrecio.replace("[^\\d.]".toRegex(), "")

        if (tipooperacion.isEmpty() || tipopropiedad.isEmpty() || textprecio.isEmpty()) {
            Toast.makeText(this, "Por favor, complete todos los campos.", Toast.LENGTH_SHORT).show()
            return
        }
        tipooperacion = if (tipooperacion=="Alquilar") "alquiler" else "venta"

        if (tipopropiedad != "Otros") {
            tipopropiedad = dropdownSubtipo.text.toString().trim()
        }

        val intent = android.content.Intent(this, RegistroPropiedadActivity2::class.java).apply {
            putExtra("tipo-propiedad", tipopropiedad)
            putExtra("tipo-operacion", tipooperacion)
            putExtra("precio", textprecio)
        }
        startActivity(intent)
    }
}
