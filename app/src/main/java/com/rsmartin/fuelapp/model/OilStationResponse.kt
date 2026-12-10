package com.rsmartin.fuelapp.model

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class OilStationResponse(
        @field:SerializedName("Fecha")
        val date: String = "",
        @field:SerializedName("Nota")
        val note: String = "",
        @field:SerializedName("ResultadoConsulta")
        val responseQuery: Any,
        @field:SerializedName("ListaEESSPrecio")
        var oilStationList: List<OilStation>
) : Serializable