package com.example.medicdate.Modelo

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CitaDetalleReserva(
    @SerialName("id_cita") val id_cita: Int = 0,
    @SerialName("estado") val estado: String = "",
    @SerialName("fecha") val fecha: String = "",
    @SerialName("hora") val hora: String = "",
    @SerialName("duracion_minutos") val duracion_minutos: Int = 0,
    @SerialName("medico") val medico: String? = null,
    @SerialName("tipo_atencion") val tipo_atencion: String? = null,
    @SerialName("especialidad") val especialidad: String? = null,
    @SerialName("id_consultorio") val id_consultorio: Int? = null,
    @SerialName("consultorio") val consultorio: String? = null
)

@Serializable
data class ReservaRequest(
    @SerialName("id_usuario") val id_usuario: Int,
    @SerialName("id_empleado") val id_empleado: Int?,
    @SerialName("id_tipo_atencion") val id_tipo_atencion: Int,
    @SerialName("inicio") val inicio: String,
    @SerialName("id_consultorio") val id_consultorio: Int? = null
)

@Serializable
data class ReagendarRequest(
    @SerialName("id_usuario") val id_usuario: Int,
    @SerialName("id_cita_original") val idCitaOriginal: Int,
    @SerialName("id_empleado") val id_empleado: Int?,
    @SerialName("id_tipo_atencion") val id_tipo_atencion: Int,
    @SerialName("inicio") val inicio: String,
    @SerialName("id_consultorio") val id_consultorio: Int? = null
)

@Serializable
data class ReservaResponse(
    @SerialName("exito") val exito: Boolean = false,
    @SerialName("codigo") val codigo: String = "",
    @SerialName("mensaje") val mensaje: String = "",
    @SerialName("accion") val accion: String? = null,
    @SerialName("id_cita") val id_cita: Int? = null,
    @SerialName("cita") val cita: CitaDetalleReserva? = null
)
