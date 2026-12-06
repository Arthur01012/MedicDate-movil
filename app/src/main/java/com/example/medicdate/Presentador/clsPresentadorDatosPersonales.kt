package com.example.medicdate.Presentador

import com.example.medicdate.Modelo.DatosPersonalesRequest
import com.example.medicdate.Modelo.clsDatosPersonalesModelo
import com.example.medicdate.Vista.DatosPersonalesActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class clsPresentadorDatosPersonales(private val vista: DatosPersonalesActivity) {
    private val modelo = clsDatosPersonalesModelo()

    fun cargarDatos(idUsuario: Int) {
        if (idUsuario == 0) {
            return vista.irALogin()
        }

        CoroutineScope(Dispatchers.Main).launch {
            try {
                val datos = modelo.obtenerDatosPersonales(idUsuario)
                if (datos.exito) {
                    vista.mostrarDatosCompleto(datos)
                } else {
                    vista.mostrarError(datos.mensaje)
                }
            } catch (e: Exception) {
                vista.mostrarError("Error al cargar los datos: ${e.localizedMessage}")
            }
        }
    }

    fun guardarDatosCompletos(
        idUsuario: Int,
        nombres: String,
        paterno: String,
        materno: String,
        curp: String,
        fechaNacimiento: String,
        estado: String,
        telefono: String,
        telefonoSecundario: String,
        calle: String,
        numero: String,
        codigoPostal: String,
        colonia: String,
        localidad: String,
        municipio: String,
        referencia: String,
        alergias: String,
        notasMedicas: String
    ) {
        if (nombres.isEmpty() || paterno.isEmpty() || telefono.isEmpty()) {
            return vista.mostrarError("Nombres, apellido paterno y teléfono son obligatorios")
        }

        if (curp.isNotEmpty() && curp.length != 18) {
            return vista.mostrarError("La CURP debe tener exactamente 18 caracteres")
        }

        CoroutineScope(Dispatchers.Main).launch {
            try {
                val request = DatosPersonalesRequest(
                    idUsuario = idUsuario,
                    nombres = nombres,
                    apellidoPaterno = paterno,
                    apellidoMaterno = materno,
                    curp = curp,
                    fechaNacimiento = fechaNacimiento,
                    estado = estado,
                    telefono = telefono,
                    telefonoSecundario = telefonoSecundario,
                    calle = calle,
                    numero = numero,
                    codigoPostal = codigoPostal,
                    colonia = colonia,
                    localidad = localidad,
                    municipio = municipio,
                    referencia = referencia,
                    alergias = alergias,
                    notasMedicas = notasMedicas
                )
                val respuesta = modelo.guardarDatosPersonales(request)
                if (respuesta.exito) {
                    vista.datosGuardados(respuesta.mensaje)
                } else {
                    vista.mostrarError(respuesta.mensaje)
                }
            } catch (e: Exception) {
                vista.mostrarError("Error al guardar los datos: ${e.localizedMessage}")
            }
        }
    }
}
