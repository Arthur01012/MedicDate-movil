package com.example.medicdate.Presentador

import com.example.medicdate.Modelo.Especialidad
import com.example.medicdate.Modelo.MedicoExplorar
import com.example.medicdate.Modelo.ProximaCita
import com.example.medicdate.Modelo.clsMisCitasModelo
import com.example.medicdate.Modelo.clsExplorarModelo
import com.example.medicdate.Vista.ExplorarActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class clsPresentadorExplorar(private val vista: ExplorarActivity) {
    private val modelo = clsExplorarModelo()
    private val modeloCitas = clsMisCitasModelo()

    private var especialidadesCompletas: List<Especialidad> = emptyList()
    private var medicosCompletos: List<MedicoExplorar> = emptyList()

    fun cargarExplorar(idPaciente: Int) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val respuesta = modelo.obtenerInformacion(idPaciente)
                if (respuesta.success) {
                    val nombreCompleto = respuesta.paciente?.nombre?.trim().orEmpty()
                    val primerNombre = nombreCompleto.split("\\s+".toRegex()).firstOrNull().orEmpty()
                    vista.mostrarSaludo(
                        if (primerNombre.isNotEmpty()) "Hola, $primerNombre" else "Hola"
                    )

                    especialidadesCompletas = respuesta.especialidades
                    medicosCompletos = respuesta.medicos

                    vista.mostrarEspecialidades(especialidadesCompletas)
                    vista.mostrarMedicos(medicosCompletos)
                } else {
                    vista.mostrarError(
                        respuesta.mensaje.ifEmpty { "No se pudo cargar la información de explorar." }
                    )
                }
            } catch (e: Exception) {
                vista.mostrarError(
                    "Error al cargar explorar: " + (e.localizedMessage ?: "Error desconocido")
                )
            }
        }
    }

    fun cargarProximaCita(idUsuario: Int) {
        if (idUsuario == 0) return
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val citas = modeloCitas.obtenerCitas(idUsuario)
                val cita = citas.filter { modeloCitas.esProxima(it) }.minByOrNull { it.fecha + it.hora }
                if (cita == null) {
                    vista.mostrarProximaCita(null)
                } else {
                    val hora = if (cita.hora.length == 5) cita.hora + ":00" else cita.hora
                    vista.mostrarProximaCita(
                        ProximaCita(
                            idCita = cita.id,
                            inicio = cita.fecha + " " + hora,
                            estado = cita.estado,
                            especialidad = cita.especialidad,
                            medico = cita.medico
                        )
                    )
                }
            } catch (e: Exception) {
                vista.mostrarError("Error al cargar tu próxima cita: " + (e.localizedMessage ?: "Error desconocido"))
            }
        }
    }

    fun buscarIdEspecialidad(nombres: String): Int {
        val especialidad = especialidadesCompletas.firstOrNull { nombres.contains(it.nombre, ignoreCase = true) }
        return especialidad?.idEspecialidad ?: 0
    }

    fun filtrarBusqueda(texto: String) {
        val termino = texto.trim().lowercase()
        if (termino.isEmpty()) {
            vista.mostrarEspecialidades(especialidadesCompletas)
            vista.mostrarMedicos(medicosCompletos)
            return
        }

        val especialidadesFiltradas = especialidadesCompletas.filter { esp ->
            esp.nombre.lowercase().contains(termino) ||
                    esp.descripcion.lowercase().contains(termino)
        }

        val medicosFiltrados = medicosCompletos.filter { med ->
            med.nombre.lowercase().contains(termino) ||
                    med.especialidades.lowercase().contains(termino)
        }

        vista.mostrarEspecialidades(especialidadesFiltradas)
        vista.mostrarMedicos(medicosFiltrados)
    }
}