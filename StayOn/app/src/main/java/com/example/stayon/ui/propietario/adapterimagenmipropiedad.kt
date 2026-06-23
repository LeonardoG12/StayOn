package com.example.stayon.ui.propietario

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.stayon.R
import com.example.stayon.conexion.RetrofitClient
import com.example.stayon.conexion.imagenes

class adapterimagenmipropiedad(
    private var imagenesList: List<imagenes>,
    private val onImagenClickListener: (String) -> Unit
) : RecyclerView.Adapter<adapterimagenmipropiedad.ImagenesViewHolder>() {

    fun updateImages(newImages: List<imagenes>) {
        imagenesList = newImages
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImagenesViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_carousel, parent, false)
        return ImagenesViewHolder(view)
    }

    override fun onBindViewHolder(holder: ImagenesViewHolder, position: Int) {
        val imagen = imagenesList[position]
        holder.bind(imagen)
    }

    override fun getItemCount(): Int = imagenesList.size

    inner class ImagenesViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val itemImageView: ImageView = itemView.findViewById(R.id.itemImageView)

        fun bind(imagen: imagenes) {
            val baseUrl = "${RetrofitClient.BASE_URLAPI}"
            val fullImageUrl = baseUrl + imagen.ruta

            Glide.with(itemView.context)
                .load(fullImageUrl)
                .into(itemImageView)

            itemView.setOnClickListener {
                onImagenClickListener(imagen.id.toString())
            }
        }
    }
}