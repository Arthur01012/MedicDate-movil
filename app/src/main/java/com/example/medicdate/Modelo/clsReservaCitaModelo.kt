package com.example.medicdate.Modelo

import com.example.medicdate.Red.RetrofitCliente
import retrofit2.Call

class clsReservaCitaModelo {
    fun reservarCita(solicitud: ReservaRequest): Call<ReservaResponse> {
        return RetrofitCliente.apiService.reservarCitaCall(solicitud)
    }
}
