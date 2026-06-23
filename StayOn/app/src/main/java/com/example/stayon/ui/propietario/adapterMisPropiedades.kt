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
import java.text.NumberFormat
import java.util.Locale

class adapterMisPropiedades(
    private val propiedades: List<MisPropiedades>,
    private val onDepartamentoClickListener: (String) -> Unit
) : RecyclerView.Adapter<adapterMisPropiedades.PropiedadesViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PropiedadesViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.card_mi_propiedad, parent, false)
        return PropiedadesViewHolder(view)
    }

    override fun onBindViewHolder(holder: PropiedadesViewHolder, position: Int) {
        val propiedad = propiedades[position]
        holder.bind(propiedad)
    }

    override fun getItemCount(): Int = propiedades.size

    inner class PropiedadesViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val formato = NumberFormat.getCurrencyInstance(Locale("es", "MX"))
        private val imagenpropiedad:ImageView = itemView.findViewById(R.id.imagen_propiedad)
        private val titulo_propiedad:TextView = itemView.findViewById(R.id.titulo_propiedad)
        private val direccion_propiedad:TextView = itemView.findViewById(R.id.direcccion_propiedad)
        private val precio_propiedad:TextView = itemView.findViewById(R.id.precio_propiedad)
        private val estado_propiedad:TextView = itemView.findViewById(R.id.estado_propiedad)

        fun bind(propiedad: MisPropiedades) {
            val baseUrl = "${RetrofitClient.BASE_URLAPI}"
            val fullImageUrl = baseUrl + propiedad.ruta_imagen

            Glide.with(itemView.context)
                .load(fullImageUrl)
                .into(imagenpropiedad)
            var precio = propiedad?.precio?.toDouble()
            titulo_propiedad.text = "${propiedad.tipo_propiedad} en ${propiedad.tipo_operacion}"
            direccion_propiedad.text ="${propiedad.estado}, ${propiedad.municipio}"
            precio_propiedad.text="${formato.format(precio)}"
            estado_propiedad.text= "publicacion visible: ${propiedad.visible}"

            itemView.setOnClickListener {
                Log.d("CheckAdapter", "${propiedad.id}")
                onDepartamentoClickListener(propiedad.id.toString())
            }
        }
    }
}
