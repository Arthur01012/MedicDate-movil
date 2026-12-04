package com.example.medicdate.Modelo

import com.example.medicdate.Red.RetrofitCliente
import java.time.LocalDateTime

class clsMisCitasModelo {
    suspend fun obtenerCitas(idUsuario: Int): List<dataCitaPaciente> {
        return RetrofitCliente.apiService.obtenerCitasPaciente(idUsuario)
    }

    suspend fun obtenerDetalle(idCita: Int, idUsuario: Int): dataDetalleCita {
        return RetrofitCliente.apiService.obtenerDetalleCita(idCita, idUsuario)
    }

    suspend fun cancelarCita(idCita: Int, idUsuario: Int): dataCancelarCita {
        return RetrofitCliente.apiService.cancelarCita(idCita, idUsuario)
    }

    // Una cita es proxima si es de ahora en adelante y no esta cancelada ni completada
    fun esProxima(cita: dataCitaPaciente): Boolean {
        val estado = cita.estado.lowercase()
        if (estado.contains("cancelad") || estado.contains("completad")) return false
        return try {
            LocalDateTime.parse(cita.fecha + "T" + cita.hora.take(5)).isAfter(LocalDateTime.now())
        } catch (e: Exception) {
            false
        }
    }
}
