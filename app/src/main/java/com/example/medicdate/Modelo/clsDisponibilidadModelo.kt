package com.example.medicdate.Modelo

import com.example.medicdate.Red.RetrofitCliente
import kotlinx.serialization.json.Json
import retrofit2.Call

class clsDisponibilidadModelo {
    fun obtenerDisponibilidad(solicitud: DisponibilidadRequest): Call<DisponibilidadResponse> {
        val datosJson = Json.encodeToString(DisponibilidadRequest.serializer(), solicitud)
        return RetrofitCliente.apiService.obtenerDisponibilidadGetCall(datosJson)
    }
}
