package com.example.stayon.ui

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import com.example.stayon.R
import com.example.stayon.conexion.Mensaje
import com.example.stayon.ui.inquilino.PropiedadDetallesActivity
import com.example.stayon.ui.propietario.MiPropiedadActivity

class adapterMensajes(
    private val context: Context,
    private val mensajes: MutableList<Mensaje>,
    private val id_remitente: String,
    private val propietario:String
) : BaseAdapter() {

    override fun getCount(): Int = mensajes.size
    override fun getItem(position: Int): Any = mensajes[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val mensaje = mensajes[position]

        val layoutId =
            if (mensaje.emisor_id == id_remitente) R.layout.text_remitente else R.layout.text_receptor
        val view = LayoutInflater.from(context).inflate(layoutId, parent, false)

        val textMensaje = view.findViewById<TextView>(R.id.textMensaje)

        val regex = "\\[propiedad:(.*?)\\]".toRegex()
        val match = regex.find(mensaje.mensaje.toString())

        if (match != null) {
            val idPropiedad = match.groupValues[1]
            val textoVisible = mensaje.mensaje?.replace(regex, "Ver propiedad")

            val spannable = SpannableString(textoVisible)
            val start = textoVisible?.indexOf("Ver propiedad")
            val end = start?.plus("Ver propiedad".length)

            if (start != null) {
                if (end != null) {
                    spannable.setSpan(object : ClickableSpan() {
                        override fun onClick(widget: View) {
                            if (propietario=="no") {
                                val intent = Intent(context, PropiedadDetallesActivity::class.java)
                                intent.putExtra("id_propiedad", idPropiedad)
                                context.startActivity(intent)
                            }else{
                                val intent = Intent(context, MiPropiedadActivity::class.java)
                                intent.putExtra("id_propiedad", idPropiedad)
                                context.startActivity(intent)
                            }
                        }

                        override fun updateDrawState(ds: TextPaint) {
                            super.updateDrawState(ds)
                            ds.color = Color.BLUE
                            ds.isUnderlineText = true
                        }
                    }, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                }
            }

            textMensaje.text = spannable
            textMensaje.movementMethod = LinkMovementMethod.getInstance()
        } else {
            textMensaje.text = mensaje.mensaje
        }

        return view
    }
}

