package com.rsmartin.fuelapp.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import com.rsmartin.fuelapp.utils.Utils
import java.io.Serializable

@Entity
data class OilStation(
        @PrimaryKey(autoGenerate = true)
        val id: Int,
        @field:SerializedName("C.P.")
        val cp: String = "",
        @field:SerializedName("Dirección")
        val address: String = "",
        @field:SerializedName("Horario")
        val schedule: String = "",
        @field:SerializedName("Latitud")
        val latitudeString: String = "",
        @field:SerializedName("Longitud (WGS84)")
        val longitudeString: String = "",
        @field:SerializedName("Localidad")
        val locality: String = "",
        @field:SerializedName("Municipio")
        val Country: String = "",
        @field:SerializedName("Provincia")
        val Province: String = "",
        @field:SerializedName("Rótulo")
        val brand: String = "",
        @field:SerializedName("Precio Gasoleo A")
        val dieselA: String? = "",
        @field:SerializedName("Precio Gasoleo B")
        val dieselB: String? = "",
        @field:SerializedName("Precio Gasolina 95 Protección")
        val gasoline95: String? = "",
        @field:SerializedName("Precio Gasolina 98")
        val gasoline98: String? = "",
        @field:SerializedName("Precio Nuevo Gasoleo A")
        val newDieselA: String? = ""
) : Serializable {
    val latitudeDouble: Double
        get() = if (latitudeString.contains(",")) Utils.replaceComaToDot(latitudeString) else latitudeString.toDouble()

    val longitudeDouble: Double
        get() = if (longitudeString.contains(",")) Utils.replaceComaToDot(longitudeString) else longitudeString.toDouble()

}
