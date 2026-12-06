package com.example.medicdate.Presentador

import com.example.medicdate.Modelo.ReagendarRequest
import com.example.medicdate.Modelo.ReservaRequest
import com.example.medicdate.Modelo.clsReservaCitaModelo
import com.example.medicdate.Vista.ConfirmarCitaActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class clsPresentadorConfirmarCita(private val vista: ConfirmarCitaActivity) {
    private val modelo = clsReservaCitaModelo()

    fun reservarCita(solicitud: ReservaRequest) {
        vista.mostrarCargando(true)
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val resultado = modelo.reservarCita(solicitud)
                vista.mostrarCargando(false)

                if (resultado.exito) {
                    val idCita = resultado.cita?.id_cita ?: resultado.id_cita ?: 0
                    val msj = resultado.mensaje.ifEmpty { "Cita confirmada. Te enviaremos un recordatorio antes de tu cita." }
                    vista.irAConfirmada(idCita, resultado.cita?.consultorio.orEmpty(), msj)
                } else if (resultado.codigo == "AGENDA_BLOQUEADA" || resultado.codigo == "HORARIO_NO_DISPONIBLE" || resultado.codigo == "MEDICO_OCUPADO" || resultado.codigo == "CONSULTORIO_NO_DISPONIBLE" || resultado.codigo == "AGENDA_ACTUALIZADA" || resultado.accion == "elegir_otro_horario") {
                    vista.mostrarConflictoHorario(resultado.mensaje)
                } else {
                    vista.mostrarError(resultado.mensaje.ifEmpty { "No se pudo confirmar la cita." })
                }
            } catch (e: Exception) {
                vista.mostrarCargando(false)
                vista.mostrarError("Error al procesar la reserva: ${e.localizedMessage}")
            }
        }
    }

    fun reagendarCita(solicitud: ReagendarRequest) {
        vista.mostrarCargando(true)
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val resultado = modelo.reagendarCita(solicitud)
                vista.mostrarCargando(false)

                if (resultado.exito) {
                    val idCita = resultado.cita?.id_cita ?: resultado.id_cita ?: 0
                    val msj = resultado.mensaje.ifEmpty { "Tu cita fue reagendada exitosamente para la nueva fecha y hora." }
                    vista.irAConfirmada(idCita, resultado.cita?.consultorio.orEmpty(), msj)
                } else if (resultado.codigo == "AGENDA_BLOQUEADA" || resultado.codigo == "HORARIO_NO_DISPONIBLE" || resultado.codigo == "MEDICO_OCUPADO" || resultado.codigo == "CONSULTORIO_NO_DISPONIBLE" || resultado.codigo == "AGENDA_ACTUALIZADA" || resultado.accion == "elegir_otro_horario") {
                    vista.mostrarConflictoHorario(resultado.mensaje)
                } else {
                    vista.mostrarError(resultado.mensaje.ifEmpty { "No se pudo reagendar la cita." })
                }
            } catch (e: Exception) {
                vista.mostrarCargando(false)
                vista.mostrarError("Error al procesar la reagendación: ${e.localizedMessage}")
            }
        }
    }
}
