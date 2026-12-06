package com.example.medicdate.Modelo

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DatosPersonalesResponse(
    @SerialName("exito") val exito: Boolean = false,
    @SerialName("mensaje") val mensaje: String = "",
    @SerialName("nombres") val nombres: String = "",
    @SerialName("apellidoPaterno") val apellidoPaterno: String = "",
    @SerialName("apellidoMaterno") val apellidoMaterno: String = "",
    @SerialName("curp") val curp: String = "",
    @SerialName("fechaNacimiento") val fechaNacimiento: String = "",
    @SerialName("estado") val estado: String = "",
    @SerialName("telefono") val telefono: String = "",
    @SerialName("telefonoSecundario") val telefonoSecundario: String = "",
    @SerialName("correo") val correo: String = "",
    @SerialName("calle") val calle: String = "",
    @SerialName("numero") val numero: String = "",
    @SerialName("colonia") val colonia: String = "",
    @SerialName("localidad") val localidad: String = "",
    @SerialName("municipio") val municipio: String = "",
    @SerialName("codigoPostal") val codigoPostal: String = "",
    @SerialName("referencia") val referencia: String = "",
    @SerialName("alergias") val alergias: String = "",
    @SerialName("notasMedicas") val notasMedicas: String = ""
)
