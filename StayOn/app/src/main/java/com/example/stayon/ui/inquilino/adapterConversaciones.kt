package com.example.stayon.ui.inquilino

import android.os.Build
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.stayon.R
import com.example.stayon.conexion.Conversacion
import com.example.stayon.conexion.RetrofitClient
import java.time.Duration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter


class adapterConversaciones(
    private val conversaciones: List<Conversacion>,
    private val onConversacionClickListener: (String) -> Unit
) : RecyclerView.Adapter<adapterConversaciones.ConversacionesViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ConversacionesViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.adaptador_conversacion, parent, false)
        return ConversacionesViewHolder(view)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onBindViewHolder(holder: ConversacionesViewHolder, position: Int) {
        val conversacion = conversaciones[position]
        holder.bind(conversacion)
    }

    override fun getItemCount(): Int = conversaciones.size

    inner class ConversacionesViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        private val imagenusuario: ImageView = itemView.findViewById(R.id.imagenPerfil)
        private val textNombre: TextView = itemView.findViewById(R.id.nombreUsuario)
        private val textUltimo: TextView = itemView.findViewById(R.id.ultimoMensaje)
        private val textHora: TextView = itemView.findViewById(R.id.horaMensaje)

        @RequiresApi(Build.VERSION_CODES.O)
        fun bind(conversacion: Conversacion) {

            val fechaEnvioStr = conversacion.fecha_envio

            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
            val fechaEnvio = LocalDateTime.parse(fechaEnvioStr, formatter)
            val ahora = LocalDateTime.now()

            val duracion = Duration.between(fechaEnvio, ahora)

            val resultado = when {
                duracion.toHours() < 8 -> "Hace ${duracion.toHours()} hora(s)"
                fechaEnvio.toLocalDate() == ahora.toLocalDate() -> "Hoy"
                fechaEnvio.toLocalDate() == ahora.toLocalDate().minusDays(1) -> "Ayer"
                else -> fechaEnvio.toLocalDate().toString()
            }

            val baseUrl = "${RetrofitClient.BASE_URLAPI}"
            val fullImageUrl = "${baseUrl}${conversacion.foto_perfil}"
            textNombre.text = conversacion.nombre
            textUltimo.text = conversacion.mensaje
            textHora.text = resultado


            Glide.with(itemView.context)
                .load(fullImageUrl)
                .circleCrop()
                .into(imagenusuario)


            itemView.setOnClickListener {
                Log.d("CheckAdapter", "${conversacion.usuario_id}")
                onConversacionClickListener(conversacion.usuario_id.toString())
            }
        }
    }
}
