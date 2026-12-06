package com.example.medicdate.Presentador

import com.example.medicdate.Modelo.clsNotificacionesModelo
import com.example.medicdate.Vista.NotificacionesActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class clsPresentadorNotificaciones(private val vista: NotificacionesActivity) {
    private val modelo = clsNotificacionesModelo()

    fun cargarNotificaciones(idUsuario: Int) {
        if (idUsuario <= 0) {
            vista.mostrarNotificaciones(emptyList())
            return
        }

        CoroutineScope(Dispatchers.Main).launch {
            try {
                val resp = modelo.obtenerNotificaciones(idUsuario)
                if (resp.exito) {
                    vista.mostrarNotificaciones(resp.notificaciones)
                } else {
                    vista.mostrarNotificaciones(emptyList())
                }
            } catch (e: Exception) {
                vista.mostrarError("Error al cargar notificaciones: ${e.localizedMessage}")
            }
        }
    }
}
