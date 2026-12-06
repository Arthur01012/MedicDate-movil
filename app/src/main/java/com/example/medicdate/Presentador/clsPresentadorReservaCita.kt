package com.example.medicdate.Presentador

import com.example.medicdate.Modelo.DisponibilidadRequest
import com.example.medicdate.Modelo.clsDisponibilidadModelo
import com.example.medicdate.Vista.RecervarCitaActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class clsPresentadorReservaCita(private val vista: RecervarCitaActivity) {
    private val modelo = clsDisponibilidadModelo()

    fun cargarDisponibilidad(solicitud: DisponibilidadRequest) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val resultado = modelo.obtenerDisponibilidad(solicitud)
                if (resultado.exito) {
                    vista.mostrarHorarios(
                        resultado.horarios,
                        resultado.dias_atencion,
                        resultado.mensaje.orEmpty(),
                        resultado.costoBase,
                        resultado.moneda,
                        resultado.tiposAtencion
                    )
                } else {
                    vista.mostrarError(resultado.mensaje ?: "No se pudo consultar la disponibilidad.")
                }
            } catch (e: Exception) {
                vista.mostrarError("Error al consultar disponibilidad: ${e.localizedMessage}")
            }
        }
    }
}
