package com.example.stayon.ui.propietario

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.stayon.R
import com.example.stayon.conexion.MisPropiedades
import com.example.stayon.conexion.RetrofitClient
import com.google.android.material.button.MaterialButton
import java.text.NumberFormat
import java.util.Locale

class adapterPropiedadesInquilino(
    private val propiedades: List<MisPropiedades>,
    private val onPropiedadClickListener: (String) -> Unit
) : RecyclerView.Adapter<adapterPropiedadesInquilino.PropiedadesViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PropiedadesViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.adaptador_propiedades_inquilino, parent, false)
        return PropiedadesViewHolder(view)
    }

    override fun onBindViewHolder(holder: PropiedadesViewHolder, position: Int) {
        val propiedad = propiedades[position]
        holder.bind(propiedad)
    }

    override fun getItemCount(): Int = propiedades.size

    inner class PropiedadesViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val formato = NumberFormat.getCurrencyInstance(Locale("es", "MX"))
        private val imagenpropiedad: ImageView = itemView.findViewById(R.id.imagenPropiedad)
        private val titulo_propiedad: TextView = itemView.findViewById(R.id.tituloPropiedad)
        private val direccion_propiedad: TextView = itemView.findViewById(R.id.direccionPropiedad)
        private val precio_propiedad: TextView = itemView.findViewById(R.id.precioPropiedad)
        private val btnVermas: MaterialButton = itemView.findViewById(R.id.btnvermas)

        fun bind(propiedad: MisPropiedades) {
            val baseUrl = "${RetrofitClient.BASE_URLAPI}"
            val fullImageUrl = baseUrl + propiedad.ruta_imagen

            Glide.with(itemView.context)
                .load(fullImageUrl)
                .into(imagenpropiedad)
            var precio = propiedad?.precio?.toDouble()
            direccion_propiedad.text = propiedad.colonia_calle
            titulo_propiedad.text = "${propiedad.tipo_propiedad} en ${propiedad.tipo_operacion}"
            precio_propiedad.text = "${formato.format(precio)}"

            btnVermas.setOnClickListener {
                Log.d("CheckAdapter", "${propiedad.id}")
                onPropiedadClickListener(propiedad.id.toString())
            }
        }
    }
}
