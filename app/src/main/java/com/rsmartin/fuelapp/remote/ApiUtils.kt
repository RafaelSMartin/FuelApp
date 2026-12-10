package com.rsmartin.fuelapp.remote

object ApiUtils {

    val BASE_URL_GOB =
            "https://sedeaplicaciones.minetur.gob.es/ServiciosRESTCarburantes/PreciosCarburantes/"

    val apiService: ApiGob
        get() = RetrofitClient.getClient(BASE_URL_GOB)!!.create(ApiGob::class.java)
}