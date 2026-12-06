package com.example.medicdate.Modelo

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NotificacionItem(
    @SerialName("id_notificacion") val idNotificacion: Int = 0,
    @SerialName("titulo") val titulo: String = "",
    @SerialName("mensaje") val mensaje: String = "",
    @SerialName("tipo") val tipo: String = "",
    @SerialName("fecha") val fecha: String = "",
    @SerialName("hora") val hora: String = "",
    @SerialName("leida") val leida: Boolean = false
)

@Serializable
data class NotificacionesResponse(
    @SerialName("exito") val exito: Boolean = false,
    @SerialName("notificaciones") val notificaciones: List<NotificacionItem> = emptyList()
)
