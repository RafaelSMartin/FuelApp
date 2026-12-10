package com.rsmartin.fuelapp.remote

import com.rsmartin.fuelapp.model.OilStationResponse
import retrofit2.Call
import retrofit2.http.GET

interface ApiGob {
    @GET("EstacionesTerrestres/")
    abstract fun getStationsGob(): Call<OilStationResponse>
}