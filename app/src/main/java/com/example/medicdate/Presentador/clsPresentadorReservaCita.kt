package com.example.medicdate.Presentador

import com.example.medicdate.Modelo.DisponibilidadRequest
import com.example.medicdate.Modelo.DisponibilidadResponse
import com.example.medicdate.Modelo.clsDisponibilidadModelo
import com.example.medicdate.Vista.RecervarCitaActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class clsPresentadorReservaCita(private val vista: RecervarCitaActivity) {
    private val modelo = clsDisponibilidadModelo()

    fun cargarDisponibilidad(solicitud: DisponibilidadRequest) {
        modelo.obtenerDisponibilidad(solicitud).enqueue(object : Callback<DisponibilidadResponse> {
            override fun onResponse(
                llamada: Call<DisponibilidadResponse>,
                respuesta: Response<DisponibilidadResponse>
            ) {
                val resultado = respuesta.body()
                if (respuesta.isSuccessful && resultado != null && resultado.exito) {
                    vista.mostrarHorarios(
                        resultado.horarios,
                        resultado.dias_atencion,
                        resultado.mensaje.orEmpty(),
                        resultado.costoBase,
                        resultado.moneda,
                        resultado.tiposAtencion
                    )
                    return
                }

                vista.mostrarError("No se pudo consultar la disponibilidad.")
            }

            override fun onFailure(llamada: Call<DisponibilidadResponse>, error: Throwable) {
                vista.mostrarError("Error de conexión al cargar horarios.")
            }
        })
    }
}
