package com.example.stayon.ui.propietario

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.stayon.R
import com.example.stayon.conexion.CarouselItem


class CarouselAdapter(private val items: List<CarouselItem>) :
    RecyclerView.Adapter<CarouselAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val itemImageView: ImageView = view.findViewById(R.id.itemImageView)
//        val itemTitleTextView: TextView = view.findViewById(R.id.itemTitleTextView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_carousel, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
//        holder.itemTitleTextView.text = item.title

        // Carga la imagen si tienes URLs, por ejemplo, usando Coil:
        // holder.itemImageView.load(item.imageUrl) {
        //     placeholder(R.drawable.placeholder_image) // Imagen mientras carga
        //     error(R.drawable.error_image) // Imagen si hay un error
        // }
        // Si usas recursos locales, puedes hacerlo así:
        // holder.itemImageView.setImageResource(item.imageId) // Asumiendo que CarouselItem tiene un imageId: Int
        Glide.with(holder.itemView.context)
            .load(item.imageUrl)
            .into(holder.itemImageView)

    }

    override fun getItemCount(): Int {
        return items.size
    }
}