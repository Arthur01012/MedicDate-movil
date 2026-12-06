package com.example.medicdate.Modelo

import com.example.medicdate.Red.RetrofitCliente

class clsNotificacionesModelo {
    suspend fun obtenerNotificaciones(idUsuario: Int): NotificacionesResponse {
        return RetrofitCliente.apiService.obtenerNotificaciones(idUsuario)
    }
}
