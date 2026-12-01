package com.example.medicdate.Presentador

import com.example.medicdate.Modelo.ReservaRequest
import com.example.medicdate.Modelo.ReservaResponse
import com.example.medicdate.Modelo.clsReservaCitaModelo
import com.example.medicdate.Vista.ConfirmarCitaActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class clsPresentadorConfirmarCita(private val vista: ConfirmarCitaActivity) {
    private val modelo = clsReservaCitaModelo()

    fun reservarCita(solicitud: ReservaRequest) {
        vista.mostrarCargando(true)
        modelo.reservarCita(solicitud).enqueue(object : Callback<ReservaResponse> {
            override fun onResponse(
                llamada: Call<ReservaResponse>,
                respuesta: Response<ReservaResponse>
            ) {
                vista.mostrarCargando(false)
                val resultado = respuesta.body()

                if (respuesta.isSuccessful && resultado != null && resultado.exito) {
                    val idCita = resultado.cita?.id_cita ?: resultado.id_cita ?: 0
                    vista.irAConfirmada(idCita, resultado.cita?.consultorio.orEmpty())
                    return
                }

                if (respuesta.code() == 409) {
                    vista.mostrarConflictoHorario()
                    return
                }

                vista.mostrarError("No se pudo confirmar la cita.")
            }

            override fun onFailure(llamada: Call<ReservaResponse>, error: Throwable) {
                vista.mostrarCargando(false)
                vista.mostrarError("No se pudo enviar la reserva.")
            }
        })
    }
}
