package com.example.medicdate.Adaptador

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.medicdate.Modelo.NotificacionItem
import com.example.medicdate.R

class NotificacionesAdapter(
    private var items: List<NotificacionItem>
) : RecyclerView.Adapter<NotificacionesAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtTitulo: TextView = view.findViewById(R.id.txtTituloNotif)
        val txtFecha: TextView = view.findViewById(R.id.txtFechaNotif)
        val txtMensaje: TextView = view.findViewById(R.id.txtMensajeNotif)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notificacion, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.txtTitulo.text = item.titulo
        holder.txtFecha.text = if (item.hora.isNotEmpty()) "${item.fecha} ${item.hora}" else item.fecha
        holder.txtMensaje.text = item.mensaje
    }

    override fun getItemCount(): Int = items.size

    fun actualizarDatos(nuevosItems: List<NotificacionItem>) {
        items = nuevosItems
        notifyDataSetChanged()
    }
}
